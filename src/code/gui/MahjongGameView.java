package gui;

import config.*;
import debug.*;
import model.*;
import tile.*;
import win.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 单人麻将 GUI 对局视图。
 */
public class MahjongGameView extends StackPane {
    private static final double TILE_WIDTH = 52;
    private static final double TILE_HEIGHT = 78;
    private static final double SMALL_TILE_WIDTH = 42;
    private static final double SMALL_TILE_HEIGHT = 63;
    private static final double PREVIEW_TILE_WIDTH = 34;
    private static final double PREVIEW_TILE_HEIGHT = 51;

    private final SinglePlayerGameModel model;
    private final TileImageRepository imageRepository;
    private final Runnable onBackToMenu;
    private final DebugSetupDialog debugSetupDialog = new DebugSetupDialog();

    private final HBox doraBox = new HBox(8);
    private final HBox uraDoraBox = new HBox(8);
    private final VBox doraPanel = new VBox();
    private final Label turnInfoLabel = new Label();
    private final Label windInfoLabel = new Label();
    private final Label messageLabel = new Label();
    private final Label furitenLabel = new Label("振听");
    private final Button tingInfoButton = new Button("!");
    private final HBox tingPreviewBox = new HBox(6);
    private final HBox tingPreviewWrapper = new HBox();
    private final HBox riverBlocksBox = new HBox(0);
    private final FlowPane actionPane = new FlowPane();
    private final Map<GameAction, Button> actionButtons = new EnumMap<>(GameAction.class);
    private final HBox handArea = new HBox(24);
    private final HBox handTilesBox = new HBox(0);
    private final HBox openMeldsBox = new HBox(14);
    private final StackPane settlementOverlay = new StackPane();
    private final Region settlementDimmer = new Region();
    private final VBox settlementPanel = new VBox(18);
    private final HBox settlementHandBox = new HBox(0);
    private final HBox settlementOpenMeldsBox = new HBox(14);
    private final HBox settlementWinningTileBox = new HBox(0);
    private final HBox settlementDoraBox = new HBox(8);
    private final HBox settlementUraDoraBox = new HBox(8);
    private final FlowPane settlementYakuPane = new FlowPane();
    private final Label settlementMethodBadge = new Label();
    private final Label settlementHanValueLabel = new Label("0");
    private final Label settlementFuValueLabel = new Label("0");
    private final Label settlementPointValueLabel = new Label("0");
    private final Label settlementLimitLabel = new Label();
    private final Button settlementPeekButton = new Button("👁");
    private PauseTransition autoRiichiTsumogiriAnimation;
    private PauseTransition tingInfoHoldTransition;

    /**
     * 创建单人麻将桌面视图。
     *
     * @param model 对局模型
     * @param imageRepository 图片资源仓库
     * @param onBackToMenu 返回主菜单回调
     */
    public MahjongGameView(SinglePlayerGameModel model, TileImageRepository imageRepository, Runnable onBackToMenu) {
        this.model = model;
        this.imageRepository = imageRepository;
        this.onBackToMenu = onBackToMenu;

        setStyle("-fx-background-color: #efe2c6;");
        setPadding(new Insets(18));

        buildLayout();
        installFocusSafety();
        refresh();
    }

    /**
     * 刷新整个桌面。
     */
    public void refresh() {
        refreshTopInfo();
        refreshRiver();
        refreshActions();
        refreshHandArea();
        refreshMessage();
        refreshSettlementOverlay();
        syncAutoRiichiTsumogiriAnimation();
    }

    /**
     * 构建桌面布局。
     */
    private void buildLayout() {
        VBox root = new VBox();
        root.setFillWidth(true);

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.TOP_LEFT);
        topBar.setMinHeight(120);

        doraPanel.setAlignment(Pos.TOP_LEFT);
        doraPanel.setPadding(new Insets(8));
        doraPanel.setStyle("-fx-background-color: rgba(255,248,235,0.72); -fx-border-color: #8d6b3f; "
                + "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        doraPanel.getChildren().add(doraBox);

        VBox topLeft = new VBox(8, doraPanel);
        topLeft.setAlignment(Pos.TOP_LEFT);
        topLeft.setPrefWidth(320);

        VBox topCenter = new VBox(6, windInfoLabel, turnInfoLabel, messageLabel);
        topCenter.setAlignment(Pos.TOP_CENTER);
        topCenter.setPrefWidth(640);

        Region topRightSpacer = new Region();
        topRightSpacer.setPrefWidth(320);

        topBar.getChildren().addAll(topLeft, topCenter, topRightSpacer);

        StackPane centerArea = new StackPane(riverBlocksBox);
        centerArea.setPrefHeight(400);
        StackPane.setAlignment(riverBlocksBox, Pos.CENTER);

        AnchorPane bottomArea = new AnchorPane();
        bottomArea.setPrefHeight(250);

        setupActionPane();
        AnchorPane.setRightAnchor(actionPane, 36.0);
        AnchorPane.setBottomAnchor(actionPane, 118.0);

        furitenLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        furitenLabel.setStyle("-fx-text-fill: #b43c2f;");
        furitenLabel.setVisible(false);
        furitenLabel.setManaged(false);

        tingInfoButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        tingInfoButton.setPrefSize(28, 28);
        tingInfoButton.setVisible(false);
        tingInfoButton.setManaged(false);
        tingInfoButton.setStyle("-fx-background-color: #f2e6bf; -fx-text-fill: #6a4a17; "
                + "-fx-background-radius: 14; -fx-border-color: #8d6b3f; -fx-border-width: 2; "
                + "-fx-border-radius: 14; -fx-padding: 0;");
        tingInfoButton.setOnMousePressed(event -> beginTingInfoHoldPreview());
        tingInfoButton.setOnMouseReleased(event -> cancelTingInfoHoldPreview());
        tingInfoButton.setOnMouseExited(event -> cancelTingInfoHoldPreview());

        tingPreviewBox.setAlignment(Pos.CENTER_LEFT);
        tingPreviewBox.setPadding(new Insets(6, 10, 6, 10));
        tingPreviewBox.setStyle("-fx-background-color: rgba(255,248,235,0.97); "
                + "-fx-border-color: #8d6b3f; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
        tingPreviewBox.setVisible(false);
        tingPreviewBox.setManaged(false);
        tingPreviewWrapper.setAlignment(Pos.CENTER);
        tingPreviewWrapper.getChildren().add(tingPreviewBox);
        tingPreviewWrapper.setVisible(false);
        tingPreviewWrapper.setManaged(false);
        tingPreviewWrapper.setMouseTransparent(true);

        handArea.setAlignment(Pos.BOTTOM_CENTER);
        handTilesBox.setAlignment(Pos.BOTTOM_CENTER);
        openMeldsBox.setAlignment(Pos.BOTTOM_LEFT);
        handArea.getChildren().addAll(handTilesBox, openMeldsBox);
        handArea.setPrefWidth(1120);

        AnchorPane.setBottomAnchor(handArea, 10.0);
        AnchorPane.setLeftAnchor(handArea, 90.0);
        AnchorPane.setRightAnchor(handArea, 90.0);
        AnchorPane.setLeftAnchor(furitenLabel, 98.0);
        AnchorPane.setBottomAnchor(furitenLabel, 176.0);
        AnchorPane.setRightAnchor(tingInfoButton, 104.0);
        AnchorPane.setBottomAnchor(tingInfoButton, 182.0);
        AnchorPane.setLeftAnchor(tingPreviewWrapper, 0.0);
        AnchorPane.setRightAnchor(tingPreviewWrapper, 0.0);
        AnchorPane.setBottomAnchor(tingPreviewWrapper, 136.0);

        Button backButton = new Button("返回菜单");
        backButton.setOnAction(event -> onBackToMenu.run());
        backButton.setStyle("-fx-background-color: #c9b38e; -fx-text-fill: #3d2f1d;");

        Button debugButton = new Button("调试");
        debugButton.setOnAction(event -> openDebugDialog());
        debugButton.setStyle("-fx-background-color: #d8c9a7; -fx-text-fill: #3d2f1d;");

        HBox topRightButtons = new HBox(10, debugButton, backButton);
        topRightButtons.setAlignment(Pos.TOP_RIGHT);
        topRightButtons.setPickOnBounds(false);
        topRightButtons.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        bottomArea.getChildren().addAll(actionPane, furitenLabel, tingInfoButton, tingPreviewWrapper, handArea);

        root.getChildren().addAll(topBar, centerArea, bottomArea);
        buildSettlementOverlay();
        getChildren().addAll(root, topRightButtons, settlementOverlay);
        StackPane.setAlignment(topRightButtons, Pos.TOP_RIGHT);
        StackPane.setMargin(topRightButtons, new Insets(18, 24, 0, 0));

        turnInfoLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        windInfoLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        windInfoLabel.setStyle("-fx-text-fill: #4f3a1b;");
        messageLabel.setFont(Font.font("Microsoft YaHei", 16));
        messageLabel.setWrapText(true);

        riverBlocksBox.setAlignment(Pos.CENTER);
    }

    /**
     * 构建结算覆盖层。
     */
    private void buildSettlementOverlay() {
        settlementDimmer.setStyle("-fx-background-color: rgba(0,0,0,0.5);");
        settlementOverlay.setVisible(false);
        settlementOverlay.setManaged(false);

        settlementPanel.prefWidthProperty().bind(widthProperty().multiply(0.90));
        settlementPanel.prefHeightProperty().bind(heightProperty().multiply(0.60));
        settlementPanel.setMaxWidth(980);
        settlementPanel.setMinHeight(320);
        settlementPanel.setPadding(new Insets(24));
        settlementPanel.setAlignment(Pos.TOP_LEFT);
        settlementPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #6ea3d7, #4f81b8); "
                + "-fx-background-radius: 18; -fx-border-radius: 18; -fx-border-color: #d7ebff; -fx-border-width: 2;");

        Label title = new Label("和牌结算");
        title.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: white;");

        settlementMethodBadge.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        settlementMethodBadge.setStyle("-fx-background-color: rgba(255,255,255,0.92); "
                + "-fx-text-fill: #28507c; -fx-background-radius: 10; -fx-padding: 8 16 8 16;");

        HBox methodRow = new HBox(10, settlementMethodBadge);
        methodRow.setAlignment(Pos.CENTER_LEFT);

        HBox titleRow = new HBox(16, title, createScoreSummaryBox());
        titleRow.setAlignment(Pos.CENTER_LEFT);

        HBox handRow = new HBox(18, settlementHandBox, settlementOpenMeldsBox, settlementWinningTileBox);
        handRow.setAlignment(Pos.BOTTOM_LEFT);

        VBox handSection = new VBox(8, handRow);

        VBox doraSection = new VBox(8);
        doraSection.setAlignment(Pos.TOP_LEFT);
        doraSection.getChildren().addAll(
                createSettlementLabel("宝牌"),
                createIndicatorGroup(settlementDoraBox),
                createSettlementLabel("里宝牌"),
                createIndicatorGroup(settlementUraDoraBox)
        );

        settlementYakuPane.setHgap(10);
        settlementYakuPane.setVgap(10);
        settlementYakuPane.setPrefWrapLength(3 * 146 + 2 * 10);

        VBox yakuSection = new VBox(10, settlementYakuPane);
        yakuSection.setAlignment(Pos.TOP_LEFT);
        yakuSection.setPrefWidth(3 * 146 + 2 * 10);

        HBox lowerRow = new HBox(28, doraSection, yakuSection);
        lowerRow.setAlignment(Pos.TOP_LEFT);

        VBox bodyColumn = new VBox(10, handSection, lowerRow);
        bodyColumn.setAlignment(Pos.TOP_LEFT);

        HBox confirmRow = new HBox(12);
        confirmRow.setAlignment(Pos.CENTER_RIGHT);
        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, javafx.scene.layout.Priority.ALWAYS);

        settlementPeekButton.setPrefWidth(48);
        settlementPeekButton.setPrefHeight(40);
        settlementPeekButton.setStyle("-fx-background-color: #e8f3ff; -fx-text-fill: #28507c; -fx-font-size: 18; "
                + "-fx-font-weight: bold; -fx-background-radius: 8;");
        settlementPeekButton.pressedProperty().addListener((obs, oldValue, pressed) -> setSettlementPeekMode(pressed));
        settlementPeekButton.setOnMouseReleased(event -> setSettlementPeekMode(false));

        Button confirmButton = new Button("确认");
        confirmButton.setPrefWidth(100);
        confirmButton.setPrefHeight(40);
        confirmButton.setStyle("-fx-background-color: #e8f3ff; -fx-text-fill: #28507c; -fx-font-weight: bold; -fx-background-radius: 8;");
        confirmButton.setOnAction(event -> {
            setSettlementPeekMode(false);
            model.startNewGame();
            refresh();
        });
        confirmRow.getChildren().addAll(settlementPeekButton, buttonSpacer, confirmButton);

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, javafx.scene.layout.Priority.ALWAYS);

        settlementPanel.getChildren().addAll(titleRow, methodRow, bodyColumn, bottomSpacer, confirmRow);
        settlementOverlay.getChildren().addAll(settlementDimmer, settlementPanel);
    }

    /**
     * 打开调试牌局设置弹窗。
     */
    private void openDebugDialog() {
        DebugSetupDialog.DebugSetupResult result = debugSetupDialog.show(getScene() == null ? null : getScene().getWindow());
        if (result == null) {
            return;
        }
        safelyRunUiAction(() -> {
            model.startDebugGame(result.getDebugHand(), result.getDebugWall(), result.getDebugDeadWall());
            refresh();
        });
    }

    /**
     * 初始化操作按钮区。
     */
    private void setupActionPane() {
        actionPane.setHgap(8);
        actionPane.setVgap(8);
        actionPane.setPrefWrapLength(4 * 118);
        actionPane.setAlignment(Pos.CENTER_RIGHT);

        GameAction[] order = {
                GameAction.SKIP, GameAction.CHI, GameAction.PON, GameAction.GANG,
                GameAction.RIICHI, GameAction.RON, GameAction.TSUMO, GameAction.ABORTIVE_DRAW
        };

        for (int i = 0; i < order.length; i++) {
            GameAction action = order[i];
            Button button = new Button(action.getLabel());
            button.setPrefWidth(110);
            button.setPrefHeight(42);
            button.setStyle(buildActionButtonStyle(action));
            button.setOnAction(event -> safelyRunUiAction(() -> {
                model.performAction(action);
                refresh();
            }));
            actionButtons.put(action, button);
        }
    }

    /**
     * 刷新顶部信息。
     */
    private void refreshTopInfo() {
        doraBox.getChildren().setAll(createDoraSlots());
        refreshUraDoraInfo();
        windInfoLabel.setText("场风：" + model.getPrevailingWind().getDisplayName()
                + "    门风：" + model.getSeatWind().getDisplayName());
        turnInfoLabel.setText("巡目：" + model.getTurnCount() + "    剩余牌数：" + model.getWall().getRemainingCount());
    }

    /**
     * 刷新牌河区域。
     */
    private void refreshRiver() {
        riverBlocksBox.getChildren().clear();
        List<Integer> river = model.getRiver();
        List<Boolean> riichiMarkers = model.getRiverRiichiMarkers();
        int blockCount = (river.size() + 35) / 36;

        for (int blockIndex = 0; blockIndex < blockCount; blockIndex++) {
            GridPane blockGrid = new GridPane();
            blockGrid.setHgap(0);
            blockGrid.setVgap(0);
            blockGrid.setAlignment(Pos.CENTER);

            int start = blockIndex * 36;
            int end = Math.min(start + 36, river.size());
            for (int i = start; i < end; i++) {
                int localIndex = i - start;
                int col = localIndex % 6;
                int row = localIndex / 6;
                blockGrid.add(createRiverTileNode(river.get(i), riichiMarkers.get(i)), col, row);
            }

            riverBlocksBox.getChildren().add(blockGrid);
        }
    }

    /**
     * 刷新操作按钮。
     */
    private void refreshActions() {
        actionPane.getChildren().clear();
        for (Map.Entry<GameAction, Button> entry : actionButtons.entrySet()) {
            boolean visible = model.isActionVisible(entry.getKey());
            entry.getValue().setVisible(visible);
            entry.getValue().setManaged(visible);
            if (visible) {
                actionPane.getChildren().add(entry.getValue());
            }
        }
    }

    /**
     * 刷新手牌区域。
     */
    private void refreshHandArea() {
        handTilesBox.getChildren().clear();
        openMeldsBox.getChildren().clear();

        List<Integer> hand = model.getHand();
        for (int i = 0; i < hand.size(); i++) {
            final int index = i;
            Button tileButton = createTileButton(
                    hand.get(i),
                    TILE_WIDTH,
                    TILE_HEIGHT,
                    model.isHandTileSelectable(i),
                    true,
                    model.getInputMode() != PlayerInputMode.NORMAL,
                    model.getInputMode() == PlayerInputMode.NORMAL
            );
            tileButton.setOnAction(event -> safelyRunUiAction(() -> {
                model.onHandTileClicked(index);
                refresh();
            }));
            installHoverBehavior(
                    tileButton,
                    model.getTingTilesAfterDiscardFromHand(i),
                    model.isPreviewFuritenAfterDiscardFromHand(i)
            );
            handTilesBox.getChildren().add(tileButton);
        }

        Integer drawnTile = model.getDrawnTile();
        if (drawnTile != null) {
            Button drawButton = createTileButton(
                    drawnTile,
                    TILE_WIDTH,
                    TILE_HEIGHT,
                    model.isDrawnTileSelectable(),
                    true,
                    model.getInputMode() != PlayerInputMode.NORMAL,
                    model.getInputMode() == PlayerInputMode.NORMAL
            );
            drawButton.setOnAction(event -> safelyRunUiAction(() -> {
                model.onDrawnTileClicked();
                refresh();
            }));
            installHoverBehavior(
                    drawButton,
                    model.getTingTilesAfterDiscardDrawnTile(),
                    model.isPreviewFuritenAfterDiscardDrawnTile()
            );
            handTilesBox.getChildren().add(createDrawnTileSpacer());
            handTilesBox.getChildren().add(drawButton);
        }

        for (OpenMeld meld : model.getOpenMelds()) {
            openMeldsBox.getChildren().add(createOpenMeldNode(meld));
        }
    }

    /**
     * 刷新消息文本。
     */
    private void refreshMessage() {
        messageLabel.setText(model.getMessage());
        furitenLabel.setVisible(model.isFuriten());
        furitenLabel.setManaged(model.isFuriten());
        boolean showTingInfoButton = !model.getCurrentTingTiles().isEmpty();
        tingInfoButton.setVisible(showTingInfoButton);
        tingInfoButton.setManaged(showTingInfoButton);
        if (model.isWinningMoment() && model.getInputMode() == PlayerInputMode.NORMAL) {
            hideTingPreview();
        }
    }

    /**
     * 刷新结算覆盖层。
     */
    private void refreshSettlementOverlay() {
        boolean visible = model.isWinOccurred();
        settlementOverlay.setVisible(visible);
        settlementOverlay.setManaged(visible);
        if (!visible) {
            setSettlementPeekMode(false);
            return;
        }

        settlementMethodBadge.setText(model.getWinMethod());
        settlementHandBox.getChildren().setAll(createTileNodes(model.getSettlementHand(), TILE_WIDTH, TILE_HEIGHT));
        settlementOpenMeldsBox.getChildren().clear();
        for (OpenMeld meld : model.getOpenMelds()) {
            settlementOpenMeldsBox.getChildren().add(createOpenMeldNode(meld));
        }

        settlementWinningTileBox.getChildren().clear();
        Integer winningTile = model.getWinningTile();
        if (winningTile != null) {
            settlementWinningTileBox.getChildren().add(createImageView(imageRepository.getTileImage(winningTile), TILE_WIDTH, TILE_HEIGHT));
        }

        settlementDoraBox.getChildren().setAll(createIndicatorNodes(
                model.getWall().getAllDoraIndicators(),
                model.getWall().getVisibleDoraIndicators().size()
        ));

        settlementUraDoraBox.getChildren().setAll(createIndicatorNodes(
                model.getWall().getAllUraIndicators(),
                model.isUraDoraVisible() ? model.getWall().getVisibleUraIndicators().size() : 0
        ));

        RiichiSettlementResult settlementResult = model.getSettlementResult();
        settlementHanValueLabel.setText(String.valueOf(settlementResult.getHan()));
        settlementFuValueLabel.setText(String.valueOf(settlementResult.getFu()));
        settlementPointValueLabel.setText(String.valueOf(settlementResult.getPoints()));
        settlementLimitLabel.setText(resolveLimitText(settlementResult));
        settlementLimitLabel.getParent().setVisible(!settlementLimitLabel.getText().isEmpty());
        settlementLimitLabel.getParent().setManaged(!settlementLimitLabel.getText().isEmpty());
        settlementYakuPane.getChildren().setAll(createSettlementYakuNodes(settlementResult.getScoringItems()));

        boolean hasYakuman = settlementResult.getScoringItems().stream().anyMatch(ScoringItem::isYakuman);
        setScoreCardVisible(settlementHanValueLabel, !hasYakuman);
        setScoreCardVisible(settlementFuValueLabel, !hasYakuman);
    }

    /**
     * 同步立直后自动模切的可视化动画。
     */
    private void syncAutoRiichiTsumogiriAnimation() {
        if (!model.isAutoRiichiTsumogiriPending()) {
            if (autoRiichiTsumogiriAnimation != null) {
                autoRiichiTsumogiriAnimation.stop();
                autoRiichiTsumogiriAnimation = null;
            }
            return;
        }

        if (autoRiichiTsumogiriAnimation != null) {
            return;
        }

        autoRiichiTsumogiriAnimation = new PauseTransition(Duration.millis(550));
        autoRiichiTsumogiriAnimation.setOnFinished(event -> {
            autoRiichiTsumogiriAnimation = null;
            safelyRunUiAction(() -> {
                model.performAutoRiichiTsumogiri();
                refresh();
            });
        });
        autoRiichiTsumogiriAnimation.playFromStart();
    }

    /**
     * 切换结算界面的按住查看牌桌模式。
     *
     * @param peeking 是否正在查看牌桌
     */
    private void setSettlementPeekMode(boolean peeking) {
        if (!settlementOverlay.isVisible()) {
            return;
        }

        settlementPanel.setOpacity(peeking ? 0.0 : 1.0);
        settlementPanel.setMouseTransparent(peeking);
        settlementDimmer.setVisible(!peeking);
        settlementDimmer.setManaged(!peeking);
    }

    /**
     * 安装窗口失焦时的结算界面安全恢复逻辑。
     */
    private void installFocusSafety() {
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null && oldScene.getWindow() != null) {
                oldScene.getWindow().focusedProperty().removeListener((focusObs, wasFocused, isFocused) -> {
                });
            }
            if (newScene != null) {
                attachWindowFocusListener(newScene);
            }
        });
    }

    /**
     * 在窗口失焦时取消按住查看牌桌状态。
     *
     * @param scene 当前场景
     */
    private void attachWindowFocusListener(Scene scene) {
        scene.windowProperty().addListener((obs, oldWindow, newWindow) -> {
            if (newWindow != null) {
                newWindow.focusedProperty().addListener((focusObs, wasFocused, isFocused) -> {
                    if (!isFocused) {
                        settlementPeekButton.disarm();
                        setSettlementPeekMode(false);
                    }
                });
            }
        });
        if (scene.getWindow() != null) {
            scene.getWindow().focusedProperty().addListener((focusObs, wasFocused, isFocused) -> {
                if (!isFocused) {
                    settlementPeekButton.disarm();
                    setSettlementPeekMode(false);
                }
            });
        }
    }

    /**
     * 创建宝牌槽位节点。
     *
     * @return 槽位节点列表
     */
    private List<Node> createDoraSlots() {
        List<Integer> all = model.getWall().getAllDoraIndicators();
        int visibleCount = model.getWall().getVisibleDoraIndicators().size();
        return createIndicatorNodes(all, visibleCount);
    }

    /**
     * 刷新里宝牌显示。
     */
    private void refreshUraDoraInfo() {
        if (!model.isUraDoraVisible()) {
            uraDoraBox.getChildren().clear();
            uraDoraBox.setVisible(false);
            uraDoraBox.setManaged(false);
            return;
        }

        List<Integer> all = model.getWall().getAllUraIndicators();
        int visibleCount = model.getWall().getVisibleUraIndicators().size();
        uraDoraBox.getChildren().setAll(createIndicatorNodes(all, visibleCount));
        uraDoraBox.setVisible(true);
        uraDoraBox.setManaged(true);
    }

    /**
     * 创建单张牌按钮。
     *
     * @param tile 牌值
     * @param width 宽度
     * @param height 高度
     * @param selectable 是否可点击
     * @param useButtonStyle 是否使用手牌按钮风格
     * @return 牌按钮
     */
    private Button createTileButton(
            int tile,
            double width,
            double height,
            boolean selectable,
            boolean useButtonStyle,
            boolean emphasizeSelectable,
            boolean keepNormalOpacityWhenDisabled
    ) {
        Image image = imageRepository.getTileImage(tile);
        Button button = new Button();
        button.setGraphic(createImageView(image, width, height));
        button.setPrefSize(width, height);
        button.setMinSize(width, height);
        button.setMaxSize(width, height);
        button.setDisable(!selectable);
        String style;
        if (!useButtonStyle) {
            style = "-fx-background-color: transparent; -fx-padding: 0; -fx-opacity: 1.0;";
        } else if (emphasizeSelectable && selectable) {
            style = "-fx-background-color: rgba(214,184,117,0.35); -fx-padding: 0; "
                    + "-fx-border-color: #b07b2c; -fx-border-width: 2; -fx-border-radius: 6; "
                    + "-fx-background-radius: 6; -fx-opacity: 1.0;";
            button.setTranslateY(0);
        } else {
            String opacity = selectable || keepNormalOpacityWhenDisabled ? "1.0" : "0.45";
            style = "-fx-background-color: transparent; -fx-padding: 0; -fx-opacity: " + opacity + ";";
            button.setTranslateY(0);
        }
        button.setStyle(style);
        return button;
    }

    /**
     * 创建牌河中的单张牌节点。
     *
     * @param tile 牌值
     * @param horizontal 是否横置显示
     * @return 对应节点
     */
    private Node createRiverTileNode(int tile, boolean horizontal) {
        ImageView imageView = createImageView(imageRepository.getTileImage(tile), SMALL_TILE_WIDTH, SMALL_TILE_HEIGHT);
        if (horizontal) {
            imageView.setRotate(90);
        }

        StackPane wrapper = new StackPane(imageView);
        wrapper.setPrefSize(SMALL_TILE_WIDTH, SMALL_TILE_HEIGHT);
        wrapper.setMinSize(SMALL_TILE_WIDTH, SMALL_TILE_HEIGHT);
        wrapper.setMaxSize(SMALL_TILE_WIDTH, SMALL_TILE_HEIGHT);
        return wrapper;
    }

    /**
     * 给牌按钮安装悬浮效果与听牌预览。
     *
     * @param button 目标按钮
     * @param tingTiles 打出后可听的牌列表
     * @param furiten 该听牌是否为振听
     */
    private void installHoverBehavior(Button button, List<Integer> tingTiles, boolean furiten) {
        button.setOnMouseEntered(event -> {
            if (!button.isDisabled()) {
                button.setTranslateY(-8);
                if (tingTiles != null && !tingTiles.isEmpty()) {
                    showTingPreview(tingTiles, furiten);
                }
            }
        });
        button.setOnMouseExited(event -> {
            button.setTranslateY(0);
            hideTingPreview();
        });
    }

    /**
     * 显示听牌提示框。
     *
     * @param tingTiles 听牌列表
     * @param furiten 该听牌是否为振听
     */
    private void showTingPreview(List<Integer> tingTiles, boolean furiten) {
        tingPreviewBox.getChildren().clear();

        if (furiten) {
            Label furitenTitle = new Label("振听");
            furitenTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
            furitenTitle.setStyle("-fx-text-fill: #b43c2f;");
            tingPreviewBox.getChildren().add(furitenTitle);
        }

        Label title = new Label("听牌");
        title.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
        tingPreviewBox.getChildren().add(title);

        for (int tile : tingTiles) {
            VBox tileInfoBox = new VBox(2);
            tileInfoBox.setAlignment(Pos.CENTER);

            ImageView imageView = createImageView(imageRepository.getTileImage(tile), PREVIEW_TILE_WIDTH, PREVIEW_TILE_HEIGHT);
            Label remainingLabel = new Label("余" + model.getVisibleRemainingCount(tile));
            remainingLabel.setFont(Font.font("Microsoft YaHei", 10));

            tileInfoBox.getChildren().addAll(imageView, remainingLabel);
            tingPreviewBox.getChildren().add(tileInfoBox);
        }

        tingPreviewBox.setVisible(true);
        tingPreviewBox.setManaged(true);
        tingPreviewWrapper.setVisible(true);
        tingPreviewWrapper.setManaged(true);
    }

    /**
     * 显示当前手牌状态下的听牌提示框。
     */
    private void showCurrentTingPreview() {
        List<Integer> currentTingTiles = model.getCurrentTingTiles();
        if (currentTingTiles.isEmpty()) {
            hideTingPreview();
            return;
        }
        showTingPreview(currentTingTiles, model.isCurrentTingFuriten());
    }

    /**
     * 开始长按感叹号按钮后的听牌提示预览。
     */
    private void beginTingInfoHoldPreview() {
        cancelTingInfoHoldPreview();
        tingInfoHoldTransition = new PauseTransition(Duration.millis(180));
        tingInfoHoldTransition.setOnFinished(event -> {
            tingInfoHoldTransition = null;
            showCurrentTingPreview();
        });
        tingInfoHoldTransition.playFromStart();
    }

    /**
     * 取消长按感叹号按钮后的听牌提示预览。
     */
    private void cancelTingInfoHoldPreview() {
        if (tingInfoHoldTransition != null) {
            tingInfoHoldTransition.stop();
            tingInfoHoldTransition = null;
        }
        hideTingPreview();
    }

    /**
     * 隐藏听牌提示框。
     */
    private void hideTingPreview() {
        tingPreviewBox.setVisible(false);
        tingPreviewBox.setManaged(false);
        tingPreviewWrapper.setVisible(false);
        tingPreviewWrapper.setManaged(false);
    }

    /**
     * 统一执行 GUI 操作，并在异常时弹出错误提示。
     *
     * @param action 要执行的操作
     */
    private void safelyRunUiAction(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("操作失败");
            alert.setHeaderText("当前牌局配置无法完成该操作");
            alert.setContentText(ex.getMessage());
            if (getScene() != null) {
                alert.initOwner(getScene().getWindow());
            }
            alert.showAndWait();
        }
    }

    /**
     * 创建副露展示节点。
     *
     * @param meld 副露
     * @return 副露节点
     */
    private Node createOpenMeldNode(OpenMeld meld) {
        HBox box = new HBox(0);
        box.setAlignment(Pos.BOTTOM_LEFT);

        List<Integer> tiles = meld.getTiles();
        boolean concealedKan = meld.getSuffix().contains("暗");
        for (int i = 0; i < tiles.size(); i++) {
            Image image;
            if (concealedKan && (i == 0 || i == tiles.size() - 1)) {
                image = imageRepository.getBackImage();
            } else {
                image = imageRepository.getTileImage(tiles.get(i));
            }
            box.getChildren().add(createImageView(image, TILE_WIDTH, TILE_HEIGHT));
        }
        return box;
    }

    /**
     * 创建图片视图。
     *
     * @param image 图片
     * @param width 宽度
     * @param height 高度
     * @return 图片视图
     */
    private ImageView createImageView(Image image, double width, double height) {
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        return view;
    }

    /**
     * 创建摸牌与手牌之间的间距。
     *
     * @return 间距节点
     */
    private Region createDrawnTileSpacer() {
        Region spacer = new Region();
        spacer.setPrefWidth(18);
        return spacer;
    }

    /**
     * 创建结算区域标题文本。
     *
     * @param text 文本内容
     * @return 标题标签
     */
    private Label createSettlementLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
        label.setStyle("-fx-text-fill: white;");
        return label;
    }

    /**
     * 创建结算右上角的番符点摘要区域。
     *
     * @return 摘要节点
     */
    private Node createScoreSummaryBox() {
        HBox box = new HBox(10,
                createScoreStatCard("番数", settlementHanValueLabel),
                createScoreStatCard("符数", settlementFuValueLabel),
                createScoreStatCard("得点", settlementPointValueLabel),
                createLimitCard()
        );
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /**
     * 创建右上角的满贯级别标签卡片。
     *
     * @return 卡片节点
     */
    private Node createLimitCard() {
        settlementLimitLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        settlementLimitLabel.setStyle("-fx-text-fill: #fff1c9;");

        StackPane card = new StackPane(settlementLimitLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8, 14, 8, 14));
        card.setStyle("-fx-background-color: rgba(255,199,99,0.22); -fx-background-radius: 10; "
                + "-fx-border-color: rgba(255,231,177,0.55); -fx-border-radius: 10;");
        card.setMinWidth(116);
        return card;
    }

    /**
     * 创建单个番符点卡片。
     *
     * @param title 标题
     * @param valueLabel 数值标签
     * @return 卡片节点
     */
    private Node createScoreStatCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
        titleLabel.setStyle("-fx-text-fill: #e5f4ff;");

        valueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 20));
        valueLabel.setStyle("-fx-text-fill: white;");

        VBox card = new VBox(4, titleLabel, valueLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8, 14, 8, 14));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-background-radius: 10;");
        card.setMinWidth(84);
        card.setPrefWidth(Region.USE_COMPUTED_SIZE);
        card.setMaxWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(card, Priority.NEVER);
        return card;
    }

    /**
     * 控制番数/符数卡片显示与隐藏。
     *
     * @param valueLabel 卡片中的数值标签
     * @param visible 是否显示
     */
    private void setScoreCardVisible(Label valueLabel, boolean visible) {
        if (valueLabel.getParent() == null || valueLabel.getParent().getParent() == null) {
            return;
        }
        Node card = valueLabel.getParent();
        card.setVisible(visible);
        card.setManaged(visible);
    }

    /**
     * 创建结算役种节点列表。
     *
     * @param scoringItems 结算项列表
     * @return 结算项节点列表
     */
    private List<Node> createSettlementYakuNodes(List<ScoringItem> scoringItems) {
        List<Node> nodes = new ArrayList<>();
        for (ScoringItem item : scoringItems) {
            nodes.add(createSettlementYakuNode(item));
        }
        return nodes;
    }

    /**
     * 创建单个结算役种节点。
     *
     * @param item 结算项
     * @return 结算项节点
     */
    private Node createSettlementYakuNode(ScoringItem item) {
        Label nameLabel = new Label(item.getDisplayName());
        nameLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-text-fill: #4d3710;");

        Label hanLabel = new Label(item.isYakuman()
                ? (item.getYakumanMultiplier() > 1 ? item.getYakumanMultiplier() + "倍役满" : "役满")
                : item.getHan() + "番");
        hanLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        hanLabel.setStyle("-fx-text-fill: #6b4612;");

        VBox box = new VBox(4, nameLabel, hanLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(8, 10, 8, 10));
        box.setPrefWidth(146);
        box.setStyle(item.isYakuman()
                ? "-fx-background-color: rgba(255,190,120,0.92); -fx-border-color: #cf7a17; "
                + "-fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8;"
                : "-fx-background-color: rgba(255,236,140,0.94); -fx-border-color: #caa738; "
                + "-fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8;");
        return box;
    }

    /**
     * 根据当前结算结果生成满贯级别文案。
     *
     * @param settlementResult 结算结果
     * @return 对应文案；若无则返回空字符串
     */
    private String resolveLimitText(RiichiSettlementResult settlementResult) {
        int yakumanCount = 0;
        for (ScoringItem item : settlementResult.getScoringItems()) {
            if (item.isYakuman()) {
                yakumanCount += Math.max(1, item.getYakumanMultiplier());
            }
        }

        if (yakumanCount == 1) {
            return "役满";
        }
        if (yakumanCount > 1) {
            return yakumanCount + "倍役满";
        }

        int han = settlementResult.getHan();
        if (han >= 13) {
            return "累计役满";
        }
        if (han >= 11) {
            return "三倍满";
        }
        if (han >= 8) {
            return "倍满";
        }
        if (han >= 6) {
            return "跳满";
        }
        if (han == 5 || (han == 4 && settlementResult.getFu() >= 40) || (han == 3 && settlementResult.getFu() >= 70)) {
            return "满贯";
        }
        return "";
    }

    /**
     * 创建一组牌图节点。
     *
     * @param tiles 牌列表
     * @param width 宽度
     * @param height 高度
     * @return 节点列表
     */
    private List<Node> createTileNodes(List<Integer> tiles, double width, double height) {
        List<Node> nodes = new ArrayList<>();
        for (int tile : tiles) {
            nodes.add(createImageView(imageRepository.getTileImage(tile), width, height));
        }
        return nodes;
    }

    /**
     * 创建指示牌节点列表。
     *
     * @param allIndicators 全部槽位
     * @param visibleCount 当前可见数量
     * @return 节点列表
     */
    private List<Node> createIndicatorNodes(List<Integer> allIndicators, int visibleCount) {
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < allIndicators.size(); i++) {
            Image image = i < visibleCount ? imageRepository.getTileImage(allIndicators.get(i)) : imageRepository.getBackImage();
            nodes.add(createImageView(image, SMALL_TILE_WIDTH, SMALL_TILE_HEIGHT));
        }
        return nodes;
    }

    /**
     * 用单个大框包住整组指示牌。
     *
     * @param content 指示牌容器
     * @return 带边框的外层节点
     */
    private Node createIndicatorGroup(HBox content) {
        StackPane wrapper = new StackPane(content);
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(8));
        wrapper.setStyle("-fx-background-color: rgba(255,248,235,0.72); -fx-border-color: #8d6b3f; "
                + "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        return wrapper;
    }

    /**
     * 生成操作按钮样式。
     *
     * @param action 操作类型
     * @return 对应样式字符串
     */
    private String buildActionButtonStyle(GameAction action) {
        String backgroundColor = switch (action) {
            case CHI -> "#b8ddb0";
            case PON -> "#a9cfee";
            case GANG -> "#ccb7e8";
            case SKIP -> "#a8a8a8";
            case RON, TSUMO -> "#d86b6b";
            case ABORTIVE_DRAW -> "#56356f";
            case RIICHI -> "#d7b36a";
            case CANCEL_RIICHI -> "#7f95c7";
        };
        String textColor = action == GameAction.ABORTIVE_DRAW ? "#f7efff" : "#2f2418";
        return "-fx-background-color: " + backgroundColor + "; -fx-text-fill: " + textColor
                + "; -fx-background-radius: 8; -fx-font-weight: bold;";
    }
}
