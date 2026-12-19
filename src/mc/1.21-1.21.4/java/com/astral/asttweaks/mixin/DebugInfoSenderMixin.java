package com.astral.asttweaks.mixin;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.common.custom.BrainDebugPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla's {@code DebugPackets.sendEntityBrain} is an empty stub, so the client's
 * {@code BrainDebugRenderer} never receives villager brains in unmodified play.
 * This sends a {@link BrainDebugPayload} for villagers with the fields Villager Link reads
 * (the POIs the villager holds); the rest are left empty.
 *
 * Effective scope: integrated server (singleplayer / LAN host) only — the
 * mod isn't loaded on dedicated servers.
 */
@Mixin(DebugPackets.class)
public abstract class DebugInfoSenderMixin {

    /** Per-entity last-send tick. Weak keys prevent the map from pinning despawned entities. */
    private static final WeakHashMap<LivingEntity, Long> asttweaks$lastSent = new WeakHashMap<>();
    private static final long ASTTWEAKS_THROTTLE_TICKS = 20L;

    @Invoker("sendPacketToAllPlayers")
    private static void asttweaks$sendToAll(ServerLevel world, CustomPacketPayload payload) {
        throw new AssertionError();
    }

    @Inject(method = "sendEntityBrain(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"))
    private static void asttweaks$sendBrainDebugData(LivingEntity entity, CallbackInfo ci) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (!(entity instanceof Villager villager)) return;

        long now = level.getGameTime();
        Long last = asttweaks$lastSent.get(entity);
        if (last != null && now - last < ASTTWEAKS_THROTTLE_TICKS) return;
        asttweaks$lastSent.put(entity, now);

        // Same memories vanilla used to send before 1.20.5
        Brain<Villager> brain = villager.getBrain();
        Set<BlockPos> pois = asttweaks$positions(brain,
                MemoryModuleType.JOB_SITE, MemoryModuleType.HOME, MemoryModuleType.MEETING_POINT);
        Set<BlockPos> potentialPois = asttweaks$positions(brain, MemoryModuleType.POTENTIAL_JOB_SITE);

        BrainDebugPayload.BrainDump dump = new BrainDebugPayload.BrainDump(
                villager.getUUID(), villager.getId(), villager.getScoreboardName(),
                villager.getVillagerData().getProfession().toString(), villager.getVillagerXp(),
                villager.getHealth(), villager.getMaxHealth(), villager.position(),
                "", null, false, 0,
                List.of(), List.of(), List.of(), List.of(),
                pois, potentialPois);
        asttweaks$sendToAll(level, new BrainDebugPayload(dump));
    }

    @SafeVarargs
    private static Set<BlockPos> asttweaks$positions(Brain<?> brain, MemoryModuleType<GlobalPos>... types) {
        return Stream.of(types)
                .map(brain::getMemory)
                .flatMap(Optional::stream)
                .map(GlobalPos::pos)
                .collect(Collectors.toSet());
    }
}
