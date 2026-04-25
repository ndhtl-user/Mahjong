package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示多人牌桌中一个座位的展示状态。
 */
public class PlayerSeatState {
    private final TableSide side;
    private final String name;
    private final String title;
    private final int score;
    private final Wind seatWind;
    private final int concealedTileCount;
    private final List<Integer> visibleTiles;
    private final List<Integer> riverTiles;
    private final List<OpenMeld> openMelds;
    private final boolean hasDrawnTile;
    private final int riichiTileIndex;
    private final boolean localPlayer;

    /**
     * 创建一个座位状态。
     *
     * @param side 座位方位
     * @param name 玩家名
     * @param title 玩家称号
     * @param score 当前分数
     * @param seatWind 门风
     * @param concealedTileCount 暗手牌张数
     * @param visibleTiles 可见手牌
     * @param riverTiles 牌河
     * @param openMelds 副露面子
     * @param hasDrawnTile 当前是否有摸牌
     * @param riichiTileIndex 立直横置牌下标；若无则为 -1
     * @param localPlayer 是否为本家
     */
    public PlayerSeatState(
            TableSide side,
            String name,
            String title,
            int score,
            Wind seatWind,
            int concealedTileCount,
            List<Integer> visibleTiles,
            List<Integer> riverTiles,
            List<OpenMeld> openMelds,
            boolean hasDrawnTile,
            int riichiTileIndex,
            boolean localPlayer
    ) {
        this.side = side;
        this.name = name;
        this.title = title;
        this.score = score;
        this.seatWind = seatWind;
        this.concealedTileCount = concealedTileCount;
        this.visibleTiles = visibleTiles == null ? List.of() : new ArrayList<>(visibleTiles);
        this.riverTiles = riverTiles == null ? List.of() : new ArrayList<>(riverTiles);
        this.openMelds = openMelds == null ? List.of() : new ArrayList<>(openMelds);
        this.hasDrawnTile = hasDrawnTile;
        this.riichiTileIndex = riichiTileIndex;
        this.localPlayer = localPlayer;
    }

    /**
     * 为兼容旧调用点创建不含副露的座位状态。
     */
    public PlayerSeatState(
            TableSide side,
            String name,
            String title,
            int score,
            Wind seatWind,
            int concealedTileCount,
            List<Integer> visibleTiles,
            List<Integer> riverTiles,
            int riichiTileIndex,
            boolean localPlayer
    ) {
        this(side, name, title, score, seatWind, concealedTileCount, visibleTiles, riverTiles, List.of(), false, riichiTileIndex, localPlayer);
    }

    public TableSide getSide() {
        return side;
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public int getScore() {
        return score;
    }

    public Wind getSeatWind() {
        return seatWind;
    }

    public int getConcealedTileCount() {
        return concealedTileCount;
    }

    public List<Integer> getVisibleTiles() {
        return new ArrayList<>(visibleTiles);
    }

    public List<Integer> getRiverTiles() {
        return new ArrayList<>(riverTiles);
    }

    public List<OpenMeld> getOpenMelds() {
        return new ArrayList<>(openMelds);
    }

    public boolean hasDrawnTile() {
        return hasDrawnTile;
    }

    public int getRiichiTileIndex() {
        return riichiTileIndex;
    }

    public boolean isLocalPlayer() {
        return localPlayer;
    }
}
