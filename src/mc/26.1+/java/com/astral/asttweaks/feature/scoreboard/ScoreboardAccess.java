package com.astral.asttweaks.feature.scoreboard;

import com.astral.asttweaks.feature.scoreboard.ScoreboardRenderer.ScoreEntry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;

/**
 * スコアボード API の世代差（1.20.2 で DisplaySlot、1.20.3 で PlayerScoreEntry になった）を吸収する。
 */
final class ScoreboardAccess {
    private ScoreboardAccess() {}

    static Objective sidebarObjective(Scoreboard scoreboard) {
        return scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
    }

    /** サイドバーに出すスコア（並べ替え前） */
    static List<ScoreEntry> scores(Scoreboard scoreboard, Objective objective) {
        List<ScoreEntry> entries = new ArrayList<>();
        NumberFormat numberFormat = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
        for (PlayerScoreEntry score : scoreboard.listPlayerScores(objective)) {
            if (score.isHidden()) continue;
            entries.add(new ScoreEntry(score.owner(), score.ownerName(), score.value(), score.formatValue(numberFormat)));
        }
        return entries;
    }
}
