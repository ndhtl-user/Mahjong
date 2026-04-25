package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示多人牌桌 UI 需要的聚合状态。
 */
public class MultiPlayerTableState {
    private final MahjongVariant variant;
    private final String matchLabel;
    private final String roundLabel;
    private final int honbaCount;
    private final int kyotakuCount;
    private final int remainingCount;
    private final boolean roundResultVisible;
    private final boolean exhaustiveDraw;
    private final boolean matchFinished;
    private final String resultLabel;
    private final Integer settlementWinningTile;
    private final TableSide settlementWinnerSide;
    private final RiichiSettlementResult settlementResult;
    private final List<Integer> allDoraIndicators;
    private final List<Integer> visibleDoraIndicators;
    private final List<Integer> allUraIndicators;
    private final int visibleUraCount;
    private final java.util.Map<TableSide, Integer> settlementScoreDeltas;
    private final List<PlayerSeatState> seats;
    private final List<PlayerSeatState> exhaustiveDrawTenpaiSeats;
    private final List<PlayerSeatState> rankingSeats;

    /**
     * 创建多人牌桌状态。
     *
     * @param variant 玩法类型
     * @param matchLabel 牌桌标题
     * @param roundLabel 局面文本
     * @param honbaCount 本场数
     * @param kyotakuCount 供托数
     * @param remainingCount 牌山剩余数
     * @param roundResultVisible 是否显示小局结果层
     * @param exhaustiveDraw 是否为荒牌流局展示
     * @param matchFinished 是否为整场结束展示
     * @param resultLabel 结果标签
     * @param settlementWinningTile 结算时的和牌张
     * @param settlementResult 结算结果
     * @param allDoraIndicators 全部宝牌指示牌
     * @param visibleDoraIndicators 可见宝牌指示牌
     * @param allUraIndicators 全部里宝牌指示牌
     * @param visibleUraCount 当前可见里宝牌数量
     * @param settlementScoreDeltas 结算点差
     * @param seats 座位状态
     * @param exhaustiveDrawTenpaiSeats 荒牌流局时的听牌家
     * @param rankingSeats 终局排名
     */
    public MultiPlayerTableState(
            MahjongVariant variant,
            String matchLabel,
            String roundLabel,
            int honbaCount,
            int kyotakuCount,
            int remainingCount,
            boolean roundResultVisible,
            boolean exhaustiveDraw,
            boolean matchFinished,
            String resultLabel,
            Integer settlementWinningTile,
            TableSide settlementWinnerSide,
            RiichiSettlementResult settlementResult,
            List<Integer> allDoraIndicators,
            List<Integer> visibleDoraIndicators,
            List<Integer> allUraIndicators,
            int visibleUraCount,
            java.util.Map<TableSide, Integer> settlementScoreDeltas,
            List<PlayerSeatState> seats,
            List<PlayerSeatState> exhaustiveDrawTenpaiSeats,
            List<PlayerSeatState> rankingSeats
    ) {
        this.variant = variant;
        this.matchLabel = matchLabel;
        this.roundLabel = roundLabel;
        this.honbaCount = honbaCount;
        this.kyotakuCount = kyotakuCount;
        this.remainingCount = remainingCount;
        this.roundResultVisible = roundResultVisible;
        this.exhaustiveDraw = exhaustiveDraw;
        this.matchFinished = matchFinished;
        this.resultLabel = resultLabel;
        this.settlementWinningTile = settlementWinningTile;
        this.settlementWinnerSide = settlementWinnerSide;
        this.settlementResult = settlementResult == null ? new RiichiSettlementResult() : settlementResult;
        this.allDoraIndicators = allDoraIndicators == null ? List.of() : new ArrayList<>(allDoraIndicators);
        this.visibleDoraIndicators = visibleDoraIndicators == null ? List.of() : new ArrayList<>(visibleDoraIndicators);
        this.allUraIndicators = allUraIndicators == null ? List.of() : new ArrayList<>(allUraIndicators);
        this.visibleUraCount = visibleUraCount;
        java.util.EnumMap<TableSide, Integer> scoreDeltaMap = new java.util.EnumMap<>(TableSide.class);
        if (settlementScoreDeltas != null) {
            scoreDeltaMap.putAll(settlementScoreDeltas);
        }
        this.settlementScoreDeltas = scoreDeltaMap;
        this.seats = seats == null ? List.of() : new ArrayList<>(seats);
        this.exhaustiveDrawTenpaiSeats = exhaustiveDrawTenpaiSeats == null ? List.of() : new ArrayList<>(exhaustiveDrawTenpaiSeats);
        this.rankingSeats = rankingSeats == null ? List.of() : new ArrayList<>(rankingSeats);
    }

    /**
     * 为兼容旧调用点创建默认不显示结果层的牌桌状态。
     */
    public MultiPlayerTableState(
            MahjongVariant variant,
            String matchLabel,
            String roundLabel,
            int honbaCount,
            int kyotakuCount,
            int remainingCount,
            boolean exhaustiveDraw,
            boolean matchFinished,
            String resultLabel,
            Integer settlementWinningTile,
            List<Integer> visibleDoraIndicators,
            List<PlayerSeatState> seats,
            List<PlayerSeatState> rankingSeats
    ) {
        this(
                variant,
                matchLabel,
                roundLabel,
                honbaCount,
                kyotakuCount,
                remainingCount,
                false,
                exhaustiveDraw,
                matchFinished,
                resultLabel,
                settlementWinningTile,
                null,
                new RiichiSettlementResult(),
                visibleDoraIndicators,
                visibleDoraIndicators,
                List.of(),
                0,
                java.util.Map.of(),
                seats,
                List.of(),
                rankingSeats
        );
    }

    public MahjongVariant getVariant() {
        return variant;
    }

    public String getMatchLabel() {
        return matchLabel;
    }

    public String getRoundLabel() {
        return roundLabel;
    }

    public int getHonbaCount() {
        return honbaCount;
    }

    public int getKyotakuCount() {
        return kyotakuCount;
    }

    public int getRemainingCount() {
        return remainingCount;
    }

    public boolean isRoundResultVisible() {
        return roundResultVisible;
    }

    public boolean isExhaustiveDraw() {
        return exhaustiveDraw;
    }

    public boolean isMatchFinished() {
        return matchFinished;
    }

    public String getResultLabel() {
        return resultLabel;
    }

    public Integer getSettlementWinningTile() {
        return settlementWinningTile;
    }

    public TableSide getSettlementWinnerSide() {
        return settlementWinnerSide;
    }

    public RiichiSettlementResult getSettlementResult() {
        return settlementResult;
    }

    public List<Integer> getAllDoraIndicators() {
        return new ArrayList<>(allDoraIndicators);
    }

    public List<Integer> getVisibleDoraIndicators() {
        return new ArrayList<>(visibleDoraIndicators);
    }

    public List<Integer> getAllUraIndicators() {
        return new ArrayList<>(allUraIndicators);
    }

    public int getVisibleUraCount() {
        return visibleUraCount;
    }

    public java.util.Map<TableSide, Integer> getSettlementScoreDeltas() {
        java.util.EnumMap<TableSide, Integer> copy = new java.util.EnumMap<>(TableSide.class);
        copy.putAll(settlementScoreDeltas);
        return copy;
    }

    public List<PlayerSeatState> getSeats() {
        return new ArrayList<>(seats);
    }

    public List<PlayerSeatState> getExhaustiveDrawTenpaiSeats() {
        return new ArrayList<>(exhaustiveDrawTenpaiSeats);
    }

    public List<PlayerSeatState> getRankingSeats() {
        return new ArrayList<>(rankingSeats);
    }

    /**
     * 按方位获取指定座位。
     *
     * @param side 牌桌方位
     * @return 对应座位状态；若不存在则返回 null
     */
    public PlayerSeatState findSeat(TableSide side) {
        for (PlayerSeatState seat : seats) {
            if (seat.getSide() == side) {
                return seat;
            }
        }
        return null;
    }
}
