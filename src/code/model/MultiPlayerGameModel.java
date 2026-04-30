package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 多人模式最小回合模型，仅实现发牌、摸牌与打牌。
 */
public class MultiPlayerGameModel implements MultiPlayerTableRuntime {
    private static final int[] DRAGON_TILES = {35, 36, 37};
    private static final int[] WIND_TILES = {31, 32, 33, 34};
    private final MahjongRuleSet ruleSet;
    private final TileOperator operator = new TileOperator();
    private final RiichiHuChecker checker = new RiichiHuChecker();
    private final RiichiYakuEvaluator yakuEvaluator = new RiichiYakuEvaluator();
    private final Wall wall;
    private final Map<TableSide, MultiPlayerSeatModel> seats = new EnumMap<>(TableSide.class);
    private final Map<TableSide, Integer> initialSeatPriority = new EnumMap<>(TableSide.class);
    private final MultiPlayerPendingActionState pendingActionState = new MultiPlayerPendingActionState();

    private String matchLabel;
    private String roundLabel;
    private int honbaCount;
    private int kyotakuCount;
    private Wind prevailingWind;
    private int roundNumber;
    private TableSide dealerSide;
    private TableSide currentTurnSide;
    private TableSide localPlayerSide;
    private boolean roundOver;
    private boolean matchFinished;
    private String resultLabel = "";
    private String message = "";
    private Integer settlementWinningTile;
    private TableSide settlementWinnerSide;
    private RiichiSettlementResult settlementResult = new RiichiSettlementResult();
    private final Map<TableSide, Integer> settlementScoreDeltas = new EnumMap<>(TableSide.class);
    private TableSide lastActionSide;
    private MultiPlayerActionType lastActionType = MultiPlayerActionType.NONE;
    private int lastActionSerial;
    private boolean debugRoundLoaded;
    private boolean showcaseModeEnabled = false;
    private boolean bustEnabled;
    private boolean riichiKanHandShapeRuleEnabled = true;
    private boolean riichiKanWaitShapeRuleEnabled = true;
    private boolean riichiKanSokanRuleEnabled = true;
    private boolean abortiveDrawKyuushuukyuuhaiEnabled = true;
    private boolean abortiveDrawSuufonRendaEnabled = true;
    private boolean abortiveDrawSuukaikanEnabled = true;
    private boolean abortiveDrawSuuchaRiichiEnabled = true;
    private boolean abortiveDrawSanchahouEnabled = false;
    private boolean localSameTurnFuriten;
    private boolean localRiichiFuriten;
    private final List<TableSide> exhaustiveDrawTenpaiSides = new ArrayList<>();
    private int lastDiscardHandIndex = -1;
    private boolean lastDiscardWasDrawnTile = true;
    private Integer lastDiscardTile;
    private TableSide pendingNagashiManganWinnerSide;
    private int wallDebugInitialDrawCount;
    private String pendingVoiceActionName;
    private int pendingVoiceActionSerial;

    /**
     * 创建多人最小对局模型。
     *
     * @param ruleSet 玩法规则
     */
    public MultiPlayerGameModel(MahjongRuleSet ruleSet) {
        this.ruleSet = ruleSet;
        this.wall = new Wall(ruleSet.createRuleConfig());
        initializeSeatModels(ruleSet.createPreviewTableState());
    }

    /**
     * 开始新的一局。
     */
    public void startNewRound() {
        if (showcaseModeEnabled) {
            startShowcaseRound();
            return;
        }
        wall.shuffle();
        debugRoundLoaded = false;
        roundOver = false;
        matchFinished = false;
        resultLabel = "";
        settlementWinningTile = null;
        settlementWinnerSide = null;
        settlementResult = new RiichiSettlementResult();
        settlementScoreDeltas.clear();
        pendingNagashiManganWinnerSide = null;
        wallDebugInitialDrawCount = 0;
        updateRoundLabel();
        applySeatWindsForDealer();
        clearLastAction();
        pendingActionState.clear();
        localSameTurnFuriten = false;
        localRiichiFuriten = false;
        exhaustiveDrawTenpaiSides.clear();

        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.resetForRound();
            seat.dealInitialHand(operator, wall);
        }

        currentTurnSide = dealerSide;
        drawForCurrentTurn();
    }

    /**
     * 以默认起始点数开始新的半庄。
     */
    public void startNewMatch() {
        debugRoundLoaded = false;
        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.resetScore();
        }
        kyotakuCount = 0;
        prevailingWind = Wind.EAST;
        roundNumber = 1;
        dealerSide = localPlayerSide;
        settlementWinningTile = null;
        settlementWinnerSide = null;
        settlementResult = new RiichiSettlementResult();
        settlementScoreDeltas.clear();
        pendingNagashiManganWinnerSide = null;
        wallDebugInitialDrawCount = 0;
        pendingActionState.clear();
        localSameTurnFuriten = false;
        localRiichiFuriten = false;
        exhaustiveDrawTenpaiSides.clear();
        updateRoundLabel();
        applySeatWindsForDealer();
        startNewRound();
    }

    public String getMessage() {
        return message;
    }

    public boolean isShowcaseModeEnabled() {
        return showcaseModeEnabled;
    }

    public boolean isBustEnabled() {
        return bustEnabled;
    }

    public void toggleBustEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            bustEnabled = false;
            return;
        }
        bustEnabled = !bustEnabled;
    }

    public boolean isRiichiKanHandShapeRuleEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && riichiKanHandShapeRuleEnabled;
    }

    public void toggleRiichiKanHandShapeRuleEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            riichiKanHandShapeRuleEnabled = false;
            return;
        }
        riichiKanHandShapeRuleEnabled = !riichiKanHandShapeRuleEnabled;
    }

    public boolean isRiichiKanWaitShapeRuleEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && riichiKanWaitShapeRuleEnabled;
    }

    public void toggleRiichiKanWaitShapeRuleEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            riichiKanWaitShapeRuleEnabled = false;
            return;
        }
        riichiKanWaitShapeRuleEnabled = !riichiKanWaitShapeRuleEnabled;
    }

    public boolean isRiichiKanSokanRuleEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && riichiKanSokanRuleEnabled;
    }

    public void toggleRiichiKanSokanRuleEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            riichiKanSokanRuleEnabled = false;
            return;
        }
        riichiKanSokanRuleEnabled = !riichiKanSokanRuleEnabled;
    }

    public boolean isAbortiveDrawKyuushuukyuuhaiEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && abortiveDrawKyuushuukyuuhaiEnabled;
    }

    public void toggleAbortiveDrawKyuushuukyuuhaiEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            abortiveDrawKyuushuukyuuhaiEnabled = false;
            return;
        }
        abortiveDrawKyuushuukyuuhaiEnabled = !abortiveDrawKyuushuukyuuhaiEnabled;
    }

    public boolean isAbortiveDrawSuufonRendaEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && abortiveDrawSuufonRendaEnabled;
    }

    public void toggleAbortiveDrawSuufonRendaEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            abortiveDrawSuufonRendaEnabled = false;
            return;
        }
        abortiveDrawSuufonRendaEnabled = !abortiveDrawSuufonRendaEnabled;
    }

    public boolean isAbortiveDrawSuukaikanEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && abortiveDrawSuukaikanEnabled;
    }

    public void toggleAbortiveDrawSuukaikanEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            abortiveDrawSuukaikanEnabled = false;
            return;
        }
        abortiveDrawSuukaikanEnabled = !abortiveDrawSuukaikanEnabled;
    }

    public boolean isAbortiveDrawSuuchaRiichiEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && abortiveDrawSuuchaRiichiEnabled;
    }

    public void toggleAbortiveDrawSuuchaRiichiEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            abortiveDrawSuuchaRiichiEnabled = false;
            return;
        }
        abortiveDrawSuuchaRiichiEnabled = !abortiveDrawSuuchaRiichiEnabled;
    }

    public boolean isAbortiveDrawSanchahouEnabled() {
        return ruleSet.getVariant() == MahjongVariant.RIICHI && abortiveDrawSanchahouEnabled;
    }

    public void toggleAbortiveDrawSanchahouEnabled() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            abortiveDrawSanchahouEnabled = false;
            return;
        }
        abortiveDrawSanchahouEnabled = !abortiveDrawSanchahouEnabled;
    }

    public void toggleShowcaseMode() {
        showcaseModeEnabled = !showcaseModeEnabled;
        debugRoundLoaded = false;
        wallDebugInitialDrawCount = 0;
        startNewRound();
    }

    /**
     * 获取当前行动方位。
     *
     * @return 当前轮到的方位
     */
    public TableSide getCurrentTurnSide() {
        return currentTurnSide;
    }

    /**
     * 判断指定方位的立直棒当前是否应显示。
     *
     * @param side 方位
     * @return 若应显示立直棒则返回 true
     */
    public boolean isRiichiStickVisible(TableSide side) {
        if (side == null || !seats.containsKey(side)) {
            return false;
        }
        return getSeat(side).isRiichiStickVisible();
    }

    public boolean isLocalTurn() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !roundOver
                && !matchFinished
                && currentTurnSide == localPlayerSide
                && (localSeat.getDrawnTile() != null || localSeat.isPendingDiscardAfterCall());
    }

    /**
     * 判断当前是否正等待本家对上一张弃牌做出鸣牌/和牌选择。
     *
     * @return 若待动作窗口已开启则返回 true
     */
    public boolean hasPendingActionWindow() {
        return pendingActionState.isOpen();
    }

    /**
     * 判断某个多人动作按钮当前是否应显示。
     *
     * @param action 动作类型
     * @return 若应显示则返回 true
     */
    public boolean isActionVisible(GameAction action) {
        if (isShowcaseModeEnabled()) {
            return false;
        }
        if (action == null || roundOver || matchFinished) {
            return false;
        }

        if (pendingActionState.isOpen()) {
            return action == GameAction.SKIP || pendingActionState.isActionAvailable(action);
        }

        return switch (action) {
            case RIICHI -> canArmLocalPseudoRiichi();
            case CANCEL_RIICHI -> canCancelLocalPseudoRiichi();
            case GANG -> canLocalGang();
            case TSUMO -> canLocalTsumo();
            case ABORTIVE_DRAW -> canLocalAbortiveDraw();
            default -> false;
        };
    }

    public List<List<Integer>> getPendingChiPatterns() {
        if (!pendingActionState.isOpen() || !pendingActionState.isActionAvailable(GameAction.CHI)) {
            return List.of();
        }
        return pendingActionState.getChiPatterns();
    }

    public boolean isLocalRiichiDiscardOption(int handIndex, boolean drawnTile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.isPendingDiscardAfterCall()) {
            if (drawnTile || handIndex < 0 || handIndex >= localSeat.getConcealedTiles().size()) {
                return false;
            }
            return !localSeat.isRestrictedDiscardTileAfterCall(localSeat.getConcealedTiles().get(handIndex));
        }
        if (!localSeat.isPseudoRiichiArmed()) {
            return true;
        }
        String option = drawnTile ? "d" : "h" + handIndex;
        return getLocalRiichiDiscardOptions().contains(option);
    }

    /**
     * 执行一个多人动作按钮。
     *
     * @param action 动作类型
     */
    public void performAction(GameAction action) {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (action == null || roundOver || matchFinished) {
            return;
        }

        if (pendingActionState.isOpen()) {
            switch (action) {
                case SKIP -> skipPendingAction();
                case RON -> performLocalRon();
                case CHI -> performLocalChi();
                case PON -> performLocalPon();
                case GANG -> performLocalOpenKan();
                default -> {
                }
            }
            return;
        }

        switch (action) {
            case GANG -> performLocalSelfKan();
            case RIICHI -> armLocalPseudoRiichi();
            case CANCEL_RIICHI -> cancelLocalPseudoRiichi();
            case TSUMO -> performLocalTsumo();
            case ABORTIVE_DRAW -> performLocalAbortiveDraw();
            default -> {
            }
        }
    }

    public void performPendingChi(List<Integer> normalizedSequence) {
        if (normalizedSequence == null || normalizedSequence.isEmpty()) {
            return;
        }
        performLocalChi(normalizedSequence);
    }

    /**
     * 判断本家当前是否可以按下伪立直按钮。
     *
     * @return 若可按则返回 true
     */
    public boolean canArmLocalPseudoRiichi() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && !localSeat.isRiichiDeclared()
                && !localSeat.isPseudoRiichiArmed()
                && !localSeat.hasOpenCalls()
                && localSeat.getScore() >= 1000
                && wall.getRemainingCount() > 4
                && !getLocalRiichiDiscardOptions().isEmpty();
    }

    public boolean canCancelLocalPseudoRiichi() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && localSeat.isPseudoRiichiArmed()
                && !localSeat.isRiichiDeclared();
    }

    public boolean canLocalAbortiveDraw() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return ruleSet.getVariant() == MahjongVariant.RIICHI
                && abortiveDrawKyuushuukyuuhaiEnabled
                && !pendingActionState.isOpen()
                && !roundOver
                && !matchFinished
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && !localSeat.isPendingDiscardAfterCall()
                && isAbortiveDrawWindowForSeat(localSeat)
                && countDistinctTerminalsAndHonors(localSeat.createVisibleTiles()) >= 9;
    }

    private void performLocalAbortiveDraw() {
        if (!canLocalAbortiveDraw()) {
            return;
        }
        finishAbortiveDraw("九种九牌", "九种九牌流局");
    }

    /**
     * 判断本家当前是否处于待立直状态。
     *
     * @return 若已按下伪立直按钮则返回 true
     */
    public boolean isLocalPseudoRiichiArmed() {
        return getSeat(localPlayerSide).isPseudoRiichiArmed();
    }

    public boolean isLocalPendingDiscardAfterCall() {
        return getSeat(localPlayerSide).isPendingDiscardAfterCall();
    }

    /**
     * 本家按下调试用伪立直按钮。
     */
    public void armLocalPseudoRiichi() {
        if (!canArmLocalPseudoRiichi()) {
            return;
        }
        getSeat(localPlayerSide).armPseudoRiichi();
        message = "已选择立直，请打出一张牌";
    }

    public void cancelLocalPseudoRiichi() {
        if (!canCancelLocalPseudoRiichi()) {
            return;
        }
        getSeat(localPlayerSide).cancelPseudoRiichi();
        message = "已取消立直";
    }

    /**
     * 判断指定方位当前是否有未打出的摸牌。
     *
     * @param side 方位
     * @return 若该方位当前持有摸牌则返回 true
     */
    public boolean seatHasDrawnTile(TableSide side) {
        if (side == null || roundOver) {
            return false;
        }
        MultiPlayerSeatModel seat = seats.get(side);
        return seat != null && seat.getDrawnTile() != null;
    }

    @Override
    public TableSide getActionPromptSide() {
        if (roundOver) {
            return null;
        }
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            if (seatHasDrawnTile(side)) {
                return side;
            }
        }
        if ((lastActionType == MultiPlayerActionType.DISCARD || lastActionType == MultiPlayerActionType.RIICHI)
                && lastActionSide != null) {
            return lastActionSide;
        }
        return null;
    }

    /**
     * 对四家分数应用一次结算变化。
     *
     * @param scoreDeltas 各家的点差
     */
    public void applyScoreDeltas(Map<TableSide, Integer> scoreDeltas) {
        if (scoreDeltas == null || scoreDeltas.isEmpty()) {
            return;
        }
        settlementScoreDeltas.clear();
        settlementScoreDeltas.putAll(scoreDeltas);
        for (Map.Entry<TableSide, Integer> entry : scoreDeltas.entrySet()) {
            getSeat(entry.getKey()).addScore(entry.getValue() == null ? 0 : entry.getValue());
        }
        if (shouldTriggerBustEnd()) {
            finishMatchByBust();
        }
    }

    public void finalizeSettlement() {
        if (!roundOver || settlementScoreDeltas.isEmpty()) {
            return;
        }
        Map<TableSide, Integer> deltas = new EnumMap<>(settlementScoreDeltas);
        applyScoreDeltas(deltas);
    }

    /**
     * 在结果提示关闭后推进到下一局。
     */
    public void advanceRoundFlow() {
        if (!roundOver) {
            return;
        }

        if ("荒牌流局".equals(resultLabel) && pendingNagashiManganWinnerSide != null) {
            TableSide winnerSide = pendingNagashiManganWinnerSide;
            pendingNagashiManganWinnerSide = null;
            finishNagashiMangan(winnerSide);
            return;
        }

        boolean exhaustiveDraw = "荒牌流局".equals(resultLabel);
        boolean abortiveDraw = isAbortiveDrawResult();
        boolean dealerWon = !exhaustiveDraw && settlementWinnerSide != null && settlementWinnerSide == dealerSide;
        boolean dealerTenpaiAtDraw = exhaustiveDraw && exhaustiveDrawTenpaiSides.contains(dealerSide);
        boolean dealerContinues = abortiveDraw || dealerWon || dealerTenpaiAtDraw;

        if (!exhaustiveDraw && !abortiveDraw) {
            kyotakuCount = 0;
        }
        if (exhaustiveDraw || abortiveDraw) {
            honbaCount++;
        }

        if (dealerContinues) {
            if (!exhaustiveDraw && !abortiveDraw) {
                honbaCount++;
            }
            startNewRound();
            return;
        }

        if (!exhaustiveDraw && !abortiveDraw) {
            honbaCount = 0;
        }

        if (shouldEndMatch()) {
            roundOver = true;
            matchFinished = true;
            resultLabel = "半庄结束";
            message = "半庄结束";
            clearLastAction();
            return;
        }

        moveDealerToNextSeat();
        startNewRound();
    }

    /**
     * 处理本家点击闭手牌。
     *
     * @param handIndex 牌下标
     */
    public void onLocalHandTileClicked(int handIndex) {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!isLocalTurn()) {
            return;
        }

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.isRiichiDeclared()) {
            message = "立直后只能模切";
            return;
        }
        if (handIndex < 0 || handIndex >= localSeat.getConcealedTiles().size()) {
            return;
        }
        if (localSeat.isPendingDiscardAfterCall()
                && localSeat.isRestrictedDiscardTileAfterCall(localSeat.getConcealedTiles().get(handIndex))) {
            message = "当前禁止食替";
            return;
        }
        if (localSeat.isPseudoRiichiArmed() && !isLocalRiichiDiscardOption(handIndex, false)) {
            message = "这张牌不能用于立直";
            return;
        }

        boolean skippingTsumo = canLocalTsumo();
        boolean declaringDoubleRiichi = localSeat.isPseudoRiichiArmed() && canDeclareDoubleRiichi(localSeat);
        int discarded = localSeat.getDrawnTile() != null
                ? localSeat.discardFromHand(handIndex, operator)
                : localSeat.discardAfterOpenCall(handIndex);
        if (skippingTsumo) {
            markSkippedLocalWinningChance();
        }
        if (localSeat.didJustDeclareRiichi()) {
            localSeat.setDoubleRiichiDeclared(declaringDoubleRiichi);
            localSeat.setIppatsuEligible(true);
            localSeat.addScore(-1000);
            kyotakuCount++;
            message = "你立直并打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.RIICHI;
        } else {
            message = "你打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.DISCARD;
        }
        lastDiscardTile = discarded;
        updateLastAction(localPlayerSide, lastActionType);
        if (shouldTriggerSuuchaRiichiAbortiveDraw()) {
            finishAbortiveDraw("四家立直", "四家立直");
            return;
        }
        pendingActionState.clear();
        advanceToNextTurn();
    }

    /**
     * 处理本家点击摸牌。
     */
    public void onLocalDrawnTileClicked() {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!isLocalTurn()) {
            return;
        }
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.isPseudoRiichiArmed() && !isLocalRiichiDiscardOption(-1, true)) {
            message = "当前不能模切立直";
            return;
        }
        boolean skippingTsumo = canLocalTsumo();
        boolean declaringDoubleRiichi = localSeat.isPseudoRiichiArmed() && canDeclareDoubleRiichi(localSeat);
        int discarded = localSeat.discardDrawnTile(operator);
        if (skippingTsumo) {
            markSkippedLocalWinningChance();
        }
        if (localSeat.didJustDeclareRiichi()) {
            localSeat.setDoubleRiichiDeclared(declaringDoubleRiichi);
            localSeat.setIppatsuEligible(true);
            localSeat.addScore(-1000);
            kyotakuCount++;
            message = "你立直并模切了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.RIICHI;
        } else {
            message = "你模切了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.DISCARD;
        }
        lastDiscardTile = discarded;
        updateLastAction(localPlayerSide, lastActionType);
        if (shouldTriggerSuuchaRiichiAbortiveDraw()) {
            finishAbortiveDraw("四家立直", "四家立直");
            return;
        }
        pendingActionState.clear();
        advanceToNextTurn();
    }

    /**
     * 判断当前是否有待执行的 AI 回合。
     *
     * @return 若当前轮到他家则返回 true
     */
    public boolean hasPendingAiTurn() {
        return !roundOver && !matchFinished && !pendingActionState.isOpen() && currentTurnSide != localPlayerSide;
    }

    /**
     * 判断当前待执行的 AI 是否已经完成摸牌。
     *
     * @return 若 AI 已摸牌待出牌则返回 true
     */
    public boolean isPendingAiReadyToDiscard() {
        return hasPendingAiTurn() && getSeat(currentTurnSide).getDrawnTile() != null;
    }

    /**
     * 判断某个他家当前是否等待手动点击出牌。
     *
     * @param side 方位
     * @return 若该家已摸牌待手动打出则返回 true
     */
    public boolean isManualOpponentDiscardAvailable(TableSide side) {
        return side != null
                && side != localPlayerSide
                && !roundOver
                && !matchFinished
                && currentTurnSide == side
                && getSeat(side).getDrawnTile() != null;
    }

    public int getLastDiscardHandIndex() {
        return lastDiscardHandIndex;
    }

    public boolean wasLastDiscardDrawnTile() {
        return lastDiscardWasDrawnTile;
    }

    @Override
    public Integer getLastDiscardTile() {
        return lastDiscardTile;
    }

    /**
     * 判断当前是否等待本家自动摸牌。
     *
     * @return 若轮到本家且尚未摸牌则返回 true
     */
    public boolean hasPendingLocalDraw() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !roundOver
                && !matchFinished
                && !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && !localSeat.isPendingDiscardAfterCall()
                && localSeat.getDrawnTile() == null;
    }

    /**
     * 执行当前 AI 的摸牌阶段。
     */
    public void performPendingAiDraw() {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!hasPendingAiTurn() || isPendingAiReadyToDiscard()) {
            return;
        }
        drawForCurrentTurn();
    }

    /**
     * 执行当前 AI 的出牌阶段。
     */
    public void performPendingAiDiscard() {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!isPendingAiReadyToDiscard()) {
            return;
        }

        MultiPlayerSeatModel seat = getSeat(currentTurnSide);
        int discarded;
        if (seat.isPendingDiscardAfterCall()) {
            int handIndex = ThreadLocalRandom.current().nextInt(Math.max(1, seat.getConcealedTiles().size()));
            lastDiscardHandIndex = handIndex;
            lastDiscardWasDrawnTile = false;
            discarded = seat.discardAfterOpenCall(handIndex);
        } else {
            int choiceBound = seat.getConcealedTiles().size() + 1;
            int choice = ThreadLocalRandom.current().nextInt(choiceBound);
            if (choice >= seat.getConcealedTiles().size()) {
                lastDiscardHandIndex = -1;
                lastDiscardWasDrawnTile = true;
                discarded = seat.discardDrawnTile(operator);
            } else {
                lastDiscardHandIndex = choice;
                lastDiscardWasDrawnTile = false;
                discarded = seat.discardFromHand(choice, operator);
            }
        }
        if (seat.didJustDeclareRiichi()) {
            seat.setIppatsuEligible(true);
            seat.addScore(-1000);
            kyotakuCount++;
            message = seat.getName() + " 立直并打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.RIICHI;
        } else {
            message = seat.getName() + " 打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.DISCARD;
        }
        lastDiscardTile = discarded;
        updateLastAction(currentTurnSide, lastActionType);
        if (shouldTriggerSuuchaRiichiAbortiveDraw()) {
            finishAbortiveDraw("四家立直", "四家立直");
            return;
        }
        if (!openPendingActionWindowIfNeeded(currentTurnSide, discarded)) {
            advanceToNextTurn();
        }
    }

    /**
     * 处理用户手动点击他家手牌后的打牌。
     *
     * @param side 被点击的方位
     */
    public void onOpponentHandClicked(TableSide side) {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!isManualOpponentDiscardAvailable(side)) {
            return;
        }
        performPendingAiDiscard();
    }

    /**
     * 处理用户手动点击他家某张手牌后的出牌。
     *
     * @param side 方位
     * @param handIndex 闭手下标；若为 -1 表示摸牌
     * @param drawnTile 是否点击的是摸牌
     */
    public void onOpponentHandTileClicked(TableSide side, int handIndex, boolean drawnTile) {
        if (isShowcaseModeEnabled()) {
            return;
        }
        if (!isManualOpponentDiscardAvailable(side)) {
            return;
        }

        MultiPlayerSeatModel seat = getSeat(side);
        int discarded;
        if (drawnTile || handIndex < 0) {
            lastDiscardHandIndex = -1;
            lastDiscardWasDrawnTile = true;
            discarded = seat.discardDrawnTile(operator);
        } else {
            if (handIndex >= seat.getConcealedTiles().size()) {
                return;
            }
            lastDiscardHandIndex = handIndex;
            lastDiscardWasDrawnTile = false;
            discarded = seat.discardFromHand(handIndex, operator);
        }

        if (seat.didJustDeclareRiichi()) {
            seat.setIppatsuEligible(true);
            seat.addScore(-1000);
            kyotakuCount++;
            message = seat.getName() + " 立直并打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.RIICHI;
        } else {
            message = seat.getName() + " 打出了 " + TilePrinter.toString(discarded);
            lastActionType = MultiPlayerActionType.DISCARD;
        }
        lastDiscardTile = discarded;
        updateLastAction(currentTurnSide, lastActionType);
        if (shouldTriggerSuuchaRiichiAbortiveDraw()) {
            finishAbortiveDraw("四家立直", "四家立直");
            return;
        }
        if (!openPendingActionWindowIfNeeded(currentTurnSide, discarded)) {
            advanceToNextTurn();
        }
    }

    /**
     * 调试：模拟指定他家立直。
     *
     * @param side 方位
     */
    public void debugSimulateOpponentRiichi(TableSide side) {
        if (side == null || side == localPlayerSide || roundOver || matchFinished) {
            return;
        }
        MultiPlayerSeatModel seat = getSeat(side);
        if (seat.isRiichiDeclared()) {
            return;
        }
        seat.debugDeclareRiichi(31 + side.ordinal());
        seat.addScore(-1000);
        kyotakuCount++;
        updateLastAction(side, MultiPlayerActionType.RIICHI);
        message = seat.getName() + " 调试立直";
    }

    /**
     * 调试：模拟指定他家鸣牌。
     *
     * @param side 方位
     */
    public void debugSimulateOpponentMeld(TableSide side) {
        if (side == null || side == localPlayerSide || roundOver || matchFinished) {
            return;
        }
        MultiPlayerSeatModel seat = getSeat(side);
        TableSide sourceSide = localPlayerSide;
        List<Integer> meldTiles = switch (side) {
            case TOP -> List.of(1, 2, 3);
            case RIGHT -> List.of(11, 11, 11);
            case LEFT -> List.of(21, 21, 21);
            case BOTTOM -> List.of(31, 31, 31);
        };
        String suffix = side == TableSide.TOP ? "吃@" : "碰@";
        if (!seat.canDebugAddOpenMeld(meldTiles.size())) {
            message = seat.getName() + " 不能继续调试鸣牌";
            return;
        }
        seat.debugAddOpenMeld(new OpenMeld(meldTiles, suffix + sourceSide.name()));
        updateLastAction(side, side == TableSide.TOP ? MultiPlayerActionType.CHI : MultiPlayerActionType.PON);
        message = seat.getName() + " 调试鸣牌";
    }

    private void startShowcaseRound() {
        wall.shuffle();
        debugRoundLoaded = false;
        roundOver = false;
        matchFinished = false;
        resultLabel = "";
        settlementWinningTile = null;
        settlementResult = new RiichiSettlementResult();
        settlementScoreDeltas.clear();
        pendingActionState.clear();
        localSameTurnFuriten = false;
        localRiichiFuriten = false;
        clearLastAction();
        updateRoundLabel();
        applySeatWindsForDealer();

        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.resetForRound();
            seat.dealInitialHand(operator, wall);
        }

        buildShowcaseOpenMelds(TableSide.BOTTOM);
        buildShowcaseOpenMelds(TableSide.RIGHT);
        buildShowcaseOpenMelds(TableSide.TOP);
        buildShowcaseOpenMelds(TableSide.LEFT);

        currentTurnSide = localPlayerSide;
        message = "四副露展示";
    }

    private void buildShowcaseOpenMelds(TableSide side) {
        MultiPlayerSeatModel seat = getSeat(side);
        if (seat == null) {
            return;
        }
        TableSide sourceSide = localPlayerSide;
        List<OpenMeld> showcaseMelds = switch (side) {
            case BOTTOM -> List.of(
                    new OpenMeld(List.of(1, 2, 3), "吃@" + sourceSide.name()),
                    new OpenMeld(List.of(11, 11, 11), "碰@" + sourceSide.name()),
                    new OpenMeld(List.of(21, 21, 21, 21), "明杠@" + sourceSide.name()),
                    new OpenMeld(List.of(31, 31, 31, 31), "暗杠")
            );
            case RIGHT -> List.of(
                    new OpenMeld(List.of(2, 3, 4), "吃@" + sourceSide.name()),
                    new OpenMeld(List.of(12, 12, 12), "碰@" + sourceSide.name()),
                    new OpenMeld(List.of(22, 22, 22, 22), "明杠@" + sourceSide.name()),
                    new OpenMeld(List.of(32, 32, 32, 32), "暗杠")
            );
            case TOP -> List.of(
                    new OpenMeld(List.of(3, 4, 5), "吃@" + sourceSide.name()),
                    new OpenMeld(List.of(13, 13, 13), "碰@" + sourceSide.name()),
                    new OpenMeld(List.of(23, 23, 23, 23), "明杠@" + sourceSide.name()),
                    new OpenMeld(List.of(33, 33, 33, 33), "暗杠")
            );
            case LEFT -> List.of(
                    new OpenMeld(List.of(4, 5, 6), "吃@" + sourceSide.name()),
                    new OpenMeld(List.of(14, 14, 14), "碰@" + sourceSide.name()),
                    new OpenMeld(List.of(24, 24, 24, 24), "明杠@" + sourceSide.name()),
                    new OpenMeld(List.of(34, 34, 34, 34), "暗杠")
            );
        };
        for (OpenMeld meld : showcaseMelds) {
            seat.debugAddOpenMeld(meld);
        }
    }

    /**
     * 载入多人调试牌局。
     *
     * @param debugHands 四家手牌
     * @param liveWallPrefix 牌山前缀
     * @param deadWallConfig 王牌山配置
     */
    public void startDebugGame(Map<TableSide, List<Integer>> debugHands, List<Integer> liveWallPrefix, List<Integer> deadWallConfig) {
        showcaseModeEnabled = false;
        if (debugHands == null
                || !debugHands.containsKey(TableSide.BOTTOM)
                || !debugHands.containsKey(TableSide.RIGHT)
                || !debugHands.containsKey(TableSide.TOP)
                || !debugHands.containsKey(TableSide.LEFT)) {
            throw new IllegalArgumentException("多人调试必须同时提供四家手牌");
        }

        debugRoundLoaded = true;
        roundOver = false;
        matchFinished = false;
        resultLabel = "";
        settlementWinningTile = null;
        settlementResult = new RiichiSettlementResult();
        settlementScoreDeltas.clear();
        message = "已载入多人调试牌局";
        pendingActionState.clear();
        localSameTurnFuriten = false;
        localRiichiFuriten = false;
        wallDebugInitialDrawCount = 0;
        clearLastAction();
        updateRoundLabel();
        applySeatWindsForDealer();

        Map<TableSide, List<Integer>> resolvedHands = new EnumMap<>(TableSide.class);
        List<Integer> reservedTiles = new ArrayList<>();
        TableSide drawnSeat = null;
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            List<Integer> tiles = debugHands.getOrDefault(side, List.of());
            if (tiles.isEmpty()) {
                resolvedHands.put(side, List.of());
                continue;
            }
            if (tiles.size() != 13 && tiles.size() != 14) {
                throw new IllegalArgumentException(side + " 的手牌必须为 13 张或 14 张");
            }
            if (tiles.size() == 14) {
                if (drawnSeat != null) {
                    throw new IllegalArgumentException("四家手牌中最多只能有一位玩家带 14 张牌");
                }
                drawnSeat = side;
            }
            reservedTiles.addAll(tiles);
            resolvedHands.put(side, new ArrayList<>(tiles));
        }

        List<Integer> randomHandPool = TileCatalog.createWallTiles(ruleSet.createRuleConfig());
        removeTilesFromPool(randomHandPool, reservedTiles);
        removeTilesFromPool(randomHandPool, liveWallPrefix == null ? List.of() : liveWallPrefix);
        removeTilesFromPool(randomHandPool, deadWallConfig == null ? List.of() : deadWallConfig);
        Collections.shuffle(randomHandPool);

        int emptySeatCount = 0;
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            if (resolvedHands.getOrDefault(side, List.of()).isEmpty()) {
                emptySeatCount++;
            }
        }
        int requiredRandomTiles = emptySeatCount * 13;
        if (randomHandPool.size() < requiredRandomTiles) {
            throw new IllegalArgumentException("剩余牌不足，无法为未输入的玩家随机补齐手牌");
        }

        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            if (!resolvedHands.getOrDefault(side, List.of()).isEmpty()) {
                continue;
            }
            List<Integer> randomHand = new ArrayList<>(randomHandPool.subList(0, 13));
            randomHandPool.subList(0, 13).clear();
            resolvedHands.put(side, randomHand);
            reservedTiles.addAll(randomHand);
        }

        wall.setupDebugWall(
                reservedTiles,
                liveWallPrefix == null ? List.of() : liveWallPrefix,
                deadWallConfig == null ? List.of() : deadWallConfig
        );

        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.resetForRound();
            seat.loadDebugHand(resolvedHands.getOrDefault(seat.getSide(), List.of()));
        }

        if (drawnSeat != null) {
            currentTurnSide = drawnSeat;
            wallDebugInitialDrawCount = 1;
            return;
        }

        currentTurnSide = dealerSide;
        drawForCurrentTurn();
    }

    private void removeTilesFromPool(List<Integer> pool, List<Integer> tilesToRemove) {
        if (tilesToRemove == null) {
            return;
        }
        for (int tile : tilesToRemove) {
            if (!pool.remove(Integer.valueOf(tile))) {
                throw new IllegalArgumentException("调试牌设置中存在超出牌池数量的牌: " + TilePrinter.toString(tile));
            }
        }
    }

    /**
     * 执行本家的自动摸牌阶段，用于在他家切牌后补一段自摸动画。
     */
    public void performPendingLocalDraw() {
        if (!hasPendingLocalDraw()) {
            return;
        }
        drawForCurrentTurn();
    }

    public boolean shouldAutoLocalRiichiTsumogiri() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !roundOver
                && !matchFinished
                && !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.isRiichiDeclared()
                && localSeat.getDrawnTile() != null
                && !localSeat.isPendingDiscardAfterCall()
                && !canLocalTsumo()
                && !canLocalGang();
    }

    public void performAutoLocalRiichiTsumogiri() {
        if (!shouldAutoLocalRiichiTsumogiri()) {
            return;
        }
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        localSeat.setIppatsuEligible(false);
        int discarded = localSeat.discardDrawnTile(operator);
        message = "立直后模切了 " + TilePrinter.toString(discarded);
        updateLastAction(localPlayerSide, MultiPlayerActionType.DISCARD);
        pendingActionState.clear();
        advanceToNextTurn();
    }

    /**
     * 判断本家当前是否可自摸。
     *
     * @return 若可自摸则返回 true
     */
    public boolean canLocalTsumo() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && !localSeat.isPendingDiscardAfterCall()
                && canSeatWinWithYaku(localSeat, localSeat.getDrawnTile(), true, false);
    }

    /**
     * 获取当前本家“保持现状”下的听牌列表。
     * 与单人模式保持一致：仅以闭手区为基础，不把当前摸牌并入。
     *
     * @return 当前听牌列表
     */
    public List<Integer> getLocalCurrentTingTiles() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.isPendingDiscardAfterCall()) {
            return List.of();
        }
        return resolveTingTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
    }

    /**
     * 获取当前本家真正“可和”的听牌列表。
     * 若无役，则该牌不会出现在结果中。
     *
     * @return 可和听牌列表
     */
    public List<Integer> getLocalCurrentWinningTiles() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> tingTiles = getLocalCurrentTingTiles();
        if (tingTiles.isEmpty()) {
            return List.of();
        }

        List<Integer> winningTiles = new ArrayList<>();
        for (int tile : tingTiles) {
            if (canSeatWinWithYaku(localSeat, tile, false, false)
                    || canSeatWinWithYaku(localSeat, tile, true, false)) {
                winningTiles.add(tile);
            }
        }
        return winningTiles;
    }

    public boolean doesLocalCurrentTingTileHaveYaku(int tile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return canClosedHandWinWithPreviewYaku(localSeat.getConcealedTiles(), localSeat, tile);
    }

    public boolean isLocalCurrentTingTileFuriten(int tile) {
        return getLocalCurrentTingTiles().contains(tile) && isLocalCurrentTingFuriten();
    }

    /**
     * 判断当前本家是否处于“有听牌形但无役”的状态。
     *
     * @return 若当前听牌但无役则返回 true
     */
    public boolean isLocalCurrentTingNoYaku() {
        return !getLocalCurrentTingTiles().isEmpty() && getLocalCurrentWinningTiles().isEmpty();
    }

    /**
     * 判断当前本家的听牌是否为振听。
     *
     * @return 若当前为振听则返回 true
     */
    public boolean isLocalCurrentTingFuriten() {
        List<Integer> tingTiles = getLocalCurrentTingTiles();
        return !tingTiles.isEmpty() && isLocalFuritenForTiles(tingTiles);
    }

    public List<Integer> getLocalWinningTilesAfterDiscardFromHand(int handIndex) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> concealed = localSeat.getConcealedTiles();
        if (handIndex < 0 || handIndex >= concealed.size()) {
            return List.of();
        }

        List<Integer> simulatedClosed = new ArrayList<>(concealed);
        simulatedClosed.remove(handIndex);
        if (localSeat.getDrawnTile() != null && !localSeat.isPendingDiscardAfterCall()) {
            simulatedClosed.add(localSeat.getDrawnTile());
        } else if (!localSeat.isPendingDiscardAfterCall()) {
            return List.of();
        }
        return resolveWinningTilesForClosedHand(simulatedClosed, localSeat);
    }

    public List<Integer> getLocalTingTilesAfterDiscardFromHand(int handIndex) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> concealed = localSeat.getConcealedTiles();
        if (handIndex < 0 || handIndex >= concealed.size()) {
            return List.of();
        }

        List<Integer> simulatedClosed = new ArrayList<>(concealed);
        simulatedClosed.remove(handIndex);
        if (localSeat.getDrawnTile() != null && !localSeat.isPendingDiscardAfterCall()) {
            simulatedClosed.add(localSeat.getDrawnTile());
        } else if (!localSeat.isPendingDiscardAfterCall()) {
            return List.of();
        }
        return resolveTingTilesForClosedHand(simulatedClosed, localSeat);
    }

    public List<Integer> getLocalWinningTilesAfterDiscardDrawnTile() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null || localSeat.isPendingDiscardAfterCall()) {
            return List.of();
        }
        return resolveWinningTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
    }

    public List<Integer> getLocalTingTilesAfterDiscardDrawnTile() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null || localSeat.isPendingDiscardAfterCall()) {
            return List.of();
        }
        return resolveTingTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
    }

    public boolean isPreviewNoYakuAfterDiscardFromHand(int handIndex) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> concealed = localSeat.getConcealedTiles();
        if (handIndex < 0 || handIndex >= concealed.size()) {
            return false;
        }

        List<Integer> simulatedClosed = new ArrayList<>(concealed);
        simulatedClosed.remove(handIndex);
        if (localSeat.getDrawnTile() != null && !localSeat.isPendingDiscardAfterCall()) {
            simulatedClosed.add(localSeat.getDrawnTile());
        } else if (!localSeat.isPendingDiscardAfterCall()) {
            return false;
        }
        return !checker.getTingTiles(operator.toArrayForCheck(simulatedClosed, null), localSeat.getFixedMeldCount()).isEmpty()
                && resolveWinningTilesForClosedHand(simulatedClosed, localSeat).isEmpty();
    }

    public boolean isPreviewNoYakuAfterDiscardDrawnTile() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null || localSeat.isPendingDiscardAfterCall()) {
            return false;
        }
        List<Integer> simulatedClosed = localSeat.getConcealedTiles();
        return !checker.getTingTiles(operator.toArrayForCheck(simulatedClosed, null), localSeat.getFixedMeldCount()).isEmpty()
                && resolveWinningTilesForClosedHand(simulatedClosed, localSeat).isEmpty();
    }

    public boolean isPreviewFuritenAfterDiscardFromHand(int handIndex) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> concealed = localSeat.getConcealedTiles();
        if (handIndex < 0 || handIndex >= concealed.size()) {
            return false;
        }
        List<Integer> tingTiles = getLocalTingTilesAfterDiscardFromHand(handIndex);
        return !tingTiles.isEmpty()
                && (wouldDiscardSkipLocalTsumo()
                || isLocalFuritenForTilesAfterAddingDiscard(tingTiles, concealed.get(handIndex)));
    }

    public boolean isPreviewFuritenAfterDiscardDrawnTile() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null) {
            return false;
        }
        List<Integer> tingTiles = getLocalTingTilesAfterDiscardDrawnTile();
        return !tingTiles.isEmpty()
                && (wouldDiscardSkipLocalTsumo()
                || isLocalFuritenForTilesAfterAddingDiscard(tingTiles, localSeat.getDrawnTile()));
    }

    public boolean doesPreviewTingTileHaveYakuAfterDiscardFromHand(int handIndex, int tile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> concealed = localSeat.getConcealedTiles();
        if (handIndex < 0 || handIndex >= concealed.size()) {
            return false;
        }
        List<Integer> simulatedClosed = new ArrayList<>(concealed);
        simulatedClosed.remove(handIndex);
        if (localSeat.getDrawnTile() != null && !localSeat.isPendingDiscardAfterCall()) {
            simulatedClosed.add(localSeat.getDrawnTile());
        } else if (!localSeat.isPendingDiscardAfterCall()) {
            return false;
        }
        return canClosedHandWinWithPreviewYaku(simulatedClosed, localSeat, tile);
    }

    public boolean doesPreviewTingTileHaveYakuAfterDiscardDrawnTile(int tile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null || localSeat.isPendingDiscardAfterCall()) {
            return false;
        }
        return canClosedHandWinWithPreviewYaku(localSeat.getConcealedTiles(), localSeat, tile);
    }

    public boolean isPreviewTingTileFuritenAfterDiscardFromHand(int handIndex, int tile) {
        return getLocalTingTilesAfterDiscardFromHand(handIndex).contains(tile)
                && isPreviewFuritenAfterDiscardFromHand(handIndex);
    }

    public boolean isPreviewTingTileFuritenAfterDiscardDrawnTile(int tile) {
        return getLocalTingTilesAfterDiscardDrawnTile().contains(tile)
                && isPreviewFuritenAfterDiscardDrawnTile();
    }

    /**
     * 获取某张牌在当前可见信息中的余张数。
     *
     * @param tile 牌值
     * @return 余张数
     */
    public int getLocalVisibleRemainingCount(int tile) {
        int normalizedTarget = TileCatalog.normalizeForRiichi(tile);
        int visibleCount = 0;

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        visibleCount += countNormalizedTile(localSeat.getConcealedTiles(), normalizedTarget);
        if (localSeat.getDrawnTile() != null && TileCatalog.normalizeForRiichi(localSeat.getDrawnTile()) == normalizedTarget) {
            visibleCount++;
        }

        for (MultiPlayerSeatModel seat : seats.values()) {
            visibleCount += countNormalizedTile(seat.getRiverTiles(), normalizedTarget);
            for (OpenMeld meld : seat.getOpenMelds()) {
                visibleCount += countNormalizedTile(meld.getTiles(), normalizedTarget);
            }
        }

        visibleCount += countNormalizedTile(wall.getVisibleDoraIndicators(), normalizedTarget);
        return Math.max(0, 4 - visibleCount);
    }

    private List<Integer> resolveWinningTilesForClosedHand(List<Integer> closedTiles, MultiPlayerSeatModel seat) {
        if (seat == null || closedTiles == null) {
            return List.of();
        }
        List<Integer> tingTiles = resolveTingTilesForClosedHand(closedTiles, seat);
        if (tingTiles.isEmpty()) {
            return List.of();
        }

        List<Integer> winningTiles = new ArrayList<>();
        for (int tile : tingTiles) {
            if (canClosedHandWinWithYaku(closedTiles, seat, tile)) {
                winningTiles.add(tile);
            }
        }
        return winningTiles;
    }

    private List<Integer> resolveTingTilesForClosedHand(List<Integer> closedTiles, MultiPlayerSeatModel seat) {
        if (seat == null || closedTiles == null) {
            return List.of();
        }
        return checker.getTingTiles(
                operator.toArrayForCheck(closedTiles, null),
                seat.getFixedMeldCount()
        );
    }

    private boolean canClosedHandWinWithYaku(List<Integer> closedTiles, MultiPlayerSeatModel seat, int winningTile) {
        if (closedTiles == null || seat == null) {
            return false;
        }
        int fixedMeldCount = seat.getFixedMeldCount();
        int expectedClosedCount = 14 - fixedMeldCount * 3;
        int currentClosedCount = closedTiles.size() + 1;
        if (currentClosedCount != expectedClosedCount) {
            return false;
        }
        if (!checker.checkHu(operator.toArrayForCheck(closedTiles, winningTile), fixedMeldCount).isCanHu()) {
            return false;
        }
        return hasRealYaku(evaluateClosedHandWin(closedTiles, seat, winningTile));
    }

    private boolean canClosedHandWinWithPreviewYaku(List<Integer> closedTiles, MultiPlayerSeatModel seat, int winningTile) {
        if (canClosedHandWinWithYaku(closedTiles, seat, winningTile)) {
            return true;
        }
        if (seat == null || !seat.isPseudoRiichiArmed()) {
            return false;
        }
        int fixedMeldCount = seat.getFixedMeldCount();
        int expectedClosedCount = 14 - fixedMeldCount * 3;
        if (closedTiles == null || closedTiles.size() + 1 != expectedClosedCount) {
            return false;
        }
        return checker.checkHu(operator.toArrayForCheck(closedTiles, winningTile), fixedMeldCount).isCanHu();
    }

    private boolean hasRealYaku(RiichiSettlementResult result) {
        if (result == null) {
            return false;
        }
        for (ScoringItem item : result.getScoringItems()) {
            String displayName = item.getDisplayName();
            if (!"宝牌".equals(displayName)
                    && !"赤宝牌".equals(displayName)
                    && !"里宝牌".equals(displayName)) {
                return true;
            }
        }
        return false;
    }

    private RiichiSettlementResult evaluateClosedHandWin(List<Integer> closedTiles, MultiPlayerSeatModel seat, int winningTile) {
        boolean riichiDeclared = seat.isRiichiDeclared();
        boolean doubleRiichiDeclared = seat.isDoubleRiichiDeclared();
        boolean ippatsuEligible = seat.isIppatsuEligible();
        boolean dealer = seat.getSeatWind() == Wind.EAST;
        return yakuEvaluator.evaluate(
                closedTiles,
                winningTile,
                seat.getOpenMelds(),
                wall,
                riichiDeclared,
                doubleRiichiDeclared,
                ippatsuEligible,
                false,
                riichiDeclared,
                false,
                false,
                dealer,
                false,
                seat.getSeatWind(),
                prevailingWind
        );
    }

    /**
     * 判断本家当前是否可暗杠或加杠。
     *
     * @return 若当前可杠则返回 true
     */
    public boolean canLocalGang() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && !localSeat.isPendingDiscardAfterCall()
                && wall.getRemainingCount() > 0
                && (!getLocalAddedKanCandidates().isEmpty()
                || !getLocalConcealedKanCandidates().isEmpty());
    }

    /**
     * 打开一次待鸣牌/和牌动作窗口。
     *
     * @param discardedSide 出牌方位
     * @param discardedTile 打出的牌
     * @return 若本家存在可动作项则返回 true
     */
    private boolean openPendingActionWindowIfNeeded(TableSide discardedSide, int discardedTile) {
        if (discardedSide == null || discardedSide == localPlayerSide) {
            pendingActionState.clear();
            return false;
        }

        if (shouldTriggerSuufonRenda(discardedTile)) {
            finishAbortiveDraw("四风连打", "四风连打");
            return true;
        }

        Map<GameAction, Boolean> availability = new EnumMap<>(GameAction.class);
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        boolean canRon = canLocalRon(discardedTile);
        boolean ronBlockedByFuriten = canLocalRonIgnoringFuriten(discardedTile) && !canRon;
        boolean canCall = wall.getRemainingCount() > 0;
        boolean canPon = canCall && !localSeat.isRiichiDeclared() && canLocalPon(discardedTile);
        List<List<Integer>> chiPatterns = canCall && !localSeat.isRiichiDeclared()
                ? resolveChiPatternsForSide(discardedSide, discardedTile)
                : List.of();
        boolean canChi = !chiPatterns.isEmpty();
        boolean canKan = canCall && !localSeat.isRiichiDeclared() && canLocalOpenKan(discardedTile);
        availability.put(GameAction.RON, canRon);
        availability.put(GameAction.PON, canPon);
        availability.put(GameAction.CHI, canChi);
        availability.put(GameAction.GANG, canKan);
        availability.put(GameAction.SKIP, canRon || canPon || canChi || canKan);

        if (!(canRon || canPon || canChi || canKan)) {
            pendingActionState.clear();
            if (ronBlockedByFuriten) {
                message = "振听，自动跳过荣和";
            }
            return false;
        }

        pendingActionState.open(discardedSide, discardedTile, availability, chiPatterns);
        message = "可对 " + TilePrinter.toString(discardedTile) + " 进行操作";
        return true;
    }

    /**
     * 跳过当前待动作窗口。
     */
    private void skipPendingAction() {
        if (!pendingActionState.isOpen()) {
            return;
        }
        if (pendingActionState.isActionAvailable(GameAction.RON)) {
            markSkippedLocalWinningChance();
        }
        message = "跳过";
        pendingActionState.clear();
        clearLastAction();
        advanceToNextTurn();
    }

    /**
     * 执行本家荣和。
     */
    private void performLocalRon() {
        Integer discardedTile = pendingActionState.getDiscardedTile();
        if (discardedTile == null || !canLocalRon(discardedTile)) {
            return;
        }
        TableSide discardedSide = pendingActionState.getDiscardedSide();
        roundOver = true;
        matchFinished = false;
        resultLabel = "荣和";
        settlementWinningTile = discardedTile;
        settlementWinnerSide = localPlayerSide;
        settlementResult = evaluateLocalWin(discardedTile, false, false);
        ScoringItem liabilityItem = resolveLiabilityScoringItem(getSeat(localPlayerSide), settlementResult);
        TableSide liableSide = resolveLiabilitySide(getSeat(localPlayerSide), settlementResult);
        settlementScoreDeltas.clear();
        settlementScoreDeltas.putAll(buildRonScoreDeltas(settlementResult, localPlayerSide, discardedSide, liableSide, liabilityItem));
        message = "你荣和了 " + TilePrinter.toString(discardedTile);
        pendingActionState.clear();
        updateLastAction(localPlayerSide, MultiPlayerActionType.RON);
    }

    /**
     * 执行本家自摸。
     */
    private void performLocalTsumo() {
        if (!canLocalTsumo()) {
            return;
        }
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        roundOver = true;
        matchFinished = false;
        resultLabel = "自摸";
        settlementWinningTile = localSeat.getDrawnTile();
        settlementWinnerSide = localPlayerSide;
        settlementResult = evaluateLocalWin(localSeat.getDrawnTile(), true, false);
        ScoringItem liabilityItem = resolveLiabilityScoringItem(localSeat, settlementResult);
        TableSide liableSide = resolveLiabilitySide(localSeat, settlementResult);
        settlementScoreDeltas.clear();
        settlementScoreDeltas.putAll(buildTsumoScoreDeltas(settlementResult, localPlayerSide, liableSide, liabilityItem));
        message = "你自摸了";
        pendingActionState.clear();
        updateLastAction(localPlayerSide, MultiPlayerActionType.TSUMO);
    }

    /**
     * 执行本家的自加杠/暗杠。
     */
    private void performLocalSelfKan() {
        if (!canLocalGang()) {
            return;
        }

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        Integer selectedKanTile = null;
        boolean performed = false;

        List<Integer> addedKanCandidates = getLocalAddedKanCandidates();
        if (!addedKanCandidates.isEmpty()) {
            selectedKanTile = addedKanCandidates.get(0);
            performed = localSeat.performAddedKan(selectedKanTile);
        }

        if (!performed) {
            List<Integer> concealedKanCandidates = getLocalConcealedKanCandidates();
            if (concealedKanCandidates.isEmpty()) {
                return;
            }
            selectedKanTile = concealedKanCandidates.get(0);
            performed = localSeat.performConcealedKan(selectedKanTile, operator);
        }

        if (!performed) {
            return;
        }

        currentTurnSide = localPlayerSide;
        pendingActionState.clear();
        clearAllIppatsuEligibility();
        updateLastAction(localPlayerSide, MultiPlayerActionType.GANG);
        queueVoiceAction("kang");
        message = "你杠了 " + TilePrinter.toString(selectedKanTile);
        if (shouldTriggerSuukaikanAbortiveDraw()) {
            finishAbortiveDraw("四杠散了", "四杠散了");
            return;
        }
        drawRinshanForCurrentTurn();
    }

    /**
     * 执行本家吃牌。
     */
    private void performLocalChi() {
        List<List<Integer>> chiPatterns = pendingActionState.getChiPatterns();
        if (chiPatterns.isEmpty()) {
            return;
        }
        performLocalChi(chiPatterns.get(0));
    }

    private void performLocalChi(List<Integer> normalizedSequence) {
        Integer discardedTile = pendingActionState.getDiscardedTile();
        TableSide discardedSide = pendingActionState.getDiscardedSide();
        if (discardedTile == null || discardedSide == null || normalizedSequence == null || normalizedSequence.size() != 2) {
            return;
        }
        List<List<Integer>> availablePatterns = resolveChiPatternsForSide(discardedSide, discardedTile);
        if (!containsChiPattern(availablePatterns, normalizedSequence)) {
            return;
        }

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> removedTiles = localSeat.extractMatchingTiles(normalizedSequence);
        if (removedTiles.isEmpty()) {
            return;
        }
        if (pendingActionState.isActionAvailable(GameAction.RON)) {
            markSkippedLocalWinningChance();
        }
        getSeat(discardedSide).claimLatestRiverTile();

        List<Integer> meldTiles = new ArrayList<>();
        meldTiles.add(discardedTile);
        meldTiles.addAll(removedTiles);
        localSeat.addOpenMeld(new OpenMeld(meldTiles, "吃@" + discardedSide.name(), discardedTile));
        localSeat.setRestrictedDiscardTilesAfterCall(buildChiRestrictedDiscards(discardedTile, removedTiles));
        localSeat.beginDiscardAfterCall();
        currentTurnSide = localPlayerSide;
        pendingActionState.clear();
        clearAllIppatsuEligibility();
        message = "你吃了 " + TilePrinter.toString(discardedTile) + "，请选择打牌";
        updateLastAction(localPlayerSide, MultiPlayerActionType.CHI);
    }

    /**
     * 执行本家碰牌。
     */
    private void performLocalPon() {
        Integer discardedTile = pendingActionState.getDiscardedTile();
        TableSide discardedSide = pendingActionState.getDiscardedSide();
        if (discardedTile == null || discardedSide == null || !canLocalPon(discardedTile)) {
            return;
        }

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> removedTiles = localSeat.extractMatchingTiles(List.of(
                TileCatalog.normalizeForRiichi(discardedTile),
                TileCatalog.normalizeForRiichi(discardedTile)
        ));
        if (removedTiles.isEmpty()) {
            return;
        }
        if (pendingActionState.isActionAvailable(GameAction.RON)) {
            markSkippedLocalWinningChance();
        }
        getSeat(discardedSide).claimLatestRiverTile();

        List<Integer> meldTiles = new ArrayList<>(removedTiles);
        meldTiles.add(discardedTile);
        meldTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        localSeat.addOpenMeld(new OpenMeld(meldTiles, "碰@" + discardedSide.name()));
        updateLiabilityAfterPon(localSeat, discardedSide, discardedTile);
        localSeat.setRestrictedDiscardTilesAfterCall(List.of(TileCatalog.normalizeForRiichi(discardedTile)));
        localSeat.beginDiscardAfterCall();
        currentTurnSide = localPlayerSide;
        pendingActionState.clear();
        clearAllIppatsuEligibility();
        message = "你碰了 " + TilePrinter.toString(discardedTile) + "，请选择打牌";
        updateLastAction(localPlayerSide, MultiPlayerActionType.PON);
    }

    /**
     * 执行本家明杠。
     */
    private void performLocalOpenKan() {
        Integer discardedTile = pendingActionState.getDiscardedTile();
        TableSide discardedSide = pendingActionState.getDiscardedSide();
        if (discardedTile == null || discardedSide == null || !canLocalOpenKan(discardedTile)) {
            return;
        }

        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        int normalizedTile = TileCatalog.normalizeForRiichi(discardedTile);
        List<Integer> removedTiles = localSeat.extractMatchingTiles(List.of(normalizedTile, normalizedTile, normalizedTile));
        if (removedTiles.isEmpty()) {
            return;
        }
        if (pendingActionState.isActionAvailable(GameAction.RON)) {
            markSkippedLocalWinningChance();
        }
        getSeat(discardedSide).claimLatestRiverTile();

        List<Integer> meldTiles = new ArrayList<>(removedTiles);
        meldTiles.add(discardedTile);
        meldTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        localSeat.addOpenMeld(new OpenMeld(meldTiles, "明杠@" + discardedSide.name()));
        updateLiabilityAfterOpenKan(localSeat, discardedSide, discardedTile);
        currentTurnSide = localPlayerSide;
        pendingActionState.clear();
        clearAllIppatsuEligibility();
        updateLastAction(localPlayerSide, MultiPlayerActionType.GANG);
        queueVoiceAction("kang");
        if (shouldTriggerSuukaikanAbortiveDraw()) {
            finishAbortiveDraw("四杠散了", "四杠散了");
            return;
        }
        drawRinshanForCurrentTurn();
    }

    private boolean canLocalRon(int discardedTile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> currentTingTiles = resolveTingTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
        return canSeatWinWithYaku(localSeat, discardedTile, false, false)
                && !currentTingTiles.isEmpty()
                && !isLocalFuritenForTiles(currentTingTiles);
    }

    private boolean canLocalRonIgnoringFuriten(int discardedTile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return canSeatWinWithYaku(localSeat, discardedTile, false, false);
    }

    private boolean canLocalPon(int discardedTile) {
        return countNormalizedTile(getSeat(localPlayerSide).getConcealedTiles(), TileCatalog.normalizeForRiichi(discardedTile)) >= 2;
    }

    private boolean canLocalOpenKan(int discardedTile) {
        return countNormalizedTile(getSeat(localPlayerSide).getConcealedTiles(), TileCatalog.normalizeForRiichi(discardedTile)) >= 3;
    }

    private boolean canLocalChi(TableSide discardedSide, int discardedTile) {
        return !resolveChiPatternsForSide(discardedSide, discardedTile).isEmpty();
    }

    private List<Integer> buildChiRestrictedDiscards(int discardedTile, List<Integer> selectedHandTiles) {
        int normalizedDiscardedTile = TileCatalog.normalizeForRiichi(discardedTile);
        List<Integer> restricted = new ArrayList<>();
        restricted.add(normalizedDiscardedTile);
        if (selectedHandTiles == null || selectedHandTiles.size() != 2) {
            return restricted;
        }

        List<Integer> sortedHandTiles = new ArrayList<>();
        for (Integer tile : selectedHandTiles) {
            if (tile != null) {
                sortedHandTiles.add(TileCatalog.normalizeForRiichi(tile));
            }
        }
        sortedHandTiles.sort(Integer::compareTo);
        if (sortedHandTiles.size() != 2) {
            return restricted;
        }

        int first = sortedHandTiles.get(0);
        int second = sortedHandTiles.get(1);

        if (first + 1 == normalizedDiscardedTile && normalizedDiscardedTile + 1 == second) {
            return restricted;
        }

        List<Integer> fullSequence = new ArrayList<>(sortedHandTiles);
        fullSequence.add(normalizedDiscardedTile);
        fullSequence.sort(Integer::compareTo);
        if (fullSequence.size() != 3) {
            return List.of(normalizedDiscardedTile);
        }

        int min = fullSequence.get(0);
        int max = fullSequence.get(2);
        int suitBase = (min / 10) * 10;
        if (normalizedDiscardedTile == min) {
            int upper = max + 1;
            if (upper / 10 == suitBase / 10 && upper % 10 <= 9) {
                restricted.add(upper);
            }
        } else if (normalizedDiscardedTile == max) {
            int lower = min - 1;
            if (lower / 10 == suitBase / 10 && lower % 10 >= 1) {
                restricted.add(lower);
            }
        }
        return restricted;
    }

    private List<List<Integer>> resolveChiPatternsForSide(TableSide discardedSide, int discardedTile) {
        if (discardedSide != TableSide.LEFT) {
            return List.of();
        }
        int normalized = TileCatalog.normalizeForRiichi(discardedTile);
        if (!TileCatalog.isSuitTile(normalized)) {
            return List.of();
        }

        int base = (normalized / 10) * 10;
        int rank = normalized % 10;
        List<List<Integer>> candidates = new ArrayList<>();
        if (rank >= 3) {
            candidates.add(List.of(base + rank - 2, base + rank - 1));
        }
        if (rank >= 2 && rank <= 8) {
            candidates.add(List.of(base + rank - 1, base + rank + 1));
        }
        if (rank <= 7) {
            candidates.add(List.of(base + rank + 1, base + rank + 2));
        }

        List<Integer> concealed = getSeat(localPlayerSide).getConcealedTiles();
        List<List<Integer>> validCandidates = new ArrayList<>();
        for (List<Integer> candidate : candidates) {
            if (countNormalizedTile(concealed, candidate.get(0)) >= 1
                    && countNormalizedTile(concealed, candidate.get(1)) >= 1) {
                validCandidates.add(candidate);
            }
        }
        return validCandidates;
    }

    private boolean containsChiPattern(List<List<Integer>> availablePatterns, List<Integer> targetPattern) {
        for (List<Integer> pattern : availablePatterns) {
            if (pattern.size() == targetPattern.size() && pattern.equals(targetPattern)) {
                return true;
            }
        }
        return false;
    }

    private List<String> getLocalRiichiDiscardOptions() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.getDrawnTile() == null || localSeat.hasOpenCalls()) {
            return List.of();
        }

        List<String> options = new ArrayList<>();
        List<Integer> concealed = localSeat.getConcealedTiles();
        Integer drawnTile = localSeat.getDrawnTile();
        for (int i = 0; i < concealed.size(); i++) {
            List<Integer> simulatedClosed = new ArrayList<>(concealed);
            simulatedClosed.remove(i);
            simulatedClosed.add(drawnTile);
            if (!checker.getTingTiles(operator.toArrayForCheck(simulatedClosed, null), localSeat.getFixedMeldCount()).isEmpty()) {
                options.add("h" + i);
            }
        }

        if (!checker.getTingTiles(operator.toArrayForCheck(concealed, null), localSeat.getFixedMeldCount()).isEmpty()) {
            options.add("d");
        }
        return options;
    }

    private List<Integer> getLocalAddedKanCandidates() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        if (localSeat.isRiichiDeclared()) {
            return List.of();
        }
        return localSeat.getAddedKanCandidateTiles();
    }

    private List<Integer> getLocalConcealedKanCandidates() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> candidates = operator.getAnGangCandidates(localSeat.getConcealedTiles(), localSeat.getDrawnTile());
        if (!localSeat.isRiichiDeclared()) {
            return candidates;
        }
        List<Integer> validCandidates = new ArrayList<>();
        for (int candidate : candidates) {
            if (canRiichiConcealedKan(candidate)) {
                validCandidates.add(candidate);
            }
        }
        return validCandidates;
    }

    private boolean canRiichiConcealedKan(int gangTile) {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        List<Integer> currentWaits = resolveTingTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
        if (currentWaits.isEmpty() || localSeat.getDrawnTile() == null) {
            return false;
        }

        List<Integer> simulatedClosedHand = new ArrayList<>(localSeat.getConcealedTiles());
        simulatedClosedHand.add(localSeat.getDrawnTile());

        int removed = 0;
        for (int i = simulatedClosedHand.size() - 1; i >= 0; i--) {
            if (TileCatalog.normalizeForRiichi(simulatedClosedHand.get(i)) == gangTile) {
                simulatedClosedHand.remove(i);
                removed++;
                if (removed == 4) {
                    break;
                }
            }
        }
        if (removed != 4) {
            return false;
        }

        List<Integer> waitsAfterGang = checker.getTingTiles(
                operator.toArrayForCheck(simulatedClosedHand, null),
                localSeat.getFixedMeldCount() + 1
        );
        boolean waitsUnchanged = new java.util.HashSet<>(currentWaits).equals(new java.util.HashSet<>(waitsAfterGang));
        if (!waitsUnchanged) {
            return false;
        }
        if (isRiichiKanHandShapeRuleEnabled()
                && changesRiichiKanHandShape(localSeat, gangTile)) {
            return false;
        }
        if (isRiichiKanWaitShapeRuleEnabled()
                && changesRiichiKanWaitShape(localSeat, gangTile)) {
            return false;
        }
        if (isRiichiKanSokanRuleEnabled()
                && causesRiichiKanSokan(localSeat, gangTile)) {
            return false;
        }
        return true;
    }

    private boolean causesRiichiKanSokan(MultiPlayerSeatModel localSeat, int gangTile) {
        if (localSeat == null || localSeat.getDrawnTile() == null) {
            return false;
        }

        int normalizedGangTile = TileCatalog.normalizeForRiichi(gangTile);
        if (!TileCatalog.isSuitTile(normalizedGangTile)) {
            return true;
        }

        List<Integer> fullHand = new ArrayList<>(localSeat.getConcealedTiles());
        fullHand.add(localSeat.getDrawnTile());
        if (countNormalizedTile(fullHand, normalizedGangTile) < 4) {
            return false;
        }

        return couldTileParticipateInSequence(fullHand, normalizedGangTile);
    }

    private boolean changesRiichiKanHandShape(MultiPlayerSeatModel localSeat, int gangTile) {
        if (localSeat == null || localSeat.getDrawnTile() == null) {
            return false;
        }
        int normalizedGangTile = TileCatalog.normalizeForRiichi(gangTile);
        List<Integer> currentWaits = resolveTingTilesForClosedHand(localSeat.getConcealedTiles(), localSeat);
        Set<String> roleKinds = new HashSet<>();
        for (int wait : currentWaits) {
            roleKinds.addAll(resolveGangTileRoleKinds(
                    collectRiichiKanStandardPatterns(localSeat.getConcealedTiles(), localSeat.getFixedMeldCount(), wait),
                    normalizedGangTile
            ));
        }
        return roleKinds.contains("PAIR") && roleKinds.contains("TRIPLET");
    }

    private boolean changesRiichiKanWaitShape(MultiPlayerSeatModel localSeat, int gangTile) {
        if (localSeat == null || localSeat.getDrawnTile() == null) {
            return false;
        }
        List<Integer> currentClosedHand = new ArrayList<>(localSeat.getConcealedTiles());
        List<Integer> closedAfterGang = buildClosedHandAfterConcealedKan(localSeat, gangTile);
        if (closedAfterGang == null) {
            return false;
        }

        Map<Integer, Set<String>> waitTypesBefore = resolveWaitTypeMap(
                currentClosedHand,
                localSeat.getFixedMeldCount()
        );
        Map<Integer, Set<String>> waitTypesAfter = resolveWaitTypeMap(
                closedAfterGang,
                localSeat.getFixedMeldCount() + 1
        );
        return !waitTypesBefore.equals(waitTypesAfter);
    }

    private boolean couldTileParticipateInSequence(List<Integer> tiles, int normalizedTile) {
        if (tiles == null || !TileCatalog.isSuitTile(normalizedTile)) {
            return false;
        }

        int[] counts = new int[40];
        for (int tile : tiles) {
            counts[TileCatalog.normalizeForRiichi(tile)]++;
        }

        int rank = normalizedTile % 10;
        if (rank >= 3 && counts[normalizedTile - 2] > 0 && counts[normalizedTile - 1] > 0) {
            return true;
        }
        if (rank >= 2 && rank <= 8 && counts[normalizedTile - 1] > 0 && counts[normalizedTile + 1] > 0) {
            return true;
        }
        if (rank <= 7 && counts[normalizedTile + 1] > 0 && counts[normalizedTile + 2] > 0) {
            return true;
        }
        return false;
    }

    private int countNormalizedTile(List<Integer> tiles, int normalizedTile) {
        int count = 0;
        for (int tile : tiles) {
            if (TileCatalog.normalizeForRiichi(tile) == normalizedTile) {
                count++;
            }
        }
        return count;
    }

    private List<Integer> buildClosedHandAfterConcealedKan(MultiPlayerSeatModel seat, int gangTile) {
        if (seat == null || seat.getDrawnTile() == null) {
            return null;
        }
        List<Integer> simulatedClosedHand = new ArrayList<>(seat.getConcealedTiles());
        simulatedClosedHand.add(seat.getDrawnTile());
        int removed = 0;
        for (int i = simulatedClosedHand.size() - 1; i >= 0; i--) {
            if (TileCatalog.normalizeForRiichi(simulatedClosedHand.get(i)) == gangTile) {
                simulatedClosedHand.remove(i);
                removed++;
                if (removed == 4) {
                    break;
                }
            }
        }
        return removed == 4 ? simulatedClosedHand : null;
    }

    private Map<Integer, Set<String>> resolveWaitTypeMap(List<Integer> closedTiles, int fixedMeldCount) {
        Map<Integer, Set<String>> waitTypeMap = new HashMap<>();
        if (closedTiles == null) {
            return waitTypeMap;
        }
        List<Integer> waits = checker.getTingTiles(operator.toArrayForCheck(closedTiles, null), fixedMeldCount);
        for (int wait : waits) {
            List<RiichiKanPattern> patterns = collectRiichiKanStandardPatterns(closedTiles, fixedMeldCount, wait);
            if (patterns.isEmpty()) {
                waitTypeMap.put(wait, Set.of("SPECIAL"));
                continue;
            }
            Set<String> waitTypes = new HashSet<>();
            for (RiichiKanPattern pattern : patterns) {
                waitTypes.add(pattern.resolveWaitType(wait));
            }
            waitTypeMap.put(wait, waitTypes);
        }
        return waitTypeMap;
    }

    private Set<String> resolveGangTileRoleKinds(List<RiichiKanPattern> patterns, int gangTile) {
        Set<String> roles = new HashSet<>();
        for (RiichiKanPattern pattern : patterns) {
            roles.addAll(pattern.resolveGangTileRoles(gangTile));
        }
        return roles;
    }

    private List<RiichiKanPattern> collectRiichiKanStandardPatterns(List<Integer> closedTiles, int fixedMeldCount, Integer winningTile) {
        List<RiichiKanPattern> patterns = new ArrayList<>();
        if (closedTiles == null) {
            return patterns;
        }
        List<Integer> tiles = new ArrayList<>(closedTiles);
        if (winningTile != null) {
            tiles.add(winningTile);
        }
        int expectedTileCount = 13 - fixedMeldCount * 3 + (winningTile == null ? 0 : 1);
        if (tiles.size() != expectedTileCount) {
            return patterns;
        }

        int[] counts = new int[38];
        for (int tile : tiles) {
            counts[TileCatalog.normalizeForRiichi(tile)]++;
        }

        int targetClosedMeldCount = 4 - fixedMeldCount;
        Set<String> seen = new HashSet<>();
        for (int tile = 1; tile < counts.length; tile++) {
            if (counts[tile] >= 2) {
                counts[tile] -= 2;
                collectRiichiKanPatternsRecursive(counts, targetClosedMeldCount, tile, new ArrayList<>(), patterns, seen);
                counts[tile] += 2;
            }
        }
        return patterns;
    }

    private void collectRiichiKanPatternsRecursive(
            int[] counts,
            int remainingMelds,
            int pairTile,
            List<RiichiKanMeld> melds,
            List<RiichiKanPattern> patterns,
            Set<String> seen
    ) {
        if (remainingMelds == 0) {
            if (findFirstNonZeroTile(counts) == -1) {
                RiichiKanPattern pattern = new RiichiKanPattern(pairTile, melds);
                if (seen.add(pattern.getSignature())) {
                    patterns.add(pattern);
                }
            }
            return;
        }

        int firstTile = findFirstNonZeroTile(counts);
        if (firstTile == -1) {
            return;
        }

        if (counts[firstTile] >= 3) {
            counts[firstTile] -= 3;
            melds.add(new RiichiKanMeld("TRIPLET", firstTile));
            collectRiichiKanPatternsRecursive(counts, remainingMelds - 1, pairTile, melds, patterns, seen);
            melds.remove(melds.size() - 1);
            counts[firstTile] += 3;
        }

        if (canStartRiichiKanSequence(firstTile, counts)) {
            counts[firstTile]--;
            counts[firstTile + 1]--;
            counts[firstTile + 2]--;
            melds.add(new RiichiKanMeld("SEQUENCE", firstTile));
            collectRiichiKanPatternsRecursive(counts, remainingMelds - 1, pairTile, melds, patterns, seen);
            melds.remove(melds.size() - 1);
            counts[firstTile]++;
            counts[firstTile + 1]++;
            counts[firstTile + 2]++;
        }
    }

    private int findFirstNonZeroTile(int[] counts) {
        for (int tile : TileCatalog.getBaseHuTiles()) {
            if (counts[tile] > 0) {
                return tile;
            }
        }
        return -1;
    }

    private boolean canStartRiichiKanSequence(int tile, int[] counts) {
        if (!TileCatalog.isSuitTile(tile)) {
            return false;
        }
        int rank = tile % 10;
        return rank <= 7 && counts[tile + 1] > 0 && counts[tile + 2] > 0;
    }

    private static class RiichiKanMeld {
        private final String kind;
        private final int baseTile;

        private RiichiKanMeld(String kind, int baseTile) {
            this.kind = kind;
            this.baseTile = baseTile;
        }

        private boolean containsTile(int tile) {
            if ("TRIPLET".equals(kind)) {
                return baseTile == tile;
            }
            return baseTile <= tile && tile <= baseTile + 2;
        }

        private String getSignaturePart() {
            return kind + ":" + baseTile;
        }

        private String resolveWaitType(int winningTile) {
            if ("TRIPLET".equals(kind)) {
                return "TRIPLET";
            }
            int rank = baseTile % 10;
            if (winningTile == baseTile + 1) {
                return "KANCHAN";
            }
            if (winningTile == baseTile) {
                return rank == 7 ? "PENCHAN" : "RYANMEN";
            }
            if (winningTile == baseTile + 2) {
                return rank == 1 ? "PENCHAN" : "RYANMEN";
            }
            return "SEQUENCE";
        }
    }

    private static class RiichiKanPattern {
        private final int pairTile;
        private final List<RiichiKanMeld> melds;

        private RiichiKanPattern(int pairTile, List<RiichiKanMeld> melds) {
            this.pairTile = pairTile;
            this.melds = new ArrayList<>(melds);
        }

        private String getSignature() {
            List<String> parts = new ArrayList<>();
            parts.add("PAIR:" + pairTile);
            for (RiichiKanMeld meld : melds) {
                parts.add(meld.getSignaturePart());
            }
            Collections.sort(parts);
            return String.join("|", parts);
        }

        private Set<String> resolveGangTileRoles(int gangTile) {
            Set<String> roles = new HashSet<>();
            if (pairTile == gangTile) {
                roles.add("PAIR");
            }
            for (RiichiKanMeld meld : melds) {
                if (meld.containsTile(gangTile)) {
                    roles.add(meld.kind);
                }
            }
            return roles;
        }

        private String resolveWaitType(int winningTile) {
            if (pairTile == winningTile) {
                return "PAIR";
            }
            for (RiichiKanMeld meld : melds) {
                if (meld.containsTile(winningTile)) {
                    return meld.resolveWaitType(winningTile);
                }
            }
            return "SPECIAL";
        }
    }

    private boolean canSeatWinWithYaku(MultiPlayerSeatModel seat, Integer winningTile, boolean tsumo, boolean rinshanWin) {
        if (!canSeatHu(seat, winningTile)) {
            return false;
        }
        return hasRealYaku(evaluateSeatWin(seat, winningTile, tsumo, rinshanWin));
    }

    private boolean wouldDiscardSkipLocalTsumo() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        return !pendingActionState.isOpen()
                && currentTurnSide == localPlayerSide
                && localSeat.getDrawnTile() != null
                && !localSeat.isPendingDiscardAfterCall()
                && canSeatWinWithYaku(localSeat, localSeat.getDrawnTile(), true, false);
    }

    private boolean canDeclareDoubleRiichi(MultiPlayerSeatModel seat) {
        if (seat == null || !seat.getDiscardedTiles().isEmpty()) {
            return false;
        }
        for (MultiPlayerSeatModel otherSeat : seats.values()) {
            if (!otherSeat.getOpenMelds().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean canSeatHu(MultiPlayerSeatModel seat, Integer winningTile) {
        if (seat == null || winningTile == null) {
            return false;
        }
        int fixedMeldCount = seat.getFixedMeldCount();
        int expectedClosedCount = 14 - fixedMeldCount * 3;
        int currentClosedCount = seat.getConcealedTiles().size() + 1;
        if (currentClosedCount != expectedClosedCount) {
            return false;
        }
        return checker.checkHu(operator.toArrayForCheck(seat.getConcealedTiles(), winningTile), fixedMeldCount).isCanHu();
    }

    private void markSkippedLocalWinningChance() {
        MultiPlayerSeatModel localSeat = getSeat(localPlayerSide);
        localSeat.setIppatsuEligible(false);
        if (localSeat.isRiichiDeclared()) {
            localRiichiFuriten = true;
        } else {
            localSameTurnFuriten = true;
        }
    }

    private void clearAllIppatsuEligibility() {
        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.setIppatsuEligible(false);
        }
    }

    private boolean isLocalFuritenForTiles(List<Integer> winningTiles) {
        if (winningTiles == null || winningTiles.isEmpty()) {
            return false;
        }
        if (localRiichiFuriten || localSameTurnFuriten) {
            return true;
        }

        List<Integer> discardedTiles = getSeat(localPlayerSide).getDiscardedTiles();
        for (int winningTile : winningTiles) {
            int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);
            for (int discardedTile : discardedTiles) {
                if (TileCatalog.normalizeForRiichi(discardedTile) == normalizedWinningTile) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isLocalFuritenForTilesAfterAddingDiscard(List<Integer> winningTiles, int additionalDiscardedTile) {
        if (winningTiles == null || winningTiles.isEmpty()) {
            return false;
        }
        if (localRiichiFuriten || localSameTurnFuriten) {
            return true;
        }

        List<Integer> discardedTiles = new ArrayList<>(getSeat(localPlayerSide).getDiscardedTiles());
        discardedTiles.add(additionalDiscardedTile);
        for (int winningTile : winningTiles) {
            int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);
            for (int discardedTile : discardedTiles) {
                if (TileCatalog.normalizeForRiichi(discardedTile) == normalizedWinningTile) {
                    return true;
                }
            }
        }
        return false;
    }

    private RiichiSettlementResult evaluateLocalWin(Integer winningTile, boolean tsumo, boolean rinshanWin) {
        return evaluateSeatWin(getSeat(localPlayerSide), winningTile, tsumo, rinshanWin);
    }

    private RiichiSettlementResult evaluateSeatWin(MultiPlayerSeatModel seat, Integer winningTile, boolean tsumo, boolean rinshanWin) {
        if (seat == null || winningTile == null) {
            return new RiichiSettlementResult();
        }
        boolean riichiDeclared = seat.isRiichiDeclared();
        boolean doubleRiichiDeclared = seat.isDoubleRiichiDeclared();
        boolean ippatsuEligible = seat.isIppatsuEligible();
        boolean haiteiWin = wall.getRemainingCount() == 0 && !rinshanWin;
        boolean dealer = seat.getSeatWind() == Wind.EAST;
        boolean firstTurnSelfDrawWin = tsumo
                && seat.getOpenMelds().isEmpty()
                && seats.values().stream().allMatch(otherSeat -> otherSeat.getRiverTiles().isEmpty() && otherSeat.getOpenMelds().isEmpty());
        return yakuEvaluator.evaluate(
                seat.getConcealedTiles(),
                winningTile,
                seat.getOpenMelds(),
                wall,
                riichiDeclared,
                doubleRiichiDeclared,
                ippatsuEligible,
                tsumo,
                riichiDeclared,
                rinshanWin,
                haiteiWin,
                dealer,
                firstTurnSelfDrawWin,
                seat.getSeatWind(),
                prevailingWind
        );
    }

    private Map<TableSide, Integer> buildRonScoreDeltas(
            RiichiSettlementResult result,
            TableSide winner,
            TableSide loser,
            TableSide liableSide,
            ScoringItem liabilityItem
    ) {
        Map<TableSide, Integer> deltas = new EnumMap<>(TableSide.class);
        if (result == null || winner == null || loser == null) {
            return deltas;
        }
        int ronPoints = Math.max(0, result.getPoints());
        int honbaBonus = honbaCount * 300;
        int kyotakuBonus = kyotakuCount * 1000;
        int totalPayment = ronPoints + honbaBonus;
        deltas.put(winner, totalPayment + kyotakuBonus);
        if (liableSide == null || liableSide == loser || liabilityItem == null) {
            deltas.put(loser, -totalPayment);
            return deltas;
        }
        int liabilityRonPoints = calculateYakumanRonPoints(liabilityItem, winner == dealerSide);
        int liablePayment = liabilityRonPoints / 2;
        int loserPayment = totalPayment - liablePayment;
        deltas.put(loser, -loserPayment);
        deltas.put(liableSide, -liablePayment);
        return deltas;
    }

    private Map<TableSide, Integer> buildTsumoScoreDeltas(
            RiichiSettlementResult result,
            TableSide winner,
            TableSide liableSide,
            ScoringItem liabilityItem
    ) {
        Map<TableSide, Integer> standardDeltas = buildStandardTsumoScoreDeltas(result, winner);
        if (liableSide == null || winner == null || liableSide == winner || liabilityItem == null) {
            return standardDeltas;
        }
        Map<TableSide, Integer> deltas = new EnumMap<>(standardDeltas);
        Map<TableSide, Integer> liabilityDeltas = buildStandardTsumoScoreDeltas(
                createYakumanOnlySettlementResult(liabilityItem, winner == dealerSide),
                winner
        );
        int transfer = 0;
        for (Map.Entry<TableSide, Integer> entry : liabilityDeltas.entrySet()) {
            TableSide side = entry.getKey();
            if (side == winner || side == liableSide) {
                continue;
            }
            int amount = Math.max(0, -entry.getValue());
            if (amount <= 0) {
                continue;
            }
            deltas.put(side, deltas.getOrDefault(side, 0) + amount);
            transfer += amount;
        }
        deltas.put(liableSide, deltas.getOrDefault(liableSide, 0) - transfer);
        return deltas;
    }

    private Map<TableSide, Integer> buildStandardTsumoScoreDeltas(RiichiSettlementResult result, TableSide winner) {
        Map<TableSide, Integer> deltas = new EnumMap<>(TableSide.class);
        if (result == null || winner == null) {
            return deltas;
        }
        String display = result.getPointDisplay() == null ? "" : result.getPointDisplay().trim();
        int honbaPayment = honbaCount * 100;
        int kyotakuBonus = kyotakuCount * 1000;
        int winnerGain = kyotakuBonus;
        MultiPlayerSeatModel winnerSeat = getSeat(winner);
        if (winnerSeat == null) {
            return deltas;
        }

        if (display.endsWith("all")) {
            int payment = parseLeadingNumber(display);
            if (payment <= 0) {
                return deltas;
            }
            int eachPayment = payment + honbaPayment;
            for (TableSide side : seats.keySet()) {
                if (side == winner) {
                    continue;
                }
                deltas.put(side, -eachPayment);
                winnerGain += eachPayment;
            }
            deltas.put(winner, winnerGain);
            return deltas;
        }

        String[] parts = display.split("/");
        if (parts.length != 2) {
            return deltas;
        }
        int childPayment = parseLeadingNumber(parts[0]);
        int dealerPayment = parseLeadingNumber(parts[1]);
        if (childPayment <= 0 || dealerPayment <= 0) {
            return deltas;
        }

        for (TableSide side : seats.keySet()) {
            if (side == winner) {
                continue;
            }
            MultiPlayerSeatModel payer = getSeat(side);
            if (payer == null) {
                continue;
            }
            int payment = (payer.getSeatWind() == Wind.EAST ? dealerPayment : childPayment) + honbaPayment;
            deltas.put(side, -payment);
            winnerGain += payment;
        }
        deltas.put(winner, winnerGain);
        return deltas;
    }

    private Map<TableSide, Integer> buildExhaustiveDrawScoreDeltas(List<TableSide> tenpaiSides) {
        Map<TableSide, Integer> deltas = new EnumMap<>(TableSide.class);
        if (tenpaiSides == null) {
            return deltas;
        }
        int tenpaiCount = tenpaiSides.size();
        if (tenpaiCount <= 0 || tenpaiCount >= 4) {
            return deltas;
        }

        int notenCount = 4 - tenpaiCount;
        int tenpaiGain = 3000 / tenpaiCount;
        int notenLoss = 3000 / notenCount;
        for (TableSide side : seats.keySet()) {
            deltas.put(side, tenpaiSides.contains(side) ? tenpaiGain : -notenLoss);
        }
        return deltas;
    }

    private int parseLeadingNumber(String text) {
        if (text == null) {
            return 0;
        }
        String digits = text.trim().replaceAll("[^0-9].*$", "");
        if (digits.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }

    private TableSide resolveLiabilitySide(MultiPlayerSeatModel winnerSeat, RiichiSettlementResult result) {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || winnerSeat == null || result == null) {
            return null;
        }
        ScoringItem item = resolveLiabilityScoringItem(winnerSeat, result);
        if (item == null) {
            return null;
        }
        RiichiYaku yaku = resolveLiabilityYakuman(item.getDisplayName());
        return yaku == null ? null : winnerSeat.getLiabilitySide(yaku);
    }

    private ScoringItem resolveLiabilityScoringItem(MultiPlayerSeatModel winnerSeat, RiichiSettlementResult result) {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || winnerSeat == null || result == null) {
            return null;
        }
        for (ScoringItem item : result.getScoringItems()) {
            RiichiYaku yaku = resolveLiabilityYakuman(item == null ? null : item.getDisplayName());
            if (yaku == null) {
                continue;
            }
            if (winnerSeat.getLiabilitySide(yaku) != null) {
                return item;
            }
        }
        return null;
    }

    private int calculateYakumanRonPoints(ScoringItem liabilityItem, boolean dealer) {
        if (liabilityItem == null || !liabilityItem.isYakuman()) {
            return 0;
        }
        int multiplier = Math.max(1, liabilityItem.getYakumanMultiplier());
        return (dealer ? 48000 : 32000) * multiplier;
    }

    private RiichiSettlementResult createYakumanOnlySettlementResult(ScoringItem liabilityItem, boolean dealer) {
        RiichiSettlementResult result = new RiichiSettlementResult();
        if (liabilityItem == null || !liabilityItem.isYakuman()) {
            return result;
        }
        int ronPoints = calculateYakumanRonPoints(liabilityItem, dealer);
        result.setPoints(ronPoints);
        if (dealer) {
            result.setPointDisplay((ronPoints / 3) + " all");
        } else {
            result.setPointDisplay((ronPoints / 4) + " / " + (ronPoints / 2));
        }
        result.setScoringItems(List.of(liabilityItem));
        return result;
    }

    private RiichiYaku resolveLiabilityYakuman(String displayName) {
        if (displayName == null) {
            return null;
        }
        return switch (displayName) {
            case "大三元" -> RiichiYaku.DAISANGEN;
            case "大四喜" -> RiichiYaku.DAISUUSHII;
            case "四杠子" -> RiichiYaku.SUUKANTSU;
            default -> null;
        };
    }

    private void updateLiabilityAfterPon(MultiPlayerSeatModel seat, TableSide discardedSide, int discardedTile) {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || seat == null || discardedSide == null) {
            return;
        }
        int normalizedTile = TileCatalog.normalizeForRiichi(discardedTile);
        if (isDragonTile(normalizedTile) && countOpenDragonTripletOrKanMelds(seat) >= 3) {
            seat.setLiabilitySide(RiichiYaku.DAISANGEN, discardedSide);
        }
        if (isWindTile(normalizedTile) && countOpenWindTripletOrKanMelds(seat) >= 4) {
            seat.setLiabilitySide(RiichiYaku.DAISUUSHII, discardedSide);
        }
    }

    private void updateLiabilityAfterOpenKan(MultiPlayerSeatModel seat, TableSide discardedSide, int discardedTile) {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || seat == null || discardedSide == null) {
            return;
        }
        int normalizedTile = TileCatalog.normalizeForRiichi(discardedTile);
        if (isDragonTile(normalizedTile) && countOpenDragonTripletOrKanMelds(seat) >= 3) {
            seat.setLiabilitySide(RiichiYaku.DAISANGEN, discardedSide);
        }
        if (isWindTile(normalizedTile) && countOpenWindTripletOrKanMelds(seat) >= 4) {
            seat.setLiabilitySide(RiichiYaku.DAISUUSHII, discardedSide);
        }
        if (countKanMelds(seat) >= 4) {
            seat.setLiabilitySide(RiichiYaku.SUUKANTSU, discardedSide);
        }
    }

    private int countOpenDragonTripletOrKanMelds(MultiPlayerSeatModel seat) {
        int count = 0;
        for (OpenMeld meld : seat.getOpenMelds()) {
            if (isTripletOrKanOfAny(meld, DRAGON_TILES)) {
                count++;
            }
        }
        return count;
    }

    private int countOpenWindTripletOrKanMelds(MultiPlayerSeatModel seat) {
        int count = 0;
        for (OpenMeld meld : seat.getOpenMelds()) {
            if (isTripletOrKanOfAny(meld, WIND_TILES)) {
                count++;
            }
        }
        return count;
    }

    private int countKanMelds(MultiPlayerSeatModel seat) {
        int count = 0;
        for (OpenMeld meld : seat.getOpenMelds()) {
            if (meld.getTiles().size() == 4) {
                count++;
            }
        }
        return count;
    }

    private boolean isTripletOrKanOfAny(OpenMeld meld, int[] tiles) {
        List<Integer> meldTiles = meld == null ? List.of() : meld.getTiles();
        if (meldTiles.size() < 3) {
            return false;
        }
        int normalized = TileCatalog.normalizeForRiichi(meldTiles.get(0));
        if (!contains(tiles, normalized)) {
            return false;
        }
        for (int tile : meldTiles) {
            if (TileCatalog.normalizeForRiichi(tile) != normalized) {
                return false;
            }
        }
        return true;
    }

    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    private boolean isDragonTile(int tile) {
        return tile >= 35 && tile <= 37;
    }

    private boolean isWindTile(int tile) {
        return tile >= 31 && tile <= 34;
    }

    /**
     * 生成当前桌面的展示快照。
     *
     * @return 当前可渲染状态
     */
    public MultiPlayerTableState createTableStateSnapshot() {
        List<PlayerSeatState> snapshotSeats = new ArrayList<>();
        for (TableSide side : List.of(TableSide.TOP, TableSide.RIGHT, TableSide.BOTTOM, TableSide.LEFT)) {
            MultiPlayerSeatModel seat = getSeat(side);
            snapshotSeats.add(new PlayerSeatState(
                    side,
                    seat.getName(),
                    resolveSeatTitle(seat),
                    seat.getScore(),
                    seat.getSeatWind(),
                    seat.getConcealedTileDisplayCount(),
                    seat.createVisibleTiles(),
                    seat.getRiverTiles(),
                    seat.getOpenMelds(),
                    seat.getDrawnTile() != null,
                    seat.getRiichiTileIndex(),
                    seat.isLocalPlayer()
            ));
        }

        List<PlayerSeatState> tenpaiSeatSnapshots = new ArrayList<>();
        for (TableSide side : exhaustiveDrawTenpaiSides) {
            for (PlayerSeatState seat : snapshotSeats) {
                if (seat.getSide() == side) {
                    tenpaiSeatSnapshots.add(seat);
                    break;
                }
            }
        }

        return new MultiPlayerTableState(
                ruleSet.getVariant(),
                matchLabel,
                roundLabel,
                honbaCount,
                kyotakuCount,
                wall.getRemainingCount(),
                roundOver && !resultLabel.isBlank(),
                roundOver && "荒牌流局".equals(resultLabel),
                matchFinished,
                resultLabel,
                settlementWinningTile,
                settlementWinnerSide,
                settlementResult,
                wall.getAllDoraIndicators(),
                wall.getVisibleDoraIndicators(),
                wall.getAllUraIndicators(),
                getSeat(localPlayerSide).isRiichiDeclared() ? wall.getVisibleUraIndicators().size() : 0,
                settlementScoreDeltas,
                snapshotSeats,
                tenpaiSeatSnapshots,
                buildRankingSeats()
        );
    }

    public MultiPlayerWallDebugState createWallDebugSnapshot() {
        List<MultiPlayerWallDebugState.HandRow> handRows = new ArrayList<>();
        for (Wind wind : List.of(Wind.EAST, Wind.SOUTH, Wind.WEST, Wind.NORTH)) {
            MultiPlayerSeatModel matchedSeat = null;
            for (MultiPlayerSeatModel seat : seats.values()) {
                if (seat.getSeatWind() == wind) {
                    matchedSeat = seat;
                    break;
                }
            }
            handRows.add(new MultiPlayerWallDebugState.HandRow(
                    wind,
                    matchedSeat == null ? List.of() : matchedSeat.getInitialHandTiles()
            ));
        }

        int openingHandTileCount = handRows.stream()
                .mapToInt(row -> Math.min(13, row.getConcealedTiles().size()))
                .sum();
        List<Integer> initialLiveWallTiles = wall.getInitialLiveWallTiles();
        int liveWallStartIndex = Math.min(openingHandTileCount, initialLiveWallTiles.size());
        List<Integer> visibleLiveWallTiles = new ArrayList<>(initialLiveWallTiles.subList(liveWallStartIndex, initialLiveWallTiles.size()));
        int visibleNormalDrawCount = Math.max(0, wall.getNormalDrawCount() - openingHandTileCount) + wallDebugInitialDrawCount;
        visibleNormalDrawCount = Math.min(visibleNormalDrawCount, visibleLiveWallTiles.size());

        List<Integer> indicatorTiles = new ArrayList<>();
        indicatorTiles.addAll(wall.getAllDoraIndicators());
        indicatorTiles.addAll(wall.getAllUraIndicators());

        return new MultiPlayerWallDebugState(
                handRows,
                visibleLiveWallTiles,
                visibleNormalDrawCount,
                wall.getRinshanDrawCount(),
                wall.getDeadWallTilesInDebugOrder(),
                indicatorTiles,
                wall.getRevealedDoraCount(),
                wall.getRinshanTiles(),
                wall.getRinshanDrawCount()
        );
    }

    /**
     * 初始化基础座位信息。
     *
     * @param previewState 预览状态
     */
    private void initializeSeatModels(MultiPlayerTableState previewState) {
        matchLabel = previewState.getMatchLabel();
        prevailingWind = Wind.EAST;
        roundNumber = 1;
        roundLabel = previewState.getRoundLabel();
        honbaCount = 0;
        kyotakuCount = 0;

        for (PlayerSeatState seatState : previewState.getSeats()) {
            MultiPlayerSeatModel seatModel = new MultiPlayerSeatModel(
                    seatState.getSide(),
                    seatState.getName(),
                    seatState.getTitle(),
                    seatState.getScore(),
                    seatState.getSeatWind(),
                    seatState.isLocalPlayer()
            );
            seats.put(seatState.getSide(), seatModel);
            if (seatState.getSeatWind() == Wind.EAST) {
                dealerSide = seatState.getSide();
            }
            if (seatState.isLocalPlayer()) {
                localPlayerSide = seatState.getSide();
            }
        }

        if (localPlayerSide == null) {
            localPlayerSide = TableSide.BOTTOM;
        }
        if (dealerSide == null) {
            dealerSide = localPlayerSide;
        }
        initializeInitialSeatPriority();
        updateRoundLabel();
        applySeatWindsForDealer();
    }

    /**
     * 当前出牌方摸一张牌。
     */
    private void drawForCurrentTurn() {
        if (wall.isEmpty()) {
            finishExhaustiveDraw("牌山已空，荒牌流局");
            return;
        }

        for (MultiPlayerSeatModel otherSeat : seats.values()) {
            otherSeat.revealPendingRiichiStick();
        }
        if (currentTurnSide == localPlayerSide) {
            localSameTurnFuriten = false;
        }
        MultiPlayerSeatModel seat = getSeat(currentTurnSide);
        seat.draw(operator, wall);
        pendingActionState.clear();
        updateLastAction(currentTurnSide, MultiPlayerActionType.DRAW);
        if (seat.isLocalPlayer()) {
            message = "轮到你出牌";
        } else {
            message = seat.getName() + " 摸牌中";
        }
    }

    /**
     * 执行杠后的岭上补牌，并翻开新的杠宝牌指示牌。
     */
    private void drawRinshanForCurrentTurn() {
        if (wall.getRemainingRinshanCount() == 0) {
            finishExhaustiveDraw("岭上牌已空，荒牌流局");
            return;
        }

        for (MultiPlayerSeatModel otherSeat : seats.values()) {
            otherSeat.revealPendingRiichiStick();
        }
        if (currentTurnSide == localPlayerSide) {
            localSameTurnFuriten = false;
        }
        wall.revealKanDora();
        MultiPlayerSeatModel seat = getSeat(currentTurnSide);
        seat.drawRinshan(wall);
        pendingActionState.clear();
        updateLastAction(currentTurnSide, MultiPlayerActionType.DRAW);
        if (seat.isLocalPlayer()) {
            message = "杠后补摸，请出牌";
        } else {
            message = seat.getName() + " 岭上摸牌中";
        }
    }

    /**
     * 轮转到下一家。
     */
    private void advanceToNextTurn() {
        currentTurnSide = nextTableSide(currentTurnSide);
    }

    /**
     * 获取指定方位座位。
     *
     * @param side 相对方位
     * @return 座位模型
     */
    private MultiPlayerSeatModel getSeat(TableSide side) {
        MultiPlayerSeatModel seat = seats.get(side);
        if (seat == null) {
            throw new IllegalStateException("缺少方位座位：" + side);
        }
        return seat;
    }

    /**
     * 生成用于 UI 的座位副标题。
     *
     * @param seat 座位模型
     * @return 副标题
     */
    private String resolveSeatTitle(MultiPlayerSeatModel seat) {
        if (lastActionSide != seat.getSide()) {
            return "";
        }
        return switch (lastActionType) {
            case RIICHI -> "立直！";
            case CHI -> "吃";
            case PON -> "碰";
            case GANG -> "杠";
            case RON -> "荣";
            case TSUMO -> "自摸";
            default -> "";
        };
    }

    /**
     * 推进庄家与局数。
     */
    private void moveDealerToNextSeat() {
        dealerSide = nextTableSide(dealerSide);
        roundNumber++;
        if (roundNumber <= 4) {
            return;
        }

        if (prevailingWind == Wind.EAST) {
            prevailingWind = Wind.SOUTH;
            roundNumber = 1;
            return;
        }

        prevailingWind = Wind.EAST;
        roundNumber = 1;
        for (MultiPlayerSeatModel seat : seats.values()) {
            seat.resetScore();
        }
        message = "半庄结束，重新开始";
    }

    /**
     * 根据庄家位置重新分配四家门风。
     */
    private void applySeatWindsForDealer() {
        assignSeatWind(dealerSide, Wind.EAST);
        assignSeatWind(nextTableSide(dealerSide), Wind.SOUTH);
        assignSeatWind(nextTableSide(nextTableSide(dealerSide)), Wind.WEST);
        assignSeatWind(nextTableSide(nextTableSide(nextTableSide(dealerSide))), Wind.NORTH);
    }

    /**
     * 更新局面文本。
     */
    private void updateRoundLabel() {
        roundLabel = prevailingWind.getDisplayName() + roundNumber + "局";
    }

    /**
     * 给指定方位设置门风。
     *
     * @param side 方位
     * @param wind 门风
     */
    private void assignSeatWind(TableSide side, Wind wind) {
        getSeat(side).setSeatWind(wind);
    }

    /**
     * 获取顺时针下一家方位。
     *
     * @param side 当前方位
     * @return 下一家方位
     */
    private TableSide nextTableSide(TableSide side) {
        return switch (side) {
            case BOTTOM -> TableSide.RIGHT;
            case RIGHT -> TableSide.TOP;
            case TOP -> TableSide.LEFT;
            case LEFT -> TableSide.BOTTOM;
        };
    }

    /**
     * 获取最近一次动作对应的方位。
     *
     * @return 最近动作方位
     */
    public TableSide getLastActionSide() {
        return lastActionSide;
    }

    /**
     * 获取最近一次动作类型。
     *
     * @return 最近动作类型
     */
    public MultiPlayerActionType getLastActionType() {
        return lastActionType;
    }

    public int getLastActionSerial() {
        return lastActionSerial;
    }

    @Override
    public String getPendingVoiceActionName() {
        return pendingVoiceActionName;
    }

    @Override
    public int getPendingVoiceActionSerial() {
        return pendingVoiceActionSerial;
    }

    @Override
    public void clearPendingVoiceAction() {
        pendingVoiceActionName = null;
        pendingVoiceActionSerial = 0;
    }

    /**
     * 判断当前是否已经半庄结束。
     *
     * @return 若半庄结束则返回 true
     */
    public boolean isMatchFinished() {
        return matchFinished;
    }

    /**
     * 判断当前是否为调试面板直接载入的牌局。
     *
     * @return 若是调试载入则返回 true
     */
    public boolean isDebugRoundLoaded() {
        return debugRoundLoaded;
    }

    /**
     * 构建最终排名。
     *
     * @return 排名后的座位状态列表
     */
    private List<PlayerSeatState> buildRankingSeats() {
        List<MultiPlayerSeatModel> sortedSeats = new ArrayList<>(seats.values());
        sortedSeats.sort((a, b) -> {
            int scoreCompare = Integer.compare(b.getScore(), a.getScore());
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            return Integer.compare(initialSeatPriority.getOrDefault(a.getSide(), 99), initialSeatPriority.getOrDefault(b.getSide(), 99));
        });

        List<PlayerSeatState> rankingSeats = new ArrayList<>();
        for (MultiPlayerSeatModel seat : sortedSeats) {
            rankingSeats.add(new PlayerSeatState(
                    seat.getSide(),
                    seat.getName(),
                    seat.isRiichiDeclared() ? "立直！" : "",
                    seat.getScore(),
                    seat.getSeatWind(),
                    seat.getConcealedTileDisplayCount(),
                    seat.createVisibleTiles(),
                    seat.getRiverTiles(),
                    seat.getOpenMelds(),
                    seat.getDrawnTile() != null,
                    seat.getRiichiTileIndex(),
                    seat.isLocalPlayer()
            ));
        }
        return rankingSeats;
    }

    /**
     * 初始化东一局座次优先级。
     */
    private void initializeInitialSeatPriority() {
        initialSeatPriority.clear();
        TableSide seat = dealerSide;
        for (int i = 0; i < 4; i++) {
            initialSeatPriority.put(seat, i);
            seat = nextTableSide(seat);
        }
    }

    /**
     * 判断当前推进是否会结束半庄。
     *
     * @return 若南四结束则返回 true
     */
    private boolean shouldEndMatch() {
        return prevailingWind == Wind.SOUTH && roundNumber == 4;
    }

    private boolean shouldTriggerBustEnd() {
        if (!bustEnabled || ruleSet.getVariant() != MahjongVariant.RIICHI) {
            return false;
        }
        for (MultiPlayerSeatModel seat : seats.values()) {
            if (seat.getScore() < 0) {
                return true;
            }
        }
        return false;
    }

    private void finishMatchByBust() {
        roundOver = true;
        matchFinished = true;
        resultLabel = "击飞结束";
        message = "有人被击飞，牌局结束";
        pendingActionState.clear();
        clearLastAction();
    }

    /**
     * 清空最近动作记录。
     */
    private void clearLastAction() {
        lastActionSide = null;
        lastActionType = MultiPlayerActionType.NONE;
        lastDiscardHandIndex = -1;
        lastDiscardWasDrawnTile = true;
        lastDiscardTile = null;
        pendingVoiceActionName = null;
        pendingVoiceActionSerial = 0;
    }

    private void updateLastAction(TableSide side, MultiPlayerActionType type) {
        lastActionSide = side;
        lastActionType = type == null ? MultiPlayerActionType.NONE : type;
        lastActionSerial++;
    }

    private void queueVoiceAction(String actionName) {
        if (actionName == null || actionName.isBlank()) {
            return;
        }
        pendingVoiceActionName = actionName;
        pendingVoiceActionSerial = lastActionSerial + 1;
    }

    private void finishExhaustiveDraw(String resultMessage) {
        TableSide nagashiWinner = resolveNagashiManganWinner();
        roundOver = true;
        matchFinished = false;
        resultLabel = "荒牌流局";
        settlementWinningTile = null;
        settlementWinnerSide = null;
        settlementResult = new RiichiSettlementResult();
        exhaustiveDrawTenpaiSides.clear();
        pendingNagashiManganWinnerSide = nagashiWinner;
        if (nagashiWinner == null) {
            for (TableSide side : List.of(TableSide.TOP, TableSide.RIGHT, TableSide.BOTTOM, TableSide.LEFT)) {
                MultiPlayerSeatModel seat = getSeat(side);
                List<Integer> tingTiles = checker.getTingTiles(
                        operator.toArrayForCheck(seat.getConcealedTiles(), null),
                        seat.getFixedMeldCount()
                );
                if (!tingTiles.isEmpty()) {
                    exhaustiveDrawTenpaiSides.add(side);
                }
            }
        }
        settlementScoreDeltas.clear();
        if (nagashiWinner == null) {
            settlementScoreDeltas.putAll(buildExhaustiveDrawScoreDeltas(exhaustiveDrawTenpaiSides));
        }
        message = resultMessage;
        pendingActionState.clear();
        clearLastAction();
    }

    private void finishNagashiMangan(TableSide winnerSide) {
        MultiPlayerSeatModel winnerSeat = getSeat(winnerSide);
        if (winnerSeat == null) {
            return;
        }
        pendingNagashiManganWinnerSide = null;
        roundOver = true;
        matchFinished = false;
        resultLabel = "流局满贯";
        settlementWinningTile = null;
        settlementWinnerSide = winnerSide;
        settlementResult = createNagashiManganSettlementResult(winnerSeat);
        exhaustiveDrawTenpaiSides.clear();
        settlementScoreDeltas.clear();
        settlementScoreDeltas.putAll(buildStandardTsumoScoreDeltas(settlementResult, winnerSide));
        message = winnerSeat.getName() + " 流局满贯";
        pendingActionState.clear();
        clearLastAction();
    }

    private TableSide resolveNagashiManganWinner() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI) {
            return null;
        }
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            MultiPlayerSeatModel seat = getSeat(side);
            if (seat == null) {
                continue;
            }
            List<Integer> discardedTiles = seat.getDiscardedTiles();
            if (discardedTiles.isEmpty()) {
                continue;
            }
            if (seat.getRiverTiles().size() != discardedTiles.size()) {
                continue;
            }
            boolean allTerminalsOrHonors = true;
            for (int tile : discardedTiles) {
                if (!isTerminalOrHonorTile(TileCatalog.normalizeForRiichi(tile))) {
                    allTerminalsOrHonors = false;
                    break;
                }
            }
            if (allTerminalsOrHonors) {
                return side;
            }
        }
        return null;
    }

    private RiichiSettlementResult createNagashiManganSettlementResult(MultiPlayerSeatModel winnerSeat) {
        RiichiSettlementResult result = new RiichiSettlementResult();
        boolean dealer = winnerSeat != null && winnerSeat.getSeatWind() == Wind.EAST;
        int ronPoints = dealer ? 12000 : 8000;
        result.setScoringItems(List.of(new ScoringItem("流局满贯", 5, false)));
        result.setHan(5);
        result.setFu(0);
        result.setPoints(ronPoints);
        result.setPointDisplay(dealer ? "4000 all" : "2000 / 4000");
        return result;
    }

    private void finishAbortiveDraw(String label, String resultMessage) {
        pendingNagashiManganWinnerSide = null;
        roundOver = true;
        matchFinished = false;
        resultLabel = label;
        settlementWinningTile = null;
        settlementWinnerSide = null;
        settlementResult = new RiichiSettlementResult();
        exhaustiveDrawTenpaiSides.clear();
        settlementScoreDeltas.clear();
        message = resultMessage;
        pendingActionState.clear();
        clearLastAction();
    }

    private boolean isAbortiveDrawResult() {
        return "九种九牌".equals(resultLabel)
                || "四杠散了".equals(resultLabel)
                || "四风连打".equals(resultLabel)
                || "四家立直".equals(resultLabel)
                || "三家和了".equals(resultLabel);
    }

    private boolean isFirstTurnWithoutCalls() {
        for (MultiPlayerSeatModel seat : seats.values()) {
            if (!seat.getOpenMelds().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean isAbortiveDrawWindowForSeat(MultiPlayerSeatModel seat) {
        if (seat == null || !isFirstTurnWithoutCalls()) {
            return false;
        }
        if (!seat.getDiscardedTiles().isEmpty()) {
            return false;
        }
        for (MultiPlayerSeatModel otherSeat : seats.values()) {
            if (otherSeat == seat) {
                continue;
            }
            if (otherSeat.getDiscardedTiles().size() > 1) {
                return false;
            }
        }
        return true;
    }

    private int countDistinctTerminalsAndHonors(List<Integer> tiles) {
        java.util.Set<Integer> distinctTiles = new java.util.HashSet<>();
        if (tiles == null) {
            return 0;
        }
        for (int tile : tiles) {
            int normalizedTile = TileCatalog.normalizeForRiichi(tile);
            if (isTerminalOrHonorTile(normalizedTile)) {
                distinctTiles.add(normalizedTile);
            }
        }
        return distinctTiles.size();
    }

    private boolean shouldTriggerSuufonRenda(int discardedTile) {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI
                || !abortiveDrawSuufonRendaEnabled
                || !isFirstTurnWithoutCalls()) {
            return false;
        }
        int normalizedTile = TileCatalog.normalizeForRiichi(discardedTile);
        if (!isWindTile(normalizedTile)) {
            return false;
        }
        for (MultiPlayerSeatModel seat : seats.values()) {
            List<Integer> discardedTiles = seat.getDiscardedTiles();
            if (discardedTiles.size() != 1) {
                return false;
            }
            if (TileCatalog.normalizeForRiichi(discardedTiles.get(0)) != normalizedTile) {
                return false;
            }
        }
        return true;
    }

    private boolean shouldTriggerSuukaikanAbortiveDraw() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || !abortiveDrawSuukaikanEnabled) {
            return false;
        }
        int totalKanCount = 0;
        int kanOwnerCount = 0;
        for (MultiPlayerSeatModel seat : seats.values()) {
            int kanCount = countKanMelds(seat);
            totalKanCount += kanCount;
            if (kanCount > 0) {
                kanOwnerCount++;
            }
        }
        return totalKanCount >= 4 && kanOwnerCount >= 2;
    }

    private boolean shouldTriggerSuuchaRiichiAbortiveDraw() {
        if (ruleSet.getVariant() != MahjongVariant.RIICHI || !abortiveDrawSuuchaRiichiEnabled) {
            return false;
        }
        for (MultiPlayerSeatModel seat : seats.values()) {
            if (!seat.isRiichiDeclared()) {
                return false;
            }
        }
        return true;
    }

    private boolean isTerminalOrHonorTile(int tile) {
        return tile >= 31 || tile % 10 == 1 || tile % 10 == 9;
    }
}
