package com.astral.asttweaks.feature.starprompt;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.util.Links;
import com.astral.asttweaks.util.McClient;
import com.astral.asttweaks.util.gui.CompatScreen;
import com.astral.asttweaks.util.gui.Gfx;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * タイトル画面の上に出す、GitHub のスターをお願いするポップアップ。
 * 「GitHub でスターする」で Device Flow のログインを始め、許可されたらスターを付けて確認する。
 */
public class StarPromptScreen extends CompatScreen {

    private static final String KEY = "screen." + ASTTweaks.MOD_ID + ".starprompt.";
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_SPACING = 6;
    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_PADDING = 14;
    private static final int LINE_HEIGHT = 11;

    private enum State { PROMPT, CONNECTING, WAITING, STARRING, DONE, FAILED }

    private final Screen parent;
    private final StarPromptFeature feature;
    // 新しく始めたりキャンセルしたりするたびに増やし、古い処理の結果を捨てる
    private final AtomicInteger attempt = new AtomicInteger();

    private State state = State.PROMPT;
    private GitHubStarClient.DeviceCode deviceCode;
    private Component failure = Component.empty();
    private int buttonCount = 0;

    public StarPromptScreen(Screen parent, StarPromptFeature feature) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
        this.feature = feature;
    }

    @Override
    protected void init() {
        super.init();
        buttonCount = 0;
        switch (state) {
            case PROMPT -> {
                addButton("button.star", this::startStar);
                addButton("button.later", this::onClose);
            }
            case CONNECTING, STARRING -> addButton("button.cancel", this::cancel);
            case WAITING -> {
                addButton("button.openDevicePage", this::openDevicePage);
                addButton("button.cancel", this::cancel);
            }
            case DONE -> addButton("button.close", this::onClose);
            case FAILED -> {
                addButton("button.retry", this::startStar);
                addButton("button.openRepo", () -> Links.confirmAndOpen(StarPromptFeature.REPO_URL, this));
                addButton("button.close", this::onClose);
            }
        }
    }

    private void addButton(String key, Runnable action) {
        int y = buttonsTop() + buttonCount * (BUTTON_HEIGHT + BUTTON_SPACING);
        this.addRenderableWidget(Button.builder(Component.translatable(KEY + key), b -> action.run())
                .bounds((this.width - BUTTON_WIDTH) / 2, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build());
        buttonCount++;
    }

    private int buttonsTop() {
        return this.height / 2 + 10;
    }

    private void setState(State next) {
        this.state = next;
        this.rebuildWidgets();
    }

    private void startStar() {
        if (!GitHubStarClient.isConfigured()) {
            // ログイン用の GitHub App が未設定のあいだは、ページを開いて手動でスターしてもらう
            feature.remindLater();
            Links.confirmAndOpen(StarPromptFeature.REPO_URL, parent);
            return;
        }
        int id = attempt.incrementAndGet();
        setState(State.CONNECTING);
        Thread worker = new Thread(() -> {
            try {
                GitHubStarClient.DeviceCode code = GitHubStarClient.requestDeviceCode();
                onMainThread(id, () -> {
                    deviceCode = code;
                    setState(State.WAITING);
                });
                String token = GitHubStarClient.pollAccessToken(code, () -> attempt.get() != id);
                onMainThread(id, () -> setState(State.STARRING));
                GitHubStarClient.ensureStarred(token);
                Minecraft.getInstance().execute(feature::markVerified);
                onMainThread(id, () -> setState(State.DONE));
            } catch (GitHubStarClient.AuthorizationAbortedException e) {
                String reason = e.getMessage();
                if (!"cancelled".equals(reason)) {
                    fail(id, Component.translatable(KEY + ("access_denied".equals(reason) ? "error.denied" : "error.expired")));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                ASTTweaks.LOGGER.warn("StarPrompt: GitHub request failed: {}", e.getMessage());
                fail(id, Component.translatable(KEY + "error.network"));
            }
        }, "AST-Tweaks GitHub Star");
        worker.setDaemon(true);
        worker.start();
    }

    private void fail(int id, Component reason) {
        onMainThread(id, () -> {
            failure = reason;
            setState(State.FAILED);
        });
    }

    // リンクの確認画面を開いている間も進めたいので、表示中かどうかは見ない（戻ったときに init で作り直される）
    private void onMainThread(int id, Runnable action) {
        Minecraft.getInstance().execute(() -> {
            if (attempt.get() == id) {
                action.run();
            }
        });
    }

    private void openDevicePage() {
        if (deviceCode == null || this.minecraft == null) {
            return;
        }
        this.minecraft.keyboardHandler.setClipboard(deviceCode.userCode());
        Links.confirmAndOpen(deviceCode.verificationUri(), this);
    }

    private void cancel() {
        attempt.incrementAndGet();
        setState(State.PROMPT);
    }

    @Override
    public void onClose() {
        attempt.incrementAndGet();
        if (state != State.DONE) {
            feature.remindLater();
        }
        McClient.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void draw(Gfx gfx, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(PANEL_WIDTH, this.width - 20);
        int panelX = (this.width - panelWidth) / 2;
        int textWidth = panelWidth - PANEL_PADDING * 2;

        List<FormattedCharSequence> lines = new ArrayList<>();
        Component highlight = null;
        switch (state) {
            case PROMPT -> lines.addAll(this.font.split(Component.translatable(KEY + "description"), textWidth));
            case CONNECTING -> lines.addAll(this.font.split(Component.translatable(KEY + "status.connecting"), textWidth));
            case WAITING -> {
                lines.addAll(this.font.split(Component.translatable(KEY + "status.waiting", deviceCode.verificationUri()), textWidth));
                highlight = Component.literal(deviceCode.userCode()).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
            }
            case STARRING -> lines.addAll(this.font.split(Component.translatable(KEY + "status.starring"), textWidth));
            case DONE -> lines.addAll(this.font.split(Component.translatable(KEY + "status.done").withStyle(ChatFormatting.GREEN), textWidth));
            case FAILED -> {
                lines.addAll(this.font.split(failure.copy().withStyle(ChatFormatting.RED), textWidth));
                lines.addAll(this.font.split(Component.translatable(KEY + "status.manual"), textWidth));
            }
        }

        int contentHeight = (LINE_HEIGHT + 4) + (LINE_HEIGHT + 6) + lines.size() * LINE_HEIGHT
                + (highlight != null ? LINE_HEIGHT / 2 + LINE_HEIGHT : 0);
        int panelTop = buttonsTop() - 8 - contentHeight - PANEL_PADDING;
        int panelBottom = buttonsTop() + buttonCount * (BUTTON_HEIGHT + BUTTON_SPACING) - BUTTON_SPACING + PANEL_PADDING;

        gfx.fill(panelX, panelTop, panelX + panelWidth, panelBottom, 0xC0101010);
        gfx.hLine(panelX, panelX + panelWidth - 1, panelTop, 0xFF404040);
        gfx.hLine(panelX, panelX + panelWidth - 1, panelBottom - 1, 0xFF404040);
        gfx.vLine(panelX, panelTop, panelBottom - 1, 0xFF404040);
        gfx.vLine(panelX + panelWidth - 1, panelTop, panelBottom - 1, 0xFF404040);

        int y = panelTop + PANEL_PADDING;
        gfx.centeredText(this.font, this.title, this.width / 2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT + 4;
        gfx.centeredText(this.font, Component.translatable(KEY + "heading").withStyle(ChatFormatting.YELLOW), this.width / 2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT + 6;
        for (FormattedCharSequence line : lines) {
            gfx.text(this.font, line, (this.width - this.font.width(line)) / 2, y, 0xFFCCCCCC);
            y += LINE_HEIGHT;
        }
        if (highlight != null) {
            y += LINE_HEIGHT / 2;
            gfx.centeredText(this.font, highlight, this.width / 2, y, 0xFFFFFFFF);
        }

        renderWidgets(gfx, mouseX, mouseY, delta);
    }
}
