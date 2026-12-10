package com.astral.asttweaks.feature.lavahighlight;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.feature.Feature;

/**
 * Feature to highlight lava source blocks and flowing lava.
 * The tint is hooked into fluid rendering by LavaRenderHook (works with vanilla and Sodium).
 */
public class LavaHighlightFeature implements Feature {
    private final LavaHighlightConfig config;

    public LavaHighlightFeature() {
        this.config = new LavaHighlightConfig();
    }

    @Override
    public String getId() {
        return "lavahighlight";
    }

    @Override
    public String getName() {
        return "Lava Highlight";
    }

    @Override
    public void init() {
        LavaRenderHook.register(config);

        ASTTweaks.LOGGER.info("LavaHighlight feature initialized");
    }

    @Override
    public void tick() {
        // No tick needed - rendering is handled by the hook registered in init()
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        config.setEnabled(enabled);
    }

    public LavaHighlightConfig getConfig() {
        return config;
    }
}
