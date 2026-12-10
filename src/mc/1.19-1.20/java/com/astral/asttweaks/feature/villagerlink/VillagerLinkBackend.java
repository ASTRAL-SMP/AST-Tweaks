package com.astral.asttweaks.feature.villagerlink;

import com.astral.asttweaks.mixin.VillageDebugRendererAccessor;
import com.astral.asttweaks.mixin.VillageDebugRendererBrainAccessor;
import com.astral.asttweaks.util.gui.Gfx;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.debug.BrainDebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Villager Link のうち Minecraft のバージョンで実装が変わる部分
 * （描画イベントへの登録、線の描画、村人の職業とデバッグ情報の読み取り）。
 * 1.20.1 以前: 線は Tesselator で描き、脳のデバッグ情報は BrainDebugRenderer が持つものを読む。
 */
final class VillagerLinkBackend {
    private VillagerLinkBackend() {}

    static void register(VillagerLinkFeature feature) {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> renderLinks(feature, context));
        // 第 1 引数は 1.19 では PoseStack、1.20 では GuiGraphics。Gfx がどちらも受ける
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> feature.drawJobSiteOverlay(new Gfx(graphics)));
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
    static Map<UUID, BrainDebugRenderer.BrainDump> debugBrains(Minecraft client) {
        if (client.debugRenderer == null || client.debugRenderer.brainDebugRenderer == null) {
            return null;
        }
        return ((VillageDebugRendererAccessor) client.debugRenderer.brainDebugRenderer).getBrains();
    }

    /** 村人が確保している POI。デバッグ情報が届いていなければ null */
    static Set<BlockPos> claimedPois(Map<UUID, BrainDebugRenderer.BrainDump> brains, Villager villager) {
        if (brains == null || brains.isEmpty()) {
            return null;
        }
        BrainDebugRenderer.BrainDump brain = brains.get(villager.getUUID());
        if (brain == null) {
            return null;
        }
        return ((VillageDebugRendererBrainAccessor) brain).getPointsOfInterest();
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

        Camera camera = context.camera();
        Vec3 camPos = camera.getPosition();
        float tickDelta = context.tickDelta();

        int color = feature.getConfig().getLineColor();
        float a = ((color >> 24) & 0xFF) / 255f;
        if (a <= 0f) a = 1.0f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        boolean seeThrough = feature.getConfig().isSeeThrough();

        PoseStack matrices = context.matrixStack();
        matrices.pushPose();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(2.0f);
        if (seeThrough) {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.setShader(GameRenderer::getRendertypeLinesShader);

        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);

        Matrix4f positionMatrix = matrices.last().pose();
        Matrix3f normalMatrix = matrices.last().normal();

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

            buffer.vertex(positionMatrix, (float) vx, (float) vy, (float) vz)
                    .color(r, g, b, a)
                    .normal(normalMatrix, dx, dy, dz)
                    .endVertex();
            buffer.vertex(positionMatrix, (float) bx, (float) by, (float) bz)
                    .color(r, g, b, a)
                    .normal(normalMatrix, dx, dy, dz)
                    .endVertex();
        }

        tessellator.end();

        if (seeThrough) {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.lineWidth(1.0f);

        matrices.popPose();
    }
}
