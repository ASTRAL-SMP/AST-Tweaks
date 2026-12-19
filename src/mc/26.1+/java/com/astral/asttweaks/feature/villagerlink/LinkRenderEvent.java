package com.astral.asttweaks.feature.villagerlink;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * ワールド描画の抽出が終わったときのイベント（Fabric API 側の名前が 26.1 で World から Level に変わった）。
 */
final class LinkRenderEvent {
    private LinkRenderEvent() {}

    /** listener には部分ティックが渡る */
    static void register(Consumer<Float> listener) {
        LevelRenderEvents.END_EXTRACTION.register(context ->
                listener.accept(context.deltaTracker().getGameTimeDeltaPartialTick(false)));
    }
}
