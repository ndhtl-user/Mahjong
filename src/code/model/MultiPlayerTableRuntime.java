package model;

import java.util.List;
import java.util.Map;

/**
 * 多人牌桌运行时接口。
 * <p>
 * 视图层只依赖这组最小能力，后续切换到真正联机实现时可以直接复用。
 */
public interface MultiPlayerTableRuntime {
    MultiPlayerTableState createTableStateSnapshot();

    boolean isShowcaseModeEnabled();

    boolean isBustEnabled();

    void toggleBustEnabled();

    boolean isRiichiKanHandShapeRuleEnabled();

    void toggleRiichiKanHandShapeRuleEnabled();

    boolean isRiichiKanWaitShapeRuleEnabled();

    void toggleRiichiKanWaitShapeRuleEnabled();

    boolean isRiichiKanSokanRuleEnabled();

    void toggleRiichiKanSokanRuleEnabled();

    boolean isAbortiveDrawKyuushuukyuuhaiEnabled();

    void toggleAbortiveDrawKyuushuukyuuhaiEnabled();

    boolean isAbortiveDrawSuufonRendaEnabled();

    void toggleAbortiveDrawSuufonRendaEnabled();

    boolean isAbortiveDrawSuukaikanEnabled();

    void toggleAbortiveDrawSuukaikanEnabled();

    boolean isAbortiveDrawSuuchaRiichiEnabled();

    void toggleAbortiveDrawSuuchaRiichiEnabled();

    boolean isAbortiveDrawSanchahouEnabled();

    void toggleAbortiveDrawSanchahouEnabled();

    boolean isRiichiStickVisible(TableSide side);

    boolean isLocalTurn();

    boolean hasPendingActionWindow();

    boolean isActionVisible(GameAction action);

    List<List<Integer>> getPendingChiPatterns();

    void performAction(GameAction action);

    void performPendingChi(List<Integer> normalizedSequence);

    void onLocalHandTileClicked(int handIndex);

    void onLocalDrawnTileClicked();

    boolean isLocalRiichiDiscardOption(int handIndex, boolean drawnTile);

    boolean isLocalPseudoRiichiArmed();

    boolean isLocalPendingDiscardAfterCall();

    boolean hasPendingLocalDraw();

    void performPendingLocalDraw();

    boolean shouldAutoLocalRiichiTsumogiri();

    void performAutoLocalRiichiTsumogiri();

    boolean hasPendingAiTurn();

    boolean isPendingAiReadyToDiscard();

    void performPendingAiDraw();

    void performPendingAiDiscard();

    boolean isManualOpponentDiscardAvailable(TableSide side);

    void onOpponentHandClicked(TableSide side);

    void onOpponentHandTileClicked(TableSide side, int handIndex, boolean drawnTile);

    boolean seatHasDrawnTile(TableSide side);

    List<Integer> getLocalCurrentTingTiles();

    boolean isLocalCurrentTingFuriten();

    boolean doesLocalCurrentTingTileHaveYaku(int tile);

    boolean isLocalCurrentTingTileFuriten(int tile);

    int getLocalVisibleRemainingCount(int tile);

    List<Integer> getLocalTingTilesAfterDiscardFromHand(int handIndex);

    List<Integer> getLocalTingTilesAfterDiscardDrawnTile();

    boolean isPreviewFuritenAfterDiscardFromHand(int handIndex);

    boolean isPreviewFuritenAfterDiscardDrawnTile();

    boolean doesPreviewTingTileHaveYakuAfterDiscardFromHand(int handIndex, int tile);

    boolean doesPreviewTingTileHaveYakuAfterDiscardDrawnTile(int tile);

    boolean isPreviewTingTileFuritenAfterDiscardFromHand(int handIndex, int tile);

    boolean isPreviewTingTileFuritenAfterDiscardDrawnTile(int tile);

    void startDebugGame(Map<TableSide, List<Integer>> debugHands, List<Integer> liveWallPrefix, List<Integer> deadWallConfig);

    MultiPlayerWallDebugState createWallDebugSnapshot();

    void debugSimulateOpponentMeld(TableSide side);

    void debugSimulateOpponentRiichi(TableSide side);

    void finalizeSettlement();

    void advanceRoundFlow();

    TableSide getCurrentTurnSide();

    TableSide getActionPromptSide();

    TableSide getLastActionSide();

    MultiPlayerActionType getLastActionType();

    int getLastActionSerial();

    String getPendingVoiceActionName();

    int getPendingVoiceActionSerial();

    void clearPendingVoiceAction();

    int getLastDiscardHandIndex();

    boolean wasLastDiscardDrawnTile();

    Integer getLastDiscardTile();

    boolean isDebugRoundLoaded();
}
