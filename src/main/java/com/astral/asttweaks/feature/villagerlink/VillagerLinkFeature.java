package com.astral.asttweaks.feature.villagerlink;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.compat.EntityDataSyncCompat;
import com.astral.asttweaks.feature.Feature;
import com.astral.asttweaks.util.McClient;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Visualizes the relationship between villagers and their job site blocks
 * by drawing lines between matched pairs.
 *
 * Primary source: vanilla brain debug values ({@code DebugSubscriptions.BRAINS}; before 26.1
 * the dumps held by {@code BrainDebugRenderer}), which the client subscribes to while this
 * feature is enabled. This is
 * authoritative — each brain dump carries the actual claimed POI set. The
 * server only sends them to players with debug permission (op, or the
 * singleplayer owner; see {@code ServerDebugSubscribersMixin}).
 *
 * Second source: the villager's {@code job_site} memory from server NBT synced by
 * Tweakeroo's entityDataSync (Servux) or TweakerMore's serverDataSyncer, when
 * either is installed and enabled.
 *
 * Fallback: when neither is available, the original heuristic kicks in — we
 * scan a small radius around the villager and pick the nearest POI block
 * matching the profession's workstation predicate.
 */
public class VillagerLinkFeature implements Feature {

    private static final int BLOCK_SEARCH_RADIUS = 8;
    private static final int UPDATE_INTERVAL_TICKS = 20;

    private final VillagerLinkConfig config;
    private final Map<Villager, BlockPos> cachedLinks = new HashMap<>();

    private int tickCounter = 0;

    public VillagerLinkFeature() {
        this.config = new VillagerLinkConfig();
    }

    @Override
    public String getId() {
        return "villagerlink";
    }

    @Override
    public String getName() {
        return "Villager Link";
    }

    @Override
    public void init() {
        VillagerLinkBackend.register(this);
        ASTTweaks.LOGGER.info("VillagerLink feature initialized");
    }

    @Override
    public void tick() {
        tickCounter++;
        if (tickCounter < UPDATE_INTERVAL_TICKS) {
            return;
        }
        tickCounter = 0;
        updateLinks();
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        config.setEnabled(enabled);
        if (!enabled) {
            cachedLinks.clear();
        }
    }

    public VillagerLinkConfig getConfig() {
        return config;
    }

    private void updateLinks() {
        cachedLinks.clear();

        Minecraft client = Minecraft.getInstance();
        ClientLevel world = client.level;
        if (world == null || client.player == null) {
            return;
        }

        int range = Math.max(1, config.getRange());
        AABB searchBox = new AABB(client.player.position(), client.player.position()).inflate(range);
        List<Villager> villagers = world.getEntitiesOfClass(Villager.class, searchBox, e -> !e.isRemoved());

        // 型はバージョンで違う（VillagerLinkBackend が返し、同じクラスに渡し直す）
        var brains = VillagerLinkBackend.debugBrains(client);

        for (Villager villager : villagers) {
            Predicate<Holder<PoiType>> predicate = VillagerLinkBackend.jobSitePredicate(villager);
            if (predicate == null) {
                continue;
            }

            BlockPos jobSite = findJobSiteFromDebugData(
                    VillagerLinkBackend.claimedPois(brains, villager), world, predicate);
            if (jobSite == null) {
                jobSite = findJobSiteFromEntityData(villager, world, predicate);
            }
            if (jobSite == null) {
                jobSite = findClosestJobSite(world, villager.blockPosition(), predicate);
            }
            if (jobSite != null) {
                cachedLinks.put(villager, jobSite);
            }
        }
    }

    /** 村人が確保している POI（デバッグ情報由来）のうち、職業ブロックに当たるもの */
    private BlockPos findJobSiteFromDebugData(Set<BlockPos> claimed, ClientLevel world, Predicate<Holder<PoiType>> predicate) {
        if (claimed == null || claimed.isEmpty()) {
            return null;
        }
        for (BlockPos pos : claimed) {
            if (isJobSiteBlock(world, pos, predicate)) {
                return pos.immutable();
            }
        }
        return null;
    }

    /**
     * Reads the villager's {@code job_site} brain memory from server NBT synced by
     * Tweakeroo (entityDataSync / Servux) or TweakerMore (serverDataSyncer).
     */
    private BlockPos findJobSiteFromEntityData(Villager villager, ClientLevel world, Predicate<Holder<PoiType>> predicate) {
        CompoundTag nbt = EntityDataSyncCompat.getEntityNbt(villager);
        if (nbt == null) {
            return null;
        }
        CompoundTag jobSiteMemory = VillagerLinkBackend.jobSiteMemory(nbt);
        Optional<GlobalPos> jobSite = GlobalPos.CODEC.parse(NbtOps.INSTANCE, jobSiteMemory).result();
        if (jobSite.isEmpty() || !jobSite.get().dimension().equals(world.dimension())) {
            return null;
        }
        BlockPos pos = jobSite.get().pos();
        return isJobSiteBlock(world, pos, predicate) ? pos : null;
    }

    private static boolean isJobSiteBlock(ClientLevel world, BlockPos pos, Predicate<Holder<PoiType>> predicate) {
        BlockState state = world.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        Optional<Holder<PoiType>> poi = PoiTypes.forState(state);
        return poi.isPresent() && predicate.test(poi.get());
    }

    private BlockPos findClosestJobSite(ClientLevel world, BlockPos origin, Predicate<Holder<PoiType>> predicate) {
        BlockPos closest = null;
        double closestDistSq = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int r = BLOCK_SEARCH_RADIUS;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = world.getBlockState(cursor);
                    if (state.isAir()) continue;

                    Optional<Holder<PoiType>> poi = PoiTypes.forState(state);
                    if (poi.isEmpty()) continue;
                    if (!predicate.test(poi.get())) continue;

                    double distSq = origin.distSqr(cursor);
                    if (distSq < closestDistSq) {
                        closestDistSq = distSq;
                        closest = cursor.immutable();
                    }
                }
            }
        }
        return closest;
    }

    /** 村人と職業ブロックの対応。VillagerLinkBackend が線を描くのに使う */
    Map<Villager, BlockPos> links() {
        return cachedLinks;
    }

    /** 見ている村人の職業ブロックの座標を HUD に出す。VillagerLinkBackend が登録した HUD イベントから呼ばれる */
    void drawJobSiteOverlay(Gfx gfx) {
        if (!isEnabled()) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        if (McClient.isHudHidden()) return;
        if (McClient.screen() != null) return;

        HitResult target = client.hitResult;
        if (target == null || target.getType() != HitResult.Type.ENTITY) return;
        Entity entity = ((EntityHitResult) target).getEntity();
        if (!(entity instanceof Villager villager)) return;

        BlockPos linked = cachedLinks.get(villager);
        if (linked == null) return;

        Font textRenderer = client.font;
        Component text = Component.translatable(
                "hud." + ASTTweaks.MOD_ID + ".villagerlink.jobsite",
                linked.getX(), linked.getY(), linked.getZ());
        int textWidth = textRenderer.width(text);

        int screenWidth = gfx.guiWidth();
        int screenHeight = gfx.guiHeight();

        // ホットバー上部に配置（ホットバー本体: 22px + HP/満腹度バー: 約10px + 余白）
        int x = (screenWidth - textWidth) / 2;
        int y = screenHeight - 59;

        gfx.fill(x - 4, y - 2, x + textWidth + 4, y + textRenderer.lineHeight + 2, 0x80000000);
        gfx.text(textRenderer, text, x, y, 0xFFFFFFFF);
    }
}
