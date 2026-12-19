package com.astral.asttweaks.feature.starprompt;

import com.astral.asttweaks.config.ModConfig;
import com.astral.asttweaks.feature.Feature;
import com.astral.asttweaks.feature.FeatureManager;
import com.astral.asttweaks.feature.updatechecker.UpdateCheckerFeature;
import com.astral.asttweaks.util.McClient;
import java.util.concurrent.TimeUnit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * タイトル画面で GitHub のスターをお願いするポップアップを出す。
 * 初回起動の 1 日後から 7 日おきに出し、GitHub でスターを確認できたら以後は出さない。
 */
public class StarPromptFeature implements Feature {

    public static final String REPO_URL = "https://github.com/ASTRAL-SMP/AST-Tweaks";
    private static final long FIRST_DELAY_MS = TimeUnit.DAYS.toMillis(1);
    private static final long REMIND_INTERVAL_MS = TimeUnit.DAYS.toMillis(7);

    private boolean attemptedThisSession = false;

    @Override
    public String getId() {
        return "starprompt";
    }

    @Override
    public String getName() {
        return "Star Prompt";
    }

    @Override
    public void init() {
        ModConfig config = ModConfig.getInstance();
        if (!config.starPromptVerified && config.starPromptNextAt <= 0) {
            config.starPromptNextAt = System.currentTimeMillis() + FIRST_DELAY_MS;
            config.save();
        }

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen) || attemptedThisSession || !isDue()) {
                return;
            }
            // アップデートのポップアップが出るセッションでは出さない（次回以降の起動に回す）
            UpdateCheckerFeature updateChecker = FeatureManager.getInstance().getUpdateCheckerFeature();
            if (updateChecker != null && updateChecker.shouldShowTitlePopup()) {
                return;
            }
            attemptedThisSession = true;
            client.execute(() -> {
                if (McClient.screen() == screen) {
                    McClient.setScreen(new StarPromptScreen(screen, this));
                }
            });
        });
    }

    private boolean isDue() {
        ModConfig config = ModConfig.getInstance();
        return !config.starPromptVerified && System.currentTimeMillis() >= config.starPromptNextAt;
    }

    /** 確認できないまま閉じたときは、7 日後にまた出す */
    void remindLater() {
        ModConfig config = ModConfig.getInstance();
        config.starPromptNextAt = System.currentTimeMillis() + REMIND_INTERVAL_MS;
        config.save();
    }

    void markVerified() {
        ModConfig config = ModConfig.getInstance();
        config.starPromptVerified = true;
        config.save();
    }

    @Override
    public void tick() {
    }

    /** スターを確認できるまで有効 */
    @Override
    public boolean isEnabled() {
        return !ModConfig.getInstance().starPromptVerified;
    }

    /** スターの確認でだけ止まるので、外からは切り替えない */
    @Override
    public void setEnabled(boolean enabled) {
    }
}
