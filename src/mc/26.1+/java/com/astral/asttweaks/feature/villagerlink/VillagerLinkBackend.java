package com.astral.asttweaks.feature.villagerlink;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.util.gui.Gfx;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.debug.DebugBrainDump;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.phys.Vec3;

/**
 * Villager Link のうち Minecraft のバージョンで実装が変わる部分
 * （描画イベントへの登録、線の描画、村人の職業とデバッグ情報の読み取り）。
 * 26.1 以降: 線は Gizmos で描き、脳のデバッグ値は DebugSubscriptions.BRAINS から読む。
 */
final class VillagerLinkBackend {
    private VillagerLinkBackend() {}

    static void register(VillagerLinkFeature feature) {
        LevelRenderEvents.END_EXTRACTION.register(context -> renderLinks(feature, context));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ASTTweaks.MOD_ID, "villagerlink_jobsite"),
                (graphics, deltaTracker) -> feature.drawJobSiteOverlay(new Gfx(graphics)));
    }

    /** 村人の職業に対応する職業ブロックの判定。無職・ニットウィットなら null */
    static Predicate<Holder<PoiType>> jobSitePredicate(Villager villager) {
        Holder<VillagerProfession> profession = villager.getVillagerData().profession();
        if (profession.is(VillagerProfession.NONE) || profession.is(VillagerProfession.NITWIT)) {
            return null;
        }
        return profession.value().heldJobSite();
    }

    /** サーバーから届いている脳のデバッグ値。claimedPois に渡す */
    static DebugValueAccess debugBrains(Minecraft client) {
        ClientPacketListener connection = client.getConnection();
        return connection != null ? connection.createDebugValueAccess() : null;
    }

    /** 村人が確保している POI。デバッグ値が届いていなければ null */
    static Set<BlockPos> claimedPois(DebugValueAccess brains, Villager villager) {
        if (brains == null) {
            return null;
        }
        DebugBrainDump brain = brains.getEntityValue(DebugSubscriptions.BRAINS, villager);
        if (brain == null) {
            return null;
        }
        return brain.pois();
    }

    /** 村人の NBT から job_site メモリの値を取り出す（無ければ空のタグ） */
    static CompoundTag jobSiteMemory(CompoundTag nbt) {
        return nbt.getCompoundOrEmpty("Brain")
                .getCompoundOrEmpty("memories")
                .getCompoundOrEmpty("minecraft:job_site")
                .getCompoundOrEmpty("value");
    }

    private static void renderLinks(VillagerLinkFeature feature, LevelExtractionContext context) {
        if (!feature.isEnabled() || feature.links().isEmpty()) {
            return;
        }

        float tickDelta = context.deltaTracker().getGameTimeDeltaPartialTick(false);

        int color = feature.getConfig().getLineColor();
        if ((color >>> 24) == 0) {
            color |= 0xFF000000;
        }

        boolean seeThrough = feature.getConfig().isSeeThrough();

        for (Map.Entry<Villager, BlockPos> entry : feature.links().entrySet()) {
            Villager villager = entry.getKey();
            if (villager.isRemoved()) continue;

            Vec3 villagerPos = villager.getPosition(tickDelta).add(0.0, villager.getBbHeight() * 0.5, 0.0);
            Vec3 blockPos = Vec3.atCenterOf(entry.getValue());

            GizmoProperties line = Gizmos.line(villagerPos, blockPos, color, 2.0f);
            if (seeThrough) {
                line.setAlwaysOnTop();
            }
        }
    }
}
