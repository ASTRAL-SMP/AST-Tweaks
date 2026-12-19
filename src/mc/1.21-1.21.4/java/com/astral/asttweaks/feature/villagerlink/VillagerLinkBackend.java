package com.astral.asttweaks.feature.villagerlink;

import com.astral.asttweaks.mixin.VillageDebugRendererAccessor;
import com.astral.asttweaks.util.gui.Gfx;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.BrainDebugPayload;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Villager Link のうち Minecraft のバージョンで実装が変わる部分
 * （描画イベントへの登録、線の描画、村人の職業とデバッグ情報の読み取り）。
 * 1.21.1〜1.21.4: 線は RenderType.lines() で描き、脳のデバッグ情報は BrainDebugRenderer が持つものを読む。
 */
final class VillagerLinkBackend {
    private VillagerLinkBackend() {}

    static void register(VillagerLinkFeature feature) {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> renderLinks(feature, context));
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> feature.drawJobSiteOverlay(new Gfx(graphics)));
    }

    /** 村人の職業に対応する職業ブロックの判定。無職・ニットウィットなら null */
    static Predicate<Holder<PoiType>> jobSitePredicate(Villager villager) {
        VillagerProfession profession = villager.getVillagerData().getProfession();
        if (profession == VillagerProfession.NONE || profession == VillagerProfession.NITWIT) {
            return null;
        }
        return profession.heldJobSite();
    }

    /** デバッグ描画が受け取っている脳ダンプ。claimedPois に渡す */
    static Map<UUID, BrainDebugPayload.BrainDump> debugBrains(Minecraft client) {
        if (client.debugRenderer == null || client.debugRenderer.brainDebugRenderer == null) {
            return null;
        }
        return ((VillageDebugRendererAccessor) client.debugRenderer.brainDebugRenderer).getBrains();
    }

    /** 村人が確保している POI。デバッグ情報が届いていなければ null */
    static Set<BlockPos> claimedPois(Map<UUID, BrainDebugPayload.BrainDump> brains, Villager villager) {
        if (brains == null || brains.isEmpty()) {
            return null;
        }
        BrainDebugPayload.BrainDump brain = brains.get(villager.getUUID());
        return brain != null ? brain.pois() : null;
    }

    /** 村人の NBT から job_site メモリの値を取り出す（無ければ空のタグ） */
    static CompoundTag jobSiteMemory(CompoundTag nbt) {
        return nbt.getCompound("Brain")
                .getCompound("memories")
                .getCompound("minecraft:job_site")
                .getCompound("value");
    }

    private static void renderLinks(VillagerLinkFeature feature, WorldRenderContext context) {
        if (!feature.isEnabled() || feature.links().isEmpty()) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return;
        }

        Vec3 camPos = context.camera().getPosition();
        float tickDelta = context.tickCounter().getGameTimeDeltaPartialTick(false);

        int color = feature.getConfig().getLineColor();
        float a = ((color >> 24) & 0xFF) / 255f;
        if (a <= 0f) a = 1.0f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderType lines = RenderType.lines();
        BufferBuilder buffer = Tesselator.getInstance().begin(lines.mode(), lines.format());

        PoseStack matrices = context.matrixStack();
        matrices.pushPose();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);
        PoseStack.Pose pose = matrices.last();
        Matrix4f positionMatrix = pose.pose();

        for (Map.Entry<Villager, BlockPos> entry : feature.links().entrySet()) {
            Villager villager = entry.getKey();
            if (villager.isRemoved()) continue;

            double vx = Mth.lerp(tickDelta, villager.xo, villager.getX());
            double vy = Mth.lerp(tickDelta, villager.yo, villager.getY()) + villager.getBbHeight() * 0.5;
            double vz = Mth.lerp(tickDelta, villager.zo, villager.getZ());

            BlockPos blockPos = entry.getValue();
            double bx = blockPos.getX() + 0.5;
            double by = blockPos.getY() + 0.5;
            double bz = blockPos.getZ() + 0.5;

            float dx = (float) (bx - vx);
            float dy = (float) (by - vy);
            float dz = (float) (bz - vz);
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len > 0.0001f) {
                dx /= len;
                dy /= len;
                dz /= len;
            } else {
                dx = 0f; dy = 1f; dz = 0f;
            }

            buffer.addVertex(positionMatrix, (float) vx, (float) vy, (float) vz)
                    .setColor(r, g, b, a)
                    .setNormal(pose, dx, dy, dz);
            buffer.addVertex(positionMatrix, (float) bx, (float) by, (float) bz)
                    .setColor(r, g, b, a)
                    .setNormal(pose, dx, dy, dz);
        }

        matrices.popPose();

        MeshData mesh = buffer.build();
        if (mesh == null) {
            return;
        }
        // 壁越しに見せるときは、RenderType が有効にした深度テストをその後で切る
        lines.setupRenderState();
        if (feature.getConfig().isSeeThrough()) {
            RenderSystem.disableDepthTest();
        }
        BufferUploader.drawWithShader(mesh);
        lines.clearRenderState();
    }
}
