package model;

import java.util.ArrayList;
import java.util.List;

/**
 * 多人牌山调试查看的静态快照。
 */
public class MultiPlayerWallDebugState {
    public static class HandRow {
        private final Wind wind;
        private final List<Integer> concealedTiles;

        public HandRow(Wind wind, List<Integer> concealedTiles) {
            this.wind = wind == null ? Wind.EAST : wind;
            this.concealedTiles = concealedTiles == null ? List.of() : new ArrayList<>(concealedTiles);
        }

        public Wind getWind() {
            return wind;
        }

        public List<Integer> getConcealedTiles() {
            return new ArrayList<>(concealedTiles);
        }
    }

    private final List<HandRow> handRows;
    private final List<Integer> liveWallTiles;
    private final int normalDrawCount;
    private final int rinshanBackfillCount;
    private final List<Integer> deadWallTilesInDebugOrder;
    private final List<Integer> indicatorTiles;
    private final int revealedDoraCount;
    private final List<Integer> rinshanTiles;
    private final int rinshanDrawCount;

    public MultiPlayerWallDebugState(
            List<HandRow> handRows,
            List<Integer> liveWallTiles,
            int normalDrawCount,
            int rinshanBackfillCount,
            List<Integer> deadWallTilesInDebugOrder,
            List<Integer> indicatorTiles,
            int revealedDoraCount,
            List<Integer> rinshanTiles,
            int rinshanDrawCount
    ) {
        this.handRows = handRows == null ? List.of() : new ArrayList<>(handRows);
        this.liveWallTiles = liveWallTiles == null ? List.of() : new ArrayList<>(liveWallTiles);
        this.normalDrawCount = normalDrawCount;
        this.rinshanBackfillCount = rinshanBackfillCount;
        this.deadWallTilesInDebugOrder = deadWallTilesInDebugOrder == null ? List.of() : new ArrayList<>(deadWallTilesInDebugOrder);
        this.indicatorTiles = indicatorTiles == null ? List.of() : new ArrayList<>(indicatorTiles);
        this.revealedDoraCount = revealedDoraCount;
        this.rinshanTiles = rinshanTiles == null ? List.of() : new ArrayList<>(rinshanTiles);
        this.rinshanDrawCount = rinshanDrawCount;
    }

    public List<HandRow> getHandRows() {
        return new ArrayList<>(handRows);
    }

    public List<Integer> getLiveWallTiles() {
        return new ArrayList<>(liveWallTiles);
    }

    public int getNormalDrawCount() {
        return normalDrawCount;
    }

    public int getRinshanBackfillCount() {
        return rinshanBackfillCount;
    }

    public List<Integer> getDeadWallTilesInDebugOrder() {
        return new ArrayList<>(deadWallTilesInDebugOrder);
    }

    public List<Integer> getIndicatorTiles() {
        return new ArrayList<>(indicatorTiles);
    }

    public int getRevealedDoraCount() {
        return revealedDoraCount;
    }

    public List<Integer> getRinshanTiles() {
        return new ArrayList<>(rinshanTiles);
    }

    public int getRinshanDrawCount() {
        return rinshanDrawCount;
    }
}
