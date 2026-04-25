package gui;

import model.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用结算覆盖层的数据快照。
 */
public class SettlementOverlayData {
    public static class ScoreChangeEntry {
        private final String label;
        private final int score;
        private final int delta;

        public ScoreChangeEntry(String label, int score, int delta) {
            this.label = label == null ? "" : label;
            this.score = score;
            this.delta = delta;
        }

        public String getLabel() {
            return label;
        }

        public int getScore() {
            return score;
        }

        public int getDelta() {
            return delta;
        }
    }

    private final boolean visible;
    private final String methodLabel;
    private final Wind seatWind;
    private final Wind prevailingWind;
    private final List<Integer> handTiles;
    private final List<OpenMeld> openMelds;
    private final Integer winningTile;
    private final List<Integer> allDoraIndicators;
    private final int visibleDoraCount;
    private final List<Integer> allUraIndicators;
    private final int visibleUraCount;
    private final List<ScoringItem> scoringItems;
    private final int han;
    private final int fu;
    private final int points;
    private final String limitText;
    private final List<ScoreChangeEntry> scoreChangeEntries;
    private final boolean summaryOnly;

    public SettlementOverlayData(
            boolean visible,
            String methodLabel,
            Wind seatWind,
            Wind prevailingWind,
            List<Integer> handTiles,
            List<OpenMeld> openMelds,
            Integer winningTile,
            List<Integer> allDoraIndicators,
            int visibleDoraCount,
            List<Integer> allUraIndicators,
            int visibleUraCount,
            List<ScoringItem> scoringItems,
            int han,
            int fu,
            int points,
            String limitText,
            List<ScoreChangeEntry> scoreChangeEntries,
            boolean summaryOnly
    ) {
        this.visible = visible;
        this.methodLabel = methodLabel == null ? "" : methodLabel;
        this.seatWind = seatWind == null ? Wind.EAST : seatWind;
        this.prevailingWind = prevailingWind == null ? Wind.EAST : prevailingWind;
        this.handTiles = handTiles == null ? List.of() : new ArrayList<>(handTiles);
        this.openMelds = openMelds == null ? List.of() : new ArrayList<>(openMelds);
        this.winningTile = winningTile;
        this.allDoraIndicators = allDoraIndicators == null ? List.of() : new ArrayList<>(allDoraIndicators);
        this.visibleDoraCount = visibleDoraCount;
        this.allUraIndicators = allUraIndicators == null ? List.of() : new ArrayList<>(allUraIndicators);
        this.visibleUraCount = visibleUraCount;
        this.scoringItems = scoringItems == null ? List.of() : new ArrayList<>(scoringItems);
        this.han = han;
        this.fu = fu;
        this.points = points;
        this.limitText = limitText == null ? "" : limitText;
        this.scoreChangeEntries = scoreChangeEntries == null ? List.of() : new ArrayList<>(scoreChangeEntries);
        this.summaryOnly = summaryOnly;
    }

    public boolean isVisible() {
        return visible;
    }

    public String getMethodLabel() {
        return methodLabel;
    }

    public Wind getSeatWind() {
        return seatWind;
    }

    public Wind getPrevailingWind() {
        return prevailingWind;
    }

    public List<Integer> getHandTiles() {
        return new ArrayList<>(handTiles);
    }

    public List<OpenMeld> getOpenMelds() {
        return new ArrayList<>(openMelds);
    }

    public Integer getWinningTile() {
        return winningTile;
    }

    public List<Integer> getAllDoraIndicators() {
        return new ArrayList<>(allDoraIndicators);
    }

    public int getVisibleDoraCount() {
        return visibleDoraCount;
    }

    public List<Integer> getAllUraIndicators() {
        return new ArrayList<>(allUraIndicators);
    }

    public int getVisibleUraCount() {
        return visibleUraCount;
    }

    public List<ScoringItem> getScoringItems() {
        return new ArrayList<>(scoringItems);
    }

    public int getHan() {
        return han;
    }

    public int getFu() {
        return fu;
    }

    public int getPoints() {
        return points;
    }

    public String getLimitText() {
        return limitText;
    }

    public List<ScoreChangeEntry> getScoreChangeEntries() {
        return new ArrayList<>(scoreChangeEntries);
    }

    public boolean isSummaryOnly() {
        return summaryOnly;
    }
}
