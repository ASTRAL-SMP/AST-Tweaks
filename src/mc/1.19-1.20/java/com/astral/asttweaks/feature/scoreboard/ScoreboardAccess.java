package com.astral.asttweaks.feature.scoreboard;

import com.astral.asttweaks.feature.scoreboard.ScoreboardRenderer.ScoreEntry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

/**
 * スコアボード API の世代差（1.20.2 で DisplaySlot、1.20.3 で PlayerScoreEntry になった）を吸収する。
 */
final class ScoreboardAccess {
    private ScoreboardAccess() {}

    static Objective sidebarObjective(Scoreboard scoreboard) {
        return scoreboard.getDisplayObjective(1); // 1 = sidebar
    }

    /** サイドバーに出すスコア（並べ替え前） */
    static List<ScoreEntry> scores(Scoreboard scoreboard, Objective objective) {
        List<ScoreEntry> entries = new ArrayList<>();
        for (Score score : scoreboard.getPlayerScores(objective)) {
            if (score.getOwner() == null || score.getOwner().startsWith("#")) continue;
            entries.add(new ScoreEntry(score.getOwner(), Component.literal(score.getOwner()), score.getScore(),
                    Component.literal(String.valueOf(score.getScore())).withStyle(ChatFormatting.RED)));
        }
        return entries;
    }
}
