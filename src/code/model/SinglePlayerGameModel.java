package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * GUI 版本单人麻将对局模型。
 */
public class SinglePlayerGameModel {
    private static final int ACTION_BUTTON_COUNT = 8;

    private final RuleConfig ruleConfig;
    private final RiichiHuChecker checker = new RiichiHuChecker();
    private final RiichiYakuEvaluator yakuEvaluator = new RiichiYakuEvaluator();
    private final TileOperator operator = new TileOperator();
    private final Wall wall;

    private final List<Integer> hand = new ArrayList<>();
    private final List<OpenMeld> openMelds = new ArrayList<>();
    private final List<Integer> river = new ArrayList<>();
    private final List<Boolean> riverRiichiMarkers = new ArrayList<>();

    private Integer drawnTile;
    private boolean gameOver;
    private int turnCount;
    private boolean riichiDeclared;
    private boolean hasOpenCall;
    private boolean sameTurnFuriten;
    private boolean riichiFuriten;
    private boolean abortiveDrawAvailable;
    private boolean uraDoraVisible;
    private boolean winOccurred;
    private boolean ippatsuEligible;
    private boolean doubleRiichiDeclared;
    private boolean lastDrawWasRinshan;
    private boolean autoRiichiTsumogiriPending;
    private boolean dealer = true;
    private Wind seatWind = Wind.EAST;
    private Wind prevailingWind = Wind.EAST;
    private String winMethod = "";
    private PlayerInputMode inputMode = PlayerInputMode.NORMAL;
    private String message = "";
    private RiichiSettlementResult settlementResult = new RiichiSettlementResult();

    /**
     * 使用默认立直麻将规则创建单人对局模型。
     */
    public SinglePlayerGameModel() {
        this(RuleConfig.defaultRiichi());
    }

    /**
     * 使用指定规则创建单人对局模型。
     *
     * @param ruleConfig 对局规则配置
     */
    public SinglePlayerGameModel(RuleConfig ruleConfig) {
        this.ruleConfig = ruleConfig;
        this.wall = new Wall(ruleConfig);
    }

    /**
     * 开始一局新对局。
     */
    public void startNewGame() {
        resetRoundState();

        wall.shuffle();
        operator.dealInitialHand(hand, wall);
        startNextTurn();
    }

    /**
     * 使用调试输入开始一局自定义牌局。
     *
     * @param debugHand 自定义 13 张起手牌
     * @param liveWallPrefix 自定义牌山顺序，第一张即本巡摸牌
     * @param deadWallConfig 自定义王牌山顺序
     */
    public void startDebugGame(List<Integer> debugHand, List<Integer> liveWallPrefix, List<Integer> deadWallConfig) {
        if (debugHand == null || (debugHand.size() != 13 && debugHand.size() != 14)) {
            throw new IllegalArgumentException("调试手牌必须为 13 张或 14 张");
        }

        validateRiichiTiles(debugHand);
        validateRiichiTiles(liveWallPrefix);
        validateRiichiTiles(deadWallConfig);

        resetRoundState();
        List<Integer> handTiles = new ArrayList<>(debugHand);
        if (handTiles.size() == 14) {
            drawnTile = handTiles.remove(handTiles.size() - 1);
            hand.addAll(handTiles);
        } else {
            hand.addAll(handTiles);
        }
        hand.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        wall.setupDebugWall(
                debugHand,
                liveWallPrefix == null ? List.of() : liveWallPrefix,
                deadWallConfig == null ? List.of() : deadWallConfig
        );
        message = "已载入调试牌局";
        if (drawnTile == null) {
            startNextTurn();
        } else {
            turnCount = 1;
            inputMode = PlayerInputMode.NORMAL;
        }
    }

    /**
     * 获取当前手牌。
     *
     * @return 闭手牌列表
     */
    public List<Integer> getHand() {
        return new ArrayList<>(hand);
    }

    /**
     * 获取当前摸牌。
     *
     * @return 当前摸牌
     */
    public Integer getDrawnTile() {
        return drawnTile;
    }

    /**
     * 获取副露区。
     *
     * @return 副露列表
     */
    public List<OpenMeld> getOpenMelds() {
        return new ArrayList<>(openMelds);
    }

    /**
     * 获取牌河。
     *
     * @return 牌河列表
     */
    public List<Integer> getRiver() {
        return new ArrayList<>(river);
    }

    /**
     * 获取牌河中各张牌是否为立直横牌的标记。
     *
     * @return 与牌河顺序对应的横牌标记列表
     */
    public List<Boolean> getRiverRiichiMarkers() {
        return new ArrayList<>(riverRiichiMarkers);
    }

    /**
     * 获取牌墙。
     *
     * @return 当前牌墙
     */
    public Wall getWall() {
        return wall;
    }

    /**
     * 获取巡目。
     *
     * @return 当前巡目
     */
    public int getTurnCount() {
        return turnCount;
    }

    /**
     * 获取当前门风。
     *
     * @return 当前门风
     */
    public Wind getSeatWind() {
        return seatWind;
    }

    /**
     * 获取当前场风。
     *
     * @return 当前场风
     */
    public Wind getPrevailingWind() {
        return prevailingWind;
    }

    /**
     * 设置当前门风。
     *
     * @param seatWind 要设置的门风
     */
    public void setSeatWind(Wind seatWind) {
        this.seatWind = seatWind == null ? Wind.EAST : seatWind;
        this.dealer = this.seatWind == Wind.EAST;
    }

    /**
     * 设置当前场风。
     *
     * @param prevailingWind 要设置的场风
     */
    public void setPrevailingWind(Wind prevailingWind) {
        this.prevailingWind = prevailingWind == null ? Wind.EAST : prevailingWind;
    }

    /**
     * 获取当前规则配置。
     *
     * @return 当前规则配置
     */
    public RuleConfig getRuleConfig() {
        return ruleConfig;
    }

    /**
     * 获取当前提示信息。
     *
     * @return 提示文本
     */
    public String getMessage() {
        return message;
    }

    /**
     * 获取当前输入模式。
     *
     * @return 输入模式
     */
    public PlayerInputMode getInputMode() {
        return inputMode;
    }

    /**
     * 判断当前是否正在等待立直后的自动模切动画。
     *
     * @return 若正在等待自动模切则返回 true
     */
    public boolean isAutoRiichiTsumogiriPending() {
        return autoRiichiTsumogiriPending;
    }

    /**
     * 判断对局是否结束。
     *
     * @return 若对局结束则返回 true
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * 判断某个操作按钮当前是否显示。
     *
     * @param action 操作类型
     * @return 若应显示则返回 true
     */
    public boolean isActionVisible(GameAction action) {
        if (gameOver) {
            return false;
        }

        if (autoRiichiTsumogiriPending) {
            return false;
        }

        if (inputMode != PlayerInputMode.NORMAL) {
            return action == GameAction.SKIP;
        }

        return switch (action) {
            case SKIP -> canSkipSpecialAction();
            case GANG -> canGang();
            case RIICHI -> canDeclareRiichi();
            case TSUMO -> canTsumo();
            case ABORTIVE_DRAW -> canAbortiveDraw();
            default -> false;
        };
    }

    /**
     * 执行一个按钮操作。
     *
     * @param action 操作类型
     */
    public void performAction(GameAction action) {
        if (gameOver) {
            return;
        }

        if (inputMode != PlayerInputMode.NORMAL) {
            if (action == GameAction.SKIP) {
                inputMode = PlayerInputMode.NORMAL;
                message = "已取消当前选择";
            }
            return;
        }

        switch (action) {
            case SKIP -> skipSpecialAction();
            case GANG -> beginGangSelection();
            case RIICHI -> beginRiichiSelection();
            case TSUMO -> performTsumo();
            case ABORTIVE_DRAW -> performAbortiveDraw();
            default -> message = "当前 GUI 版本尚未接入该操作";
        }
    }

    /**
     * 判断当前是否处于可和牌状态。
     *
     * @return 若当前可自摸则返回 true
     */
    public boolean isWinningMoment() {
        return canTsumo();
    }

    /**
     * 获取打出指定闭手牌后的听牌列表。
     *
     * @param index 手牌下标
     * @return 对应的听牌列表
     */
    public List<Integer> getTingTilesAfterDiscardFromHand(int index) {
        if (gameOver || drawnTile == null || index < 0 || index >= hand.size()) {
            return List.of();
        }

        List<Integer> simulatedHand = new ArrayList<>(hand);
        simulatedHand.remove(index);
        simulatedHand.add(drawnTile);
        return checker.getTingTiles(operator.toArrayForCheck(simulatedHand, null), fixedMeldCount());
    }

    /**
     * 获取模切当前摸牌后的听牌列表。
     *
     * @return 对应的听牌列表
     */
    public List<Integer> getTingTilesAfterDiscardDrawnTile() {
        if (gameOver || drawnTile == null) {
            return List.of();
        }
        return checker.getTingTiles(operator.toArrayForCheck(hand, null), fixedMeldCount());
    }

    /**
     * 获取某张牌在当前可见信息中的余张数。
     *
     * @param tile 要统计的牌值
     * @return 仅按当前可见区域推算的余张数
     */
    public int getVisibleRemainingCount(int tile) {
        int target = TileCatalog.normalizeForRiichi(tile);
        int visibleCount = countVisibleTile(target, hand);

        if (drawnTile != null && TileCatalog.normalizeForRiichi(drawnTile) == target) {
            visibleCount++;
        }

        visibleCount += countVisibleTile(target, river);

        for (OpenMeld meld : openMelds) {
            visibleCount += countVisibleTile(target, meld.getTiles());
        }

        visibleCount += countVisibleTile(target, wall.getVisibleDoraIndicators());
        if (uraDoraVisible) {
            visibleCount += countVisibleTile(target, wall.getVisibleUraIndicators());
        }

        return Math.max(0, 4 - visibleCount);
    }

    /**
     * 判断打出指定闭手牌后的听牌是否为振听。
     *
     * @param index 手牌下标
     * @return 若结果为振听则返回 true
     */
    public boolean isPreviewFuritenAfterDiscardFromHand(int index) {
        return isPreviewFuriten(getTingTilesAfterDiscardFromHand(index));
    }

    /**
     * 判断模切当前摸牌后的听牌是否为振听。
     *
     * @return 若结果为振听则返回 true
     */
    public boolean isPreviewFuritenAfterDiscardDrawnTile() {
        return isPreviewFuriten(getTingTilesAfterDiscardDrawnTile());
    }

    /**
     * 获取当前手牌状态下的听牌列表。
     *
     * @return 当前已确定的听牌列表
     */
    public List<Integer> getCurrentTingTiles() {
        return checker.getTingTiles(operator.toArrayForCheck(hand, null), fixedMeldCount());
    }

    /**
     * 判断当前手牌状态下的听牌是否为振听。
     *
     * @return 若当前听牌为振听则返回 true
     */
    public boolean isCurrentTingFuriten() {
        return isPreviewFuriten(getCurrentTingTiles());
    }

    /**
     * 处理点击闭手中的牌。
     *
     * @param index 牌在闭手中的下标
     */
    public void onHandTileClicked(int index) {
        if (gameOver || index < 0 || index >= hand.size()) {
            return;
        }
        if (autoRiichiTsumogiriPending) {
            return;
        }

        switch (inputMode) {
            case RIICHI_SELECT -> performRiichiDiscard(index);
            case GANG_SELECT -> selectGangByTile(hand.get(index));
            case NORMAL -> {
                if (riichiDeclared) {
                    message = "立直后只能打出摸牌";
                    return;
                }
                if (canTsumo()) {
                    markSkippedWinningChance();
                }
                int discarded = operator.discardFromHand(hand, index, drawnTile);
                addRiverTile(discarded, false);
                drawnTile = null;
                message = "打出：" + TilePrinter.toString(discarded);
                finishDiscardAndAdvance();
            }
        }
    }

    /**
     * 处理点击当前摸牌。
     */
    public void onDrawnTileClicked() {
        if (gameOver || drawnTile == null) {
            return;
        }
        if (autoRiichiTsumogiriPending) {
            return;
        }

        switch (inputMode) {
            case RIICHI_SELECT -> performRiichiDiscardAsTsumogiri();
            case GANG_SELECT -> selectGangByTile(drawnTile);
            case NORMAL -> {
                if (canTsumo()) {
                    markSkippedWinningChance();
                }
                int discarded = operator.tsumogiri(drawnTile);
                addRiverTile(discarded, false);
                drawnTile = null;
                message = (riichiDeclared ? "立直后模切：" : "模切：") + TilePrinter.toString(discarded);
                finishDiscardAndAdvance();
            }
        }
    }

    /**
     * 判断某张闭手牌当前是否可点击。
     *
     * @param index 牌下标
     * @return 若可点击则返回 true
     */
    public boolean isHandTileSelectable(int index) {
        if (gameOver || index < 0 || index >= hand.size()) {
            return false;
        }
        if (autoRiichiTsumogiriPending) {
            return false;
        }

        return switch (inputMode) {
            case NORMAL -> !riichiDeclared;
            case RIICHI_SELECT -> getRiichiDiscardOptions().contains("r" + index);
            case GANG_SELECT -> getGangCandidateTiles().contains(TileCatalog.normalizeForRiichi(hand.get(index)));
        };
    }

    /**
     * 判断摸牌当前是否可点击。
     *
     * @return 若可点击则返回 true
     */
    public boolean isDrawnTileSelectable() {
        if (gameOver || drawnTile == null) {
            return false;
        }
        if (autoRiichiTsumogiriPending) {
            return false;
        }

        return switch (inputMode) {
            case NORMAL -> true;
            case RIICHI_SELECT -> getRiichiDiscardOptions().contains("rm");
            case GANG_SELECT -> getGangCandidateTiles().contains(TileCatalog.normalizeForRiichi(drawnTile));
        };
    }

    /**
     * 获取当前是否处于振听。
     *
     * @return 若振听则返回 true
     */
    public boolean isFuriten() {
        return getFuritenStatus() != FuritenStatus.NONE;
    }

    /**
     * 判断当前是否应显示里宝牌。
     *
     * @return 若当前应翻开里宝牌则返回 true
     */
    public boolean isUraDoraVisible() {
        return uraDoraVisible;
    }

    /**
     * 判断当前是否需要显示和牌结算。
     *
     * @return 若当前为和牌结算状态则返回 true
     */
    public boolean isWinOccurred() {
        return winOccurred;
    }

    /**
     * 获取和牌方式。
     *
     * @return 和牌方式文本
     */
    public String getWinMethod() {
        return winMethod;
    }

    /**
     * 获取结算时的闭手牌。
     *
     * @return 闭手牌列表
     */
    public List<Integer> getSettlementHand() {
        return new ArrayList<>(hand);
    }

    /**
     * 获取结算时的和张。
     *
     * @return 和张；若无则返回 null
     */
    public Integer getWinningTile() {
        return drawnTile;
    }

    /**
     * 获取当前结算结果。
     *
     * @return 结算结果
     */
    public RiichiSettlementResult getSettlementResult() {
        return settlementResult;
    }

    /**
     * 判断当前和牌是否属于天和或地和。
     *
     * @return 若为第一巡无副露自摸和牌则返回 true
     */
    public boolean isFirstTurnBlessingWin() {
        return winOccurred && turnCount == 1 && river.isEmpty() && openMelds.isEmpty();
    }

    /**
     * 获取操作区按钮总数。
     *
     * @return 固定按钮数量
     */
    public int getActionButtonCount() {
        return ACTION_BUTTON_COUNT;
    }

    /**
     * 开始下一巡并摸牌。
     */
    private void startNextTurn() {
        if (wall.isEmpty()) {
            gameOver = true;
            drawnTile = null;
            message = "荒牌流局！";
            return;
        }

        sameTurnFuriten = false;
        lastDrawWasRinshan = false;
        autoRiichiTsumogiriPending = false;
        drawnTile = operator.drawTile(wall);
        turnCount++;
        inputMode = PlayerInputMode.NORMAL;

        if (!riichiDeclared) {
            message = "";
            return;
        }

        if (canTsumo()) {
            message = "立直后摸到和牌张";
            return;
        }

        if (canGang()) {
            message = "立直后可选择暗杠或模切";
            return;
        }

        autoRiichiTsumogiriPending = true;
        message = "立直后摸牌";
    }

    /**
     * 在出牌后推进到下一巡。
     */
    private void finishDiscardAndAdvance() {
        validateStateAfterDiscard();
        autoRiichiTsumogiriPending = false;
        if (wall.isEmpty()) {
            gameOver = true;
            message = "荒牌流局！";
            return;
        }
        abortiveDrawAvailable = false;
        startNextTurn();
    }

    /**
     * 判断当前是否可自摸。
     *
     * @return 若可自摸则返回 true
     */
    private boolean canTsumo() {
        if (drawnTile == null) {
            return false;
        }
        return checker.checkHu(operator.toArrayForCheck(hand, drawnTile), fixedMeldCount()).isCanHu();
    }

    /**
     * 判断当前是否可暗杠。
     *
     * @return 若可暗杠则返回 true
     */
    private boolean canGang() {
        return drawnTile != null && !getGangCandidateTiles().isEmpty();
    }

    /**
     * 判断当前是否可立直。
     *
     * @return 若可立直则返回 true
     */
    private boolean canDeclareRiichi() {
        return !riichiDeclared && !hasOpenCall && drawnTile != null && !getRiichiDiscardOptions().isEmpty();
    }

    /**
     * 判断当前是否应显示跳过按钮。
     *
     * @return 若跳过可用则返回 true
     */
    private boolean canSkipSpecialAction() {
        return canTsumo() || canGang() || canDeclareRiichi() || canAbortiveDraw();
    }

    /**
     * 判断当前是否可进行九种九牌流局。
     *
     * @return 若满足九种九牌流局条件则返回 true
     */
    private boolean canAbortiveDraw() {
        if (!abortiveDrawAvailable || drawnTile == null || turnCount != 1) {
            return false;
        }

        List<Integer> fullHand = new ArrayList<>(hand);
        fullHand.add(drawnTile);
        List<Integer> distinctTerminalsAndHonors = new ArrayList<>();

        for (int tile : fullHand) {
            if (!TileCatalog.isTerminalOrHonor(tile)) {
                continue;
            }

            int normalized = TileCatalog.normalizeForRiichi(tile);
            if (!distinctTerminalsAndHonors.contains(normalized)) {
                distinctTerminalsAndHonors.add(normalized);
            }
        }

        return distinctTerminalsAndHonors.size() >= 9;
    }

    /**
     * 获取当前可立直的打牌方式。
     *
     * @return 可立直输入列表
     */
    private List<String> getRiichiDiscardOptions() {
        List<String> options = new ArrayList<>();

        if (drawnTile == null) {
            return options;
        }

        for (int i = 0; i < hand.size(); i++) {
            List<Integer> simulatedHand = new ArrayList<>(hand);
            simulatedHand.remove(i);
            simulatedHand.add(drawnTile);
            if (!checker.getTingTiles(operator.toArrayForCheck(simulatedHand, null), fixedMeldCount()).isEmpty()) {
                options.add("r" + i);
            }
        }

        if (!checker.getTingTiles(operator.toArrayForCheck(hand, null), fixedMeldCount()).isEmpty()) {
            options.add("rm");
        }

        return options;
    }

    /**
     * 获取当前可暗杠的归一化牌值集合。
     *
     * @return 可暗杠牌值列表
     */
    private List<Integer> getGangCandidateTiles() {
        List<Integer> candidates = operator.getAnGangCandidates(hand, drawnTile);
        if (!riichiDeclared) {
            return candidates;
        }

        List<Integer> validCandidates = new ArrayList<>();
        for (int candidate : candidates) {
            if (canRiichiAnGang(candidate)) {
                validCandidates.add(candidate);
            }
        }
        return validCandidates;
    }

    /**
     * 判断立直后某个暗杠候选是否保持原有听口不变。
     *
     * @param gangTile 要暗杠的归一化牌值
     * @return 若暗杠前后听牌集合一致则返回 true
     */
    private boolean canRiichiAnGang(int gangTile) {
        Set<Integer> currentWaits = new HashSet<>(
                checker.getTingTiles(operator.toArrayForCheck(hand, null), fixedMeldCount())
        );

        if (currentWaits.isEmpty()) {
            return false;
        }

        List<Integer> simulatedClosedHand = new ArrayList<>(hand);
        simulatedClosedHand.add(drawnTile);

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

        Set<Integer> waitsAfterGang = new HashSet<>(
                checker.getTingTiles(operator.toArrayForCheck(simulatedClosedHand, null), fixedMeldCount() + 1)
        );
        return currentWaits.equals(waitsAfterGang);
    }

    /**
     * 进入立直选牌模式。
     */
    private void beginRiichiSelection() {
        if (!canDeclareRiichi()) {
            message = "当前不能立直";
            return;
        }
        abortiveDrawAvailable = false;
        doubleRiichiDeclared = turnCount == 1 && river.isEmpty();
        inputMode = PlayerInputMode.RIICHI_SELECT;
        message = "请选择立直后要打出的牌";
    }

    /**
     * 进入暗杠选牌模式。
     */
    private void beginGangSelection() {
        if (!canGang()) {
            message = "当前不能杠";
            return;
        }

        abortiveDrawAvailable = false;
        ippatsuEligible = false;

        if (getGangCandidateTiles().size() == 1) {
            performGang(getGangCandidateTiles().get(0));
            return;
        }

        inputMode = PlayerInputMode.GANG_SELECT;
        message = "请选择要暗杠的牌";
    }

    /**
     * 执行自摸。
     */
    private void performTsumo() {
        if (!canTsumo()) {
            message = "当前不能自摸";
            return;
        }
        abortiveDrawAvailable = false;
        uraDoraVisible = riichiDeclared;
        settlementResult = yakuEvaluator.evaluate(
                hand,
                drawnTile,
                openMelds,
                wall,
                riichiDeclared,
                doubleRiichiDeclared,
                ippatsuEligible,
                true,
                uraDoraVisible,
                lastDrawWasRinshan,
                wall.getRemainingCount() == 0 && !lastDrawWasRinshan,
                isDealer(),
                isFirstTurnSelfDrawWin(),
                seatWind,
                prevailingWind
        );
        winOccurred = true;
        winMethod = "自摸";
        gameOver = true;
        message = "自摸和牌";
    }

    /**
     * 跳过当前特殊操作。
     */
    private void skipSpecialAction() {
        if (canTsumo()) {
            markSkippedWinningChance();
            if (riichiDeclared && drawnTile != null) {
                int discarded = operator.tsumogiri(drawnTile);
                addRiverTile(discarded, false);
                drawnTile = null;
                message = "立直后跳过自摸并模切：" + TilePrinter.toString(discarded);
                finishDiscardAndAdvance();
                return;
            }
        }
        message = "已跳过特殊操作";
    }

    /**
     * 执行九种九牌流局，并直接开始新的一局。
     */
    private void performAbortiveDraw() {
        if (!canAbortiveDraw()) {
            message = "当前不能九种九牌流局";
            return;
        }

        message = "九种九牌流局，重新开局";
        startNewGame();
    }

    /**
     * 以闭手牌下标执行立直打牌。
     *
     * @param index 要打出的牌下标
     */
    private void performRiichiDiscard(int index) {
        String option = "r" + index;
        if (!getRiichiDiscardOptions().contains(option)) {
            message = "这张牌不能用于立直";
            return;
        }

        int discarded = operator.discardFromHand(hand, index, drawnTile);
        abortiveDrawAvailable = false;
        riichiDeclared = true;
        ippatsuEligible = true;
        addRiverTile(discarded, true);
        drawnTile = null;
        inputMode = PlayerInputMode.NORMAL;
        message = "立直并打出：" + TilePrinter.toString(discarded);
        finishDiscardAndAdvance();
    }

    /**
     * 以模切方式执行立直打牌。
     */
    private void performRiichiDiscardAsTsumogiri() {
        if (!getRiichiDiscardOptions().contains("rm")) {
            message = "当前不能模切立直";
            return;
        }

        int discarded = operator.tsumogiri(drawnTile);
        abortiveDrawAvailable = false;
        riichiDeclared = true;
        ippatsuEligible = true;
        addRiverTile(discarded, true);
        drawnTile = null;
        inputMode = PlayerInputMode.NORMAL;
        message = "立直并模切：" + TilePrinter.toString(discarded);
        finishDiscardAndAdvance();
    }

    /**
     * 根据选中的牌执行暗杠。
     *
     * @param tile 选中的牌值
     */
    private void selectGangByTile(int tile) {
        int normalized = TileCatalog.normalizeForRiichi(tile);
        if (!getGangCandidateTiles().contains(normalized)) {
            message = "这张牌不能暗杠";
            return;
        }
        performGang(normalized);
    }

    /**
     * 执行暗杠并进行岭上摸牌。
     *
     * @param gangTile 要暗杠的归一化牌值
     */
    private void performGang(int gangTile) {
        abortiveDrawAvailable = false;
        operator.performAnGang(hand, drawnTile, gangTile, openMelds);
        drawnTile = null;
        inputMode = PlayerInputMode.NORMAL;

        if (wall.getRemainingRinshanCount() == 0) {
            gameOver = true;
            message = "荒牌流局";
            return;
        }

        wall.revealKanDora();
        drawnTile = wall.drawRinshanTile();
        lastDrawWasRinshan = true;

        if (riichiDeclared) {
            if (canTsumo()) {
                message = "立直后岭上摸到和牌张";
                return;
            }
            if (canGang()) {
                message = "立直后岭上牌可继续暗杠或模切";
                return;
            }
            autoRiichiTsumogiriPending = true;
            message = "立直后岭上摸牌";
            return;
        }

        message = "暗杠后补摸岭上牌";
    }

    /**
     * 获取固定面子数。
     *
     * @return 当前固定面子数量
     */
    private int fixedMeldCount() {
        return openMelds.size();
    }

    /**
     * 执行立直后的自动模切。
     */
    public void performAutoRiichiTsumogiri() {
        if (!autoRiichiTsumogiriPending || drawnTile == null || !riichiDeclared || canTsumo()) {
            return;
        }

        int discarded = operator.tsumogiri(drawnTile);
        addRiverTile(discarded, false);
        drawnTile = null;
        ippatsuEligible = false;
        message = "立直后自动模切：" + TilePrinter.toString(discarded);
        finishDiscardAndAdvance();
    }

    /**
     * 计算当前闭手理论张数。
     *
     * @return 闭手理论张数
     */
    private int expectedClosedHandSize() {
        return 13 - 3 * fixedMeldCount();
    }

    /**
     * 在打牌后校验状态。
     */
    private void validateStateAfterDiscard() {
        if (hand.size() != expectedClosedHandSize()) {
            throw new IllegalStateException("打牌后牌数不正确");
        }
        if (drawnTile != null) {
            throw new IllegalStateException("打牌后 drawnTile 应为空");
        }
    }

    /**
     * 在错过和牌机会后更新振听状态。
     */
    private void markSkippedWinningChance() {
        ippatsuEligible = false;
        if (riichiDeclared) {
            riichiFuriten = true;
        } else {
            sameTurnFuriten = true;
        }
    }

    /**
     * 获取当前振听状态。
     *
     * @return 当前振听状态
     */
    private FuritenStatus getFuritenStatus() {
        if (riichiFuriten) {
            return FuritenStatus.RIICHI;
        }
        if (sameTurnFuriten) {
            return FuritenStatus.SAME_TURN;
        }
        if (isDiscardFuriten()) {
            return FuritenStatus.DISCARD;
        }
        return FuritenStatus.NONE;
    }

    /**
     * 判断是否处于舍张振听。
     *
     * @return 若是舍张振听则返回 true
     */
    private boolean isDiscardFuriten() {
        List<Integer> tingTiles = checker.getTingTiles(operator.toArrayForCheck(hand, null), fixedMeldCount());
        return containsDiscardedWait(tingTiles);
    }

    /**
     * 判断给定听牌列表是否会形成振听。
     *
     * @param tingTiles 听牌列表
     * @return 若会形成振听则返回 true
     */
    private boolean isPreviewFuriten(List<Integer> tingTiles) {
        if (tingTiles.isEmpty()) {
            return false;
        }
        if (riichiFuriten || sameTurnFuriten) {
            return true;
        }
        return containsDiscardedWait(tingTiles);
    }

    /**
     * 判断听牌列表中是否包含自己已打出过的牌。
     *
     * @param tingTiles 听牌列表
     * @return 若存在舍张振听则返回 true
     */
    private boolean containsDiscardedWait(List<Integer> tingTiles) {
        for (int tingTile : tingTiles) {
            int normalizedTingTile = TileCatalog.normalizeForRiichi(tingTile);
            for (int discardedTile : river) {
                if (TileCatalog.normalizeForRiichi(discardedTile) == normalizedTingTile) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 统计某个归一化牌值在给定列表中的可见张数。
     *
     * @param normalizedTile 归一化后的目标牌
     * @param tiles 要统计的牌列表
     * @return 可见张数
     */
    private int countVisibleTile(int normalizedTile, List<Integer> tiles) {
        int count = 0;
        for (int tile : tiles) {
            if (TileCatalog.normalizeForRiichi(tile) == normalizedTile) {
                count++;
            }
        }
        return count;
    }

    /**
     * 判断当前自摸是否属于第一巡无副露和牌。
     *
     * @return 若为第一巡自摸和牌则返回 true
     */
    private boolean isFirstTurnSelfDrawWin() {
        return turnCount == 1 && river.isEmpty() && openMelds.isEmpty();
    }

    /**
     * 判断当前玩家是否为庄家。
     *
     * @return 若当前门风为东则返回 true
     */
    private boolean isDealer() {
        return seatWind == Wind.EAST;
    }

    /**
     * 向牌河追加一张牌，并记录是否为立直横牌。
     *
     * @param tile 牌值
     * @param riichiMarker 是否为立直横牌
     */
    private void addRiverTile(int tile, boolean riichiMarker) {
        river.add(tile);
        riverRiichiMarkers.add(riichiMarker);
    }

    /**
     * 重置一局对局中的运行状态。
     */
    private void resetRoundState() {
        hand.clear();
        openMelds.clear();
        river.clear();
        riverRiichiMarkers.clear();
        drawnTile = null;
        gameOver = false;
        turnCount = 0;
        riichiDeclared = false;
        hasOpenCall = false;
        sameTurnFuriten = false;
        riichiFuriten = false;
        abortiveDrawAvailable = true;
        uraDoraVisible = false;
        winOccurred = false;
        ippatsuEligible = false;
        doubleRiichiDeclared = false;
        lastDrawWasRinshan = false;
        autoRiichiTsumogiriPending = false;
        winMethod = "";
        inputMode = PlayerInputMode.NORMAL;
        message = "对局开始";
        settlementResult = new RiichiSettlementResult();
        dealer = seatWind == Wind.EAST;
    }

    /**
     * 校验调试输入中的牌是否适用于当前规则。
     *
     * @param tiles 待校验的牌
     */
    private void validateRiichiTiles(List<Integer> tiles) {
        if (tiles == null) {
            return;
        }
        for (int tile : tiles) {
            if (!TileCatalog.isTileAllowedByConfig(tile, ruleConfig) || !TileCatalog.isRiichiTile(tile)) {
                throw new IllegalArgumentException("调试模式当前规则不支持该牌张: " + TilePrinter.toString(tile));
            }
        }
    }
}
