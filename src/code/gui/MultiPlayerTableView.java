package gui;

import config.*;
import debug.*;
import model.*;
import tile.*;
import win.*;

import javafx.beans.binding.Bindings;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 多人麻将桌面的初步 UI 骨架。
 */
public class MultiPlayerTableView extends StackPane {
    private final MultiPlayerDebugSetupDialog debugSetupDialog = new MultiPlayerDebugSetupDialog();
    private final MultiPlayerWallDebugDialog wallDebugDialog;
    private static final double DESIGN_WIDTH = 1920;
    private static final double DESIGN_HEIGHT = 1080;
    private static final boolean DEBUG_ALWAYS_SHOW_DECORATIONS = false;

    private static final double SELF_TILE_WIDTH = 82;
    private static final double SELF_TILE_HEIGHT = 122;
    private static final double OPP_TILE_WIDTH = 48;
    private static final double OPP_TILE_HEIGHT = 72;
    private static final double RIVER_TILE_WIDTH = 45;
    private static final double RIVER_TILE_HEIGHT = 65;
    private static final double RIICHI_RIVER_EXTRA_SPAN = 22;
    private static final double OPP_DRAW_SEPARATION = 10;
    private static final double CENTER_PANEL_SCALE = 1.35;
    private static final int RIVER_COLUMNS = 6;
    private static final int RIVER_BASE_ROWS = 3;
    private static final int RIVER_MAX_ROWS = 4;
    private static final double CENTER_PANEL_WIDTH = 340 * CENTER_PANEL_SCALE;
    private static final double CENTER_PANEL_HEIGHT = 300 * CENTER_PANEL_SCALE;
    private static final double TABLE_CENTER_OFFSET_Y = 43;
    private static final double RIVER_LAYER_WIDTH = 760;
    private static final double RIVER_LAYER_HEIGHT = 560;
    private static final double HAND_BAND_TOP_Y = 958;
    private static final double TABLE_AREA_HEIGHT = HAND_BAND_TOP_Y;
    private static final double HAND_BAND_LEFT_RESERVED_WIDTH = DESIGN_WIDTH * 0.125;
    private static final double HAND_BAND_CONTENT_PADDING = 18;
    private static final double TING_PREVIEW_TILE_WIDTH = SELF_TILE_WIDTH * 0.7;
    private static final double TING_PREVIEW_TILE_HEIGHT = SELF_TILE_HEIGHT * 0.7;
    private static final double OPEN_MELD_TILE_WIDTH = 44;
    private static final double OPEN_MELD_TILE_HEIGHT = 66;
    private static final double OPEN_MELD_SIDEWAYS_WIDTH = 66;
    private static final double OPEN_MELD_SIDEWAYS_HEIGHT = 44;
    private static final double OPEN_MELD_GROUP_GAP = 10;
    private static final double TOP_HAND_LEFT = 735;
    private static final double TOP_HAND_TOP = 44;
    private static final double RIGHT_HAND_LEFT = 1620;
    private static final double RIGHT_HAND_TOP = 268;
    private static final double LEFT_HAND_LEFT = 180;
    private static final double LEFT_HAND_TOP = 260;
    private static final double OPEN_TOP_FROM_HAND_CENTER_X = -525;
    private static final double OPEN_TOP_FROM_HAND_CENTER_Y = -30;
    private static final double OPEN_RIGHT_FROM_HAND_CENTER_X = -30;
    private static final double OPEN_RIGHT_FROM_HAND_CENTER_Y = -400;
    private static final double OPEN_BOTTOM_FROM_HAND_CENTER_X = 769;
    private static final double OPEN_BOTTOM_FROM_HAND_CENTER_Y = -25;
    private static final double OPEN_LEFT_FROM_HAND_CENTER_X = -40;
    private static final double OPEN_LEFT_FROM_HAND_CENTER_Y = 375;
    private static final double RIVER_TOP_OFFSET_X = -103;
    private static final double RIVER_TOP_OFFSET_Y = -335;
    private static final double RIVER_RIGHT_OFFSET_X = 165;
    private static final double RIVER_RIGHT_OFFSET_Y = -125;
    private static final double RIVER_BOTTOM_OFFSET_X = -160;
    private static final double RIVER_BOTTOM_OFFSET_Y = 142;
    private static final double RIVER_LEFT_OFFSET_X = -355;
    private static final double RIVER_LEFT_OFFSET_Y = -143;
    private static final double SCORE_TOP_OFFSET_X = -33;
    private static final double SCORE_TOP_OFFSET_Y = -73;
    private static final double SCORE_RIGHT_OFFSET_X = 46;
    private static final double SCORE_RIGHT_OFFSET_Y = -7;
    private static final double SCORE_BOTTOM_OFFSET_X = -31;
    private static final double SCORE_BOTTOM_OFFSET_Y = 57;
    private static final double SCORE_LEFT_OFFSET_X = -107;
    private static final double SCORE_LEFT_OFFSET_Y = -5;
    private static final double SCORE_DIFF_TOP_OFFSET_X = SCORE_TOP_OFFSET_X + 15;
    private static final double SCORE_DIFF_TOP_OFFSET_Y = SCORE_TOP_OFFSET_Y;
    private static final double SCORE_DIFF_RIGHT_OFFSET_X = SCORE_RIGHT_OFFSET_X + 15;
    private static final double SCORE_DIFF_RIGHT_OFFSET_Y = SCORE_RIGHT_OFFSET_Y;
    private static final double SCORE_DIFF_BOTTOM_OFFSET_X = SCORE_BOTTOM_OFFSET_X + 15;
    private static final double SCORE_DIFF_BOTTOM_OFFSET_Y = SCORE_BOTTOM_OFFSET_Y;
    private static final double SCORE_DIFF_LEFT_OFFSET_X = SCORE_LEFT_OFFSET_X + 15;
    private static final double SCORE_DIFF_LEFT_OFFSET_Y = SCORE_LEFT_OFFSET_Y;
    private static final double STICK_TOP_OFFSET_X = -48;
    private static final double STICK_TOP_OFFSET_Y = -93;
    private static final double STICK_RIGHT_OFFSET_X = 90;
    private static final double STICK_RIGHT_OFFSET_Y = -40;
    private static final double STICK_BOTTOM_OFFSET_X = -48;
    private static final double STICK_BOTTOM_OFFSET_Y = 75;
    private static final double STICK_LEFT_OFFSET_X = -105;
    private static final double STICK_LEFT_OFFSET_Y = -40;
    private static final double EFFECT_TOP_OFFSET_X = 0;
    private static final double EFFECT_TOP_OFFSET_Y = -297;
    private static final double EFFECT_RIGHT_OFFSET_X = 557;
    private static final double EFFECT_RIGHT_OFFSET_Y = 30;
    private static final double EFFECT_BOTTOM_OFFSET_X = 0;
    private static final double EFFECT_BOTTOM_OFFSET_Y = 357;
    private static final double EFFECT_LEFT_OFFSET_X = -555;
    private static final double EFFECT_LEFT_OFFSET_Y = 30;
    private static final double ACTION_TOP_OFFSET_X = -52;
    private static final double ACTION_TOP_OFFSET_Y = -90;
    private static final double ACTION_RIGHT_OFFSET_X = 90;
    private static final double ACTION_RIGHT_OFFSET_Y = -50;
    private static final double ACTION_BOTTOM_OFFSET_X = -52;
    private static final double ACTION_BOTTOM_OFFSET_Y = 75;
    private static final double ACTION_LEFT_OFFSET_X = -105;
    private static final double ACTION_LEFT_OFFSET_Y = -50;

    private final TileImageRepository imageRepository;
    private final AudioManager audioManager = new AudioManager();
    private MultiPlayerTableState tableState;
    private final MultiPlayerTableRuntime gameModel;
    private final Runnable onBackToMenu;
    private final Map<TableSide, Image> avatarImages = new EnumMap<>(TableSide.class);
    private final Label centerTopValueLabel = new Label();
    private final Label centerRightValueLabel = new Label();
    private final Label centerBottomValueLabel = new Label();
    private final Label centerLeftValueLabel = new Label();
    private final Label centerTopWindLabel = new Label();
    private final Label centerRightWindLabel = new Label();
    private final Label centerBottomWindLabel = new Label();
    private final Label centerLeftWindLabel = new Label();
    private final Label centerPrimaryLabel = new Label();
    private final Label centerSecondaryLabel = new Label();
    private final PauseTransition scoreDiffResetTransition = new PauseTransition(Duration.seconds(3));
    private final PauseTransition aiDrawPauseTransition = new PauseTransition(Duration.millis(480));
    private final PauseTransition aiDiscardPauseTransition = new PauseTransition(Duration.millis(1500));
    private final PauseTransition localDrawPauseTransition = new PauseTransition(Duration.millis(480));
    private final PauseTransition localRiichiAutoDiscardPauseTransition = new PauseTransition(Duration.millis(650));
    private final PauseTransition resultOverlayAutoCloseTransition = new PauseTransition(Duration.seconds(5));
    private final PauseTransition drawResultScoreRevealTransition = new PauseTransition(Duration.seconds(5));
    private final PauseTransition settlementRevealDelayTransition = new PauseTransition(Duration.seconds(3));
    private final PauseTransition settlementAutoCloseTransition = new PauseTransition(Duration.seconds(10));
    private final StackPane resultOverlay = new StackPane();
    private final Region resultDimmer = new Region();
    private final StackPane resultPanel = new StackPane();
    private final Label resultTitleLabel = new Label();
    private final Label resultMethodBadge = new Label();
    private final Button resultConfirmButton = new Button("确定");
    private final VBox rankingBox = new VBox(8);
    private final VBox settlementContentBox = new VBox(16);
    private final HBox settlementHandBox = new HBox(0);
    private final HBox settlementOpenMeldsBox = new HBox(12);
    private final HBox settlementWinningTileBox = new HBox(0);
    private final HBox settlementDoraBox = new HBox(8);
    private final Label settlementHintLabel = new Label("暂不计番");
    private final VBox exhaustiveDrawTenpaiBox = new VBox(12);
    private final Pane drawResultDeskLayer = new Pane();
    private Animation resultEntranceAnimation;
    private final SettlementOverlayView settlementOverlayView;
    private int lastHandledActionSerial = -1;
    private int lastAnimatedActionSerial = -1;
    private int lastHandledQueuedVoiceSerial = -1;
    private PauseTransition localTingInfoHoldTransition;
    private HBox localTingPreviewBox;
    private HBox localTingPreviewWrapper;
    private Button currentLocalTingInfoButton;
    private boolean localTingPreviewPinned;
    private boolean localTingInfoHoldActive;
    private int hoveredSelfHandIndex = Integer.MIN_VALUE;
    private boolean hoveredSelfDrawnTile;
    private boolean chiSelectionExpanded;
    private boolean showScoreDiff;
    private boolean aiAnimationRunning;
    private boolean showOpponentHands;
    private boolean allowOpponentHandControl;
    private boolean settingsPanelVisible;
    private boolean kanSettingsSubmenuVisible;
    private boolean abortiveDrawSettingsSubmenuVisible;
    private boolean openingDealAnimationRunning;
    private Pane openingDealLayer;
    private boolean resultOverlayWasVisible;
    private boolean refreshingFromModel;
    private boolean drawResultScoreVisible;

    /**
     * 创建多人麻将桌面骨架。
     *
     * @param imageRepository 图片资源仓库
     * @param tableState 牌桌状态
     * @param onBackToMenu 返回主菜单回调
     */
    public MultiPlayerTableView(TileImageRepository imageRepository, MultiPlayerTableState tableState, Runnable onBackToMenu) {
        this.imageRepository = imageRepository;
        this.tableState = tableState;
        this.gameModel = null;
        this.onBackToMenu = onBackToMenu;
        this.wallDebugDialog = new MultiPlayerWallDebugDialog(imageRepository);
        this.settlementOverlayView = new SettlementOverlayView(imageRepository, audioManager);
        this.settlementOverlayView.setOnConfirm(this::hideSettlementOverlay);
        configureGlobalTingPreviewHoldHandlers();

        scoreDiffResetTransition.setOnFinished(event -> {
            showScoreDiff = false;
            refreshCenterPanelValues();
        });
        configureAiAnimation();
        initializeAvatarPool();
        setStyle("-fx-background-color: linear-gradient(to bottom, #29497a, #1c3157 55%, #182746);");
        buildLayout();
        refreshResultOverlay();
    }

    /**
     * 创建接入运行时模型的多人牌桌。
     *
     * @param imageRepository 图片资源
     * @param gameModel 对局模型
     * @param onBackToMenu 返回主菜单回调
     */
    public MultiPlayerTableView(TileImageRepository imageRepository, MultiPlayerTableRuntime gameModel, Runnable onBackToMenu) {
        this.imageRepository = imageRepository;
        this.gameModel = gameModel;
        this.tableState = gameModel.createTableStateSnapshot();
        this.onBackToMenu = onBackToMenu;
        this.wallDebugDialog = new MultiPlayerWallDebugDialog(imageRepository);
        this.settlementOverlayView = new SettlementOverlayView(imageRepository, audioManager);
        this.settlementOverlayView.setOnConfirm(this::hideSettlementOverlay);
        configureGlobalTingPreviewHoldHandlers();

        scoreDiffResetTransition.setOnFinished(event -> {
            showScoreDiff = false;
            refreshCenterPanelValues();
        });
        configureAiAnimation();
        initializeAvatarPool();
        setStyle("-fx-background-color: linear-gradient(to bottom, #29497a, #1c3157 55%, #182746);");
        if (shouldPlayOpeningDealAnimation()) {
            openingDealAnimationRunning = true;
            buildLayout();
            refreshResultOverlay();
            startOpeningDealAnimation();
        } else {
            buildLayout();
            refreshResultOverlay();
            playNextAiTurnIfNeeded();
        }
    }

    /**
     * 构建多人牌桌布局。
     */
    private void buildLayout() {
        getChildren().clear();
        AnchorPane designRoot = new AnchorPane();
        designRoot.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);

        Region backgroundGlow = new Region();
        backgroundGlow.setPrefSize(1500, 980);
        backgroundGlow.setStyle("-fx-background-color: radial-gradient(center 50% 48%, radius 65%, "
                + "rgba(87,124,193,0.42), rgba(24,39,70,0.0));");
        AnchorPane.setLeftAnchor(backgroundGlow, 210.0);
        AnchorPane.setTopAnchor(backgroundGlow, 40.0);

        Polygon tableOuter = createTablePolygon(1280, 820, Color.rgb(37, 66, 112, 0.96), Color.rgb(23, 39, 71, 0.72), 3.0);
        AnchorPane.setLeftAnchor(tableOuter, 320.0);
        AnchorPane.setTopAnchor(tableOuter, 115.0);

        Polygon tableInner = createTablePolygon(1110, 690, Color.rgb(44, 77, 130, 0.12), Color.rgb(18, 34, 61, 0.40), 2.0);
        AnchorPane.setLeftAnchor(tableInner, 405.0);
        AnchorPane.setTopAnchor(tableInner, 180.0);

        StackPane centerPanel = createCenterPanel();
        positionAroundTableCenter(centerPanel, 0, TABLE_CENTER_OFFSET_Y, CENTER_PANEL_WIDTH, CENTER_PANEL_HEIGHT);

        Pane riverLayer = createRiverLayer();
        positionAroundTableCenter(riverLayer, 0, TABLE_CENTER_OFFSET_Y, RIVER_LAYER_WIDTH, RIVER_LAYER_HEIGHT);

        VBox doraPanel = createDoraPanel();
        AnchorPane.setLeftAnchor(doraPanel, 18.0);
        AnchorPane.setTopAnchor(doraPanel, 38.0);

        Button backButton = createTopButton("返回");
        backButton.setOnAction(event -> {
            stopAllMultiplayerFeedback();
            onBackToMenu.run();
        });
        AnchorPane.setRightAnchor(backButton, 22.0);
        AnchorPane.setTopAnchor(backButton, 34.0);

        Button settingsButton = createTopButton("设置");
        settingsButton.setOnAction(event -> {
            settingsPanelVisible = !settingsPanelVisible;
            buildLayout();
        });
        AnchorPane.setRightAnchor(settingsButton, 122.0);
        AnchorPane.setTopAnchor(settingsButton, 34.0);

        Pane topHand = createTopHandPane(getSeat(TableSide.TOP));
        topHand.setVisible(!openingDealAnimationRunning && topHand.isManaged());
        topHand.setManaged(!openingDealAnimationRunning && topHand.isManaged());

        Pane topOpenTiles = createOpponentOpenTiles(TableSide.TOP, getSeat(TableSide.TOP));
        positionOpenTilesByHandCenter(topOpenTiles, TableSide.TOP);

        HBox selfHand = createSelfHand(getSeat(TableSide.BOTTOM));
        AnchorPane.setLeftAnchor(selfHand, HAND_BAND_LEFT_RESERVED_WIDTH + HAND_BAND_CONTENT_PADDING);
        AnchorPane.setTopAnchor(selfHand, HAND_BAND_TOP_Y);
        selfHand.setVisible(!openingDealAnimationRunning);
        selfHand.setManaged(!openingDealAnimationRunning);

        Pane actionPanel = createActionPanel();
        AnchorPane.setLeftAnchor(actionPanel, HAND_BAND_LEFT_RESERVED_WIDTH + 950.0);
        AnchorPane.setTopAnchor(actionPanel, HAND_BAND_TOP_Y - 86.0);
        actionPanel.setVisible(!openingDealAnimationRunning);
        actionPanel.setManaged(!openingDealAnimationRunning);

        Pane tingPanel = createLocalTingPanel();
        AnchorPane.setLeftAnchor(tingPanel, 0.0);
        AnchorPane.setRightAnchor(tingPanel, 0.0);
        AnchorPane.setTopAnchor(tingPanel, 0.0);
        AnchorPane.setBottomAnchor(tingPanel, 0.0);
        tingPanel.setVisible(!openingDealAnimationRunning && tingPanel.isManaged());
        tingPanel.setManaged(!openingDealAnimationRunning && tingPanel.isManaged());

        Label localFuritenLabel = createLocalFuritenLabel();
        AnchorPane.setLeftAnchor(localFuritenLabel, HAND_BAND_LEFT_RESERVED_WIDTH + HAND_BAND_CONTENT_PADDING - 86.0);
        AnchorPane.setTopAnchor(localFuritenLabel, HAND_BAND_TOP_Y + 34.0);
        localFuritenLabel.setVisible(!openingDealAnimationRunning && localFuritenLabel.isManaged());
        localFuritenLabel.setManaged(!openingDealAnimationRunning && localFuritenLabel.isManaged());

        Pane rightHand = createRightHandPane(getSeat(TableSide.RIGHT));
        rightHand.setVisible(!openingDealAnimationRunning && rightHand.isManaged());
        rightHand.setManaged(!openingDealAnimationRunning && rightHand.isManaged());

        Pane rightOpenTiles = createOpponentOpenTiles(TableSide.RIGHT, getSeat(TableSide.RIGHT));
        positionOpenTilesByHandCenter(rightOpenTiles, TableSide.RIGHT);

        Pane leftHand = createLeftHandPane(getSeat(TableSide.LEFT));
        leftHand.setVisible(!openingDealAnimationRunning && leftHand.isManaged());
        leftHand.setManaged(!openingDealAnimationRunning && leftHand.isManaged());

        Pane leftOpenTiles = createOpponentOpenTiles(TableSide.LEFT, getSeat(TableSide.LEFT));
        positionOpenTilesByHandCenter(leftOpenTiles, TableSide.LEFT);

        Pane bottomOpenTiles = createOpponentOpenTiles(TableSide.BOTTOM, getSeat(TableSide.BOTTOM));
        positionOpenTilesByHandCenter(bottomOpenTiles, TableSide.BOTTOM);

        VBox topSeat = createSeatBlock(getSeat(TableSide.TOP), Pos.CENTER);
        AnchorPane.setLeftAnchor(topSeat, 1380.0);
        AnchorPane.setTopAnchor(topSeat, 68.0);

        VBox rightSeat = createSeatBlock(getSeat(TableSide.RIGHT), Pos.CENTER);
        AnchorPane.setLeftAnchor(rightSeat, 1718.0);
        AnchorPane.setTopAnchor(rightSeat, 334.0);

        VBox selfSeat = createSeatBlock(getSeat(TableSide.BOTTOM), Pos.CENTER);
        AnchorPane.setLeftAnchor(selfSeat, HAND_BAND_LEFT_RESERVED_WIDTH + 130.0);
        AnchorPane.setTopAnchor(selfSeat, HAND_BAND_TOP_Y - 189.0);

        VBox leftSeat = createSeatBlock(getSeat(TableSide.LEFT), Pos.CENTER);
        AnchorPane.setLeftAnchor(leftSeat, 48.0);
        AnchorPane.setTopAnchor(leftSeat, 332.0);

        Pane topEffect = createSeatEffectIndicator(TableSide.TOP, getSeat(TableSide.TOP));
        positionEffectIndicatorByCenter(topEffect, TableSide.TOP);

        Pane rightEffect = createSeatEffectIndicator(TableSide.RIGHT, getSeat(TableSide.RIGHT));
        positionEffectIndicatorByCenter(rightEffect, TableSide.RIGHT);

        Pane bottomEffect = createSeatEffectIndicator(TableSide.BOTTOM, getSeat(TableSide.BOTTOM));
        positionEffectIndicatorByCenter(bottomEffect, TableSide.BOTTOM);

        Pane leftEffect = createSeatEffectIndicator(TableSide.LEFT, getSeat(TableSide.LEFT));
        positionEffectIndicatorByCenter(leftEffect, TableSide.LEFT);

        Label remainCount = new Label(String.valueOf(tableState.getRemainingCount()));
        remainCount.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 86));
        remainCount.setStyle("-fx-text-fill: rgba(255,255,255,0.85);");
        remainCount.setVisible(false);
        remainCount.setManaged(false);
        AnchorPane.setLeftAnchor(remainCount, 1440.0);
        AnchorPane.setTopAnchor(remainCount, 700.0);

        VBox settingsPanel = createSettingsPanel();
        AnchorPane.setRightAnchor(settingsPanel, 122.0);
        AnchorPane.setTopAnchor(settingsPanel, 96.0);

        designRoot.getChildren().addAll(
                backgroundGlow,
                tableOuter,
                tableInner,
                riverLayer,
                centerPanel,
                doraPanel,
                settingsButton,
                backButton,
                topHand,
                topOpenTiles,
                selfHand,
                actionPanel,
                tingPanel,
                localFuritenLabel,
                rightHand,
                rightOpenTiles,
                leftHand,
                leftOpenTiles,
                bottomOpenTiles,
                topSeat,
                rightSeat,
                selfSeat,
                leftSeat,
                topEffect,
                rightEffect,
                bottomEffect,
                leftEffect,
                remainCount,
                settingsPanel
        );

        if (openingDealAnimationRunning) {
            openingDealLayer = createOpeningDealLayer();
            designRoot.getChildren().add(openingDealLayer);
        } else {
            openingDealLayer = null;
            playLatestActionAnimation(selfHand, topHand, rightHand, leftHand, riverLayer);
            restoreSelfHandHoverState(selfHand);
        }

        Group designGroup = new Group(designRoot);
        Scale scale = new Scale();
        scale.xProperty().bind(Bindings.min(widthProperty().divide(DESIGN_WIDTH), heightProperty().divide(DESIGN_HEIGHT)));
        scale.yProperty().bind(scale.xProperty());
        designGroup.getTransforms().add(scale);

        Pane viewport = new Pane(designGroup);
        viewport.setPickOnBounds(false);

        designGroup.layoutXProperty().bind(
                Bindings.divide(
                        Bindings.subtract(widthProperty(), Bindings.multiply(DESIGN_WIDTH, scale.xProperty())),
                        2
                )
        );
        designGroup.layoutYProperty().bind(
                Bindings.divide(
                        Bindings.subtract(heightProperty(), Bindings.multiply(DESIGN_HEIGHT, scale.yProperty())),
                        2
                )
        );

        buildResultOverlay();
        getChildren().addAll(viewport, resultOverlay, settlementOverlayView);
    }

    /**
     * 配置他家行动动画。
     */
    private void configureAiAnimation() {
        aiDrawPauseTransition.setOnFinished(event -> {
            if (gameModel == null) {
                aiAnimationRunning = false;
                return;
            }
            gameModel.performPendingAiDraw();
            refreshFromModel();
            if (!gameModel.isPendingAiReadyToDiscard()) {
                aiAnimationRunning = false;
                playNextAiTurnIfNeeded();
                return;
            }
            if (allowOpponentHandControl) {
                aiAnimationRunning = false;
                return;
            }
            aiDiscardPauseTransition.playFromStart();
        });

        aiDiscardPauseTransition.setOnFinished(event -> {
            if (gameModel == null) {
                aiAnimationRunning = false;
                return;
            }
            gameModel.performPendingAiDiscard();
            refreshFromModel();
            if (gameModel.hasPendingLocalDraw()) {
                localDrawPauseTransition.playFromStart();
                return;
            }
            aiAnimationRunning = false;
            playNextAiTurnIfNeeded();
        });

        localDrawPauseTransition.setOnFinished(event -> {
            if (gameModel == null) {
                aiAnimationRunning = false;
                return;
            }
            gameModel.performPendingLocalDraw();
            refreshFromModel();
            if (gameModel.shouldAutoLocalRiichiTsumogiri()) {
                localRiichiAutoDiscardPauseTransition.playFromStart();
                return;
            }
            aiAnimationRunning = false;
            playNextAiTurnIfNeeded();
        });

        localRiichiAutoDiscardPauseTransition.setOnFinished(event -> {
            if (gameModel == null) {
                aiAnimationRunning = false;
                return;
            }
            if (gameModel.shouldAutoLocalRiichiTsumogiri()) {
                gameModel.performAutoLocalRiichiTsumogiri();
                refreshFromModel();
            }
            aiAnimationRunning = false;
            playNextAiTurnIfNeeded();
        });

        resultOverlayAutoCloseTransition.setOnFinished(event -> hideResultOverlay());
        drawResultScoreRevealTransition.setOnFinished(event -> {
            drawResultScoreVisible = true;
            refreshResultOverlay();
        });
        settlementRevealDelayTransition.setOnFinished(event -> showSettlementOverlayNow());
        settlementAutoCloseTransition.setOnFinished(event -> hideSettlementOverlay());
    }

    /**
     * 按设计稿中心为节点定位。
     *
     * @param node 目标节点
     * @param offsetX 相对中心横向偏移
     * @param offsetY 相对中心纵向偏移
     * @param width 节点宽度
     * @param height 节点高度
     */
    private void positionAroundDesignCenter(Node node, double offsetX, double offsetY, double width, double height) {
        AnchorPane.setLeftAnchor(node, (DESIGN_WIDTH - width) / 2 + offsetX);
        AnchorPane.setTopAnchor(node, (DESIGN_HEIGHT - height) / 2 + offsetY);
    }

    /**
     * 按牌桌区中心为节点定位，手牌带不参与居中计算。
     *
     * @param node 目标节点
     * @param offsetX 相对牌桌中心横向偏移
     * @param offsetY 相对牌桌中心纵向偏移
     * @param width 节点宽度
     * @param height 节点高度
     */
    private void positionAroundTableCenter(Node node, double offsetX, double offsetY, double width, double height) {
        AnchorPane.setLeftAnchor(node, (DESIGN_WIDTH - width) / 2 + offsetX);
        AnchorPane.setTopAnchor(node, (TABLE_AREA_HEIGHT - height) / 2 + offsetY);
    }

    /**
     * 按某个直角坐标系原点为节点定位。
     *
     * @param node 目标节点
     * @param origin 原点
     * @param offsetX 相对原点横向偏移
     * @param offsetY 相对原点纵向偏移
     */
    private void placeByOrigin(Node node, Point2 origin, double offsetX, double offsetY) {
        node.relocate(origin.x + offsetX, origin.y + offsetY);
    }

    /**
     * 创建类似参考图比例的桌面多边形。
     *
     * @param width 宽度
     * @param height 高度
     * @param fill 填充色
     * @param stroke 描边色
     * @param strokeWidth 描边宽度
     * @return 多边形
     */
    private Polygon createTablePolygon(double width, double height, Color fill, Color stroke, double strokeWidth) {
        double cut = width * 0.11;
        Polygon polygon = new Polygon(
                cut, 0,
                width - cut, 0,
                width, height * 0.15,
                width, height - height * 0.18,
                width - cut, height,
                cut, height,
                0, height - height * 0.18,
                0, height * 0.15
        );
        polygon.setFill(fill);
        polygon.setStroke(stroke);
        polygon.setStrokeWidth(strokeWidth);
        return polygon;
    }

    /**
     * 创建中央风盘。
     *
     * @return 风盘节点
     */
    private StackPane createCenterPanel() {
        double scale = CENTER_PANEL_SCALE;
        double coreWidth = 220 * scale;
        double coreHeight = 184 * scale;
        double panelWidth = 340 * scale;
        double panelHeight = 300 * scale;
        double coreX = (panelWidth - coreWidth) / 2;
        double coreY = (panelHeight - coreHeight) / 2;
        Point2 coreOrigin = new Point2(coreX + coreWidth / 2, coreY + coreHeight / 2);

        Polygon outer = new Polygon(
                42 * scale, 0,
                178 * scale, 0,
                220 * scale, 34 * scale,
                220 * scale, 150 * scale,
                178 * scale, 184 * scale,
                42 * scale, 184 * scale,
                0, 150 * scale,
                0, 34 * scale
        );
        outer.setFill(Color.rgb(75, 74, 90, 0.95));
        outer.setStroke(Color.rgb(39, 42, 64, 0.9));
        outer.setStrokeWidth(3);

        Polygon inner = new Polygon(
                58 * scale, 18 * scale,
                162 * scale, 18 * scale,
                196 * scale, 46 * scale,
                196 * scale, 138 * scale,
                162 * scale, 166 * scale,
                58 * scale, 166 * scale,
                24 * scale, 138 * scale,
                24 * scale, 46 * scale
        );
        inner.setFill(Color.rgb(52, 54, 74, 0.98));
        inner.setStroke(Color.rgb(129, 124, 150, 0.55));
        inner.setStrokeWidth(2);

        centerPrimaryLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 36));
        centerPrimaryLabel.setStyle("-fx-text-fill: #3dd0e2;");

        centerSecondaryLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        centerSecondaryLabel.setStyle("-fx-text-fill: rgba(191,231,241,0.86);");

        VBox textBox = new VBox(6, centerPrimaryLabel, centerSecondaryLabel);
        textBox.setAlignment(Pos.CENTER);

        PlayerSeatState bottomSeat = getSeat(TableSide.BOTTOM);
        PlayerSeatState leftSeat = getSeat(TableSide.LEFT);
        PlayerSeatState rightSeat = getSeat(TableSide.RIGHT);
        PlayerSeatState topSeat = getSeat(TableSide.TOP);

        centerTopValueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        centerTopValueLabel.setStyle("-fx-text-fill: #f3c56f;");
        centerTopValueLabel.setPrefWidth(88);
        centerTopValueLabel.setAlignment(Pos.CENTER);
        centerRightValueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        centerRightValueLabel.setStyle("-fx-text-fill: #f3c56f;");
        centerRightValueLabel.setPrefWidth(88);
        centerRightValueLabel.setAlignment(Pos.CENTER);
        centerBottomValueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        centerBottomValueLabel.setStyle("-fx-text-fill: #f3c56f;");
        centerBottomValueLabel.setPrefWidth(88);
        centerBottomValueLabel.setAlignment(Pos.CENTER);
        centerLeftValueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        centerLeftValueLabel.setStyle("-fx-text-fill: #f3c56f;");
        centerLeftValueLabel.setPrefWidth(88);
        centerLeftValueLabel.setAlignment(Pos.CENTER);

        configureWindBadge(centerBottomWindLabel, bottomSeat.getSeatWind(), TableSide.BOTTOM);
        configureWindBadge(centerLeftWindLabel, leftSeat.getSeatWind(), TableSide.LEFT);
        configureWindBadge(centerTopWindLabel, topSeat.getSeatWind(), TableSide.TOP);
        configureWindBadge(centerRightWindLabel, rightSeat.getSeatWind(), TableSide.RIGHT);

        refreshCenterPanelValues();

        StackPane corePanel = new StackPane(
                outer,
                inner,
                textBox,
                centerBottomWindLabel,
                centerLeftWindLabel,
                centerTopWindLabel,
                centerRightWindLabel
        );
        corePanel.setPrefSize(coreWidth, coreHeight);
        corePanel.setLayoutX(coreX);
        corePanel.setLayoutY(coreY);

        StackPane.setAlignment(centerBottomWindLabel, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(centerLeftWindLabel, Pos.TOP_LEFT);
        StackPane.setAlignment(centerTopWindLabel, Pos.TOP_RIGHT);
        StackPane.setAlignment(centerRightWindLabel, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(centerBottomWindLabel, new Insets(0, 0, -14, -14));
        StackPane.setMargin(centerLeftWindLabel, new Insets(-14, 0, 0, -14));
        StackPane.setMargin(centerTopWindLabel, new Insets(-14, -14, 0, 0));
        StackPane.setMargin(centerRightWindLabel, new Insets(0, -14, -14, 0));

        updateCenterValuePositions();

        Pane valueLayer = new Pane();
        valueLayer.setPrefSize(panelWidth, panelHeight);
        valueLayer.getChildren().addAll(
                centerTopValueLabel,
                centerRightValueLabel,
                centerBottomValueLabel,
                centerLeftValueLabel,
                createActionPrompt(TableSide.TOP, coreOrigin, ACTION_TOP_OFFSET_X * scale, ACTION_TOP_OFFSET_Y * scale),
                createActionPrompt(TableSide.RIGHT, coreOrigin, ACTION_RIGHT_OFFSET_X * scale, ACTION_RIGHT_OFFSET_Y * scale),
                createActionPrompt(TableSide.BOTTOM, coreOrigin, ACTION_BOTTOM_OFFSET_X * scale, ACTION_BOTTOM_OFFSET_Y * scale),
                createActionPrompt(TableSide.LEFT, coreOrigin, ACTION_LEFT_OFFSET_X * scale, ACTION_LEFT_OFFSET_Y * scale),
                createRiichiStick(TableSide.TOP, coreOrigin, STICK_TOP_OFFSET_X * scale, STICK_TOP_OFFSET_Y * scale),
                createRiichiStick(TableSide.RIGHT, coreOrigin, STICK_RIGHT_OFFSET_X * scale, STICK_RIGHT_OFFSET_Y * scale),
                createRiichiStick(TableSide.BOTTOM, coreOrigin, STICK_BOTTOM_OFFSET_X * scale, STICK_BOTTOM_OFFSET_Y * scale),
                createRiichiStick(TableSide.LEFT, coreOrigin, STICK_LEFT_OFFSET_X * scale, STICK_LEFT_OFFSET_Y * scale)
        );

        Pane content = new Pane();
        content.setPrefSize(panelWidth, panelHeight);
        content.getChildren().addAll(corePanel, valueLayer);

        StackPane panel = new StackPane(content);
        panel.setPrefSize(panelWidth, panelHeight);
        panel.setOnMouseClicked(event -> showScoreDiffTemporarily());
        return panel;
    }

    /**
     * 创建牌河层。
     *
     * @return 牌河容器
     */
    private Pane createRiverLayer() {
        Pane layer = new Pane();
        layer.setPrefSize(760, 560);
        Point2 riverOrigin = new Point2(RIVER_LAYER_WIDTH / 2, RIVER_LAYER_HEIGHT / 2);

        Pane topRiver = createRiverBox(getSeat(TableSide.TOP), TableSide.TOP);
        placeByOrigin(topRiver, riverOrigin, RIVER_TOP_OFFSET_X, RIVER_TOP_OFFSET_Y);

        Pane rightRiver = createRiverBox(getSeat(TableSide.RIGHT), TableSide.RIGHT);
        placeByOrigin(rightRiver, riverOrigin, RIVER_RIGHT_OFFSET_X, RIVER_RIGHT_OFFSET_Y);

        Pane bottomRiver = createRiverBox(getSeat(TableSide.BOTTOM), TableSide.BOTTOM);
        placeByOrigin(bottomRiver, riverOrigin, RIVER_BOTTOM_OFFSET_X, RIVER_BOTTOM_OFFSET_Y);

        Pane leftRiver = createRiverBox(getSeat(TableSide.LEFT), TableSide.LEFT);
        placeByOrigin(leftRiver, riverOrigin, RIVER_LEFT_OFFSET_X, RIVER_LEFT_OFFSET_Y);

        layer.getChildren().addAll(topRiver, rightRiver, bottomRiver, leftRiver);
        return layer;
    }

    /**
     * 创建单个牌河文本框。
     *
     * @param seat 座位
     * @param side 相对方位
     * @return 牌河
     */
    private Pane createRiverBox(PlayerSeatState seat, TableSide side) {
        Pane riverBox = new Pane();
        int riverRows = resolveRiverRowCount(seat);
        double slotWidth = isHorizontalRiver(side) ? RIVER_TILE_WIDTH : RIVER_TILE_HEIGHT;
        double slotHeight = isHorizontalRiver(side) ? RIVER_TILE_HEIGHT : RIVER_TILE_WIDTH;
        double boxWidth = slotWidth * (isHorizontalRiver(side) ? RIVER_COLUMNS : riverRows);
        double boxHeight = slotHeight * (isHorizontalRiver(side) ? riverRows : RIVER_COLUMNS);
        riverBox.setPrefSize(boxWidth, boxHeight);

        List<Integer> riverTiles = seat.getRiverTiles();
        for (int i = 0; i < riverTiles.size(); i++) {
            int localCol = i % RIVER_COLUMNS;
            int localRow = i / RIVER_COLUMNS;
            if (localRow >= riverRows) {
                break;
            }
            boolean riichiTile = seat.getRiichiTileIndex() == i;
            StackPane tileNode = createRiverTileNode(riverTiles.get(i), riichiTile, side);
            double localX = localCol * RIVER_TILE_WIDTH + resolveRiichiRowShift(seat, localRow, localCol);
            double localY = localRow * RIVER_TILE_HEIGHT;
            SlotPosition slot = resolveRiverSlot(
                    side,
                    localX,
                    localY,
                    tileNode.getPrefWidth(),
                    tileNode.getPrefHeight(),
                    boxWidth,
                    boxHeight
            );
            double riichiOffsetX = riichiTile ? resolveRiichiTileOffsetX(side) : 0;
            tileNode.relocate(slot.pixelX + riichiOffsetX, slot.pixelY);
            riverBox.getChildren().add(tileNode);
        }
        return riverBox;
    }

    private int resolveRiverRowCount(PlayerSeatState seat) {
        int tileCount = seat == null ? 0 : seat.getRiverTiles().size();
        int requiredRows = (int) Math.ceil(tileCount / (double) RIVER_COLUMNS);
        return Math.max(RIVER_BASE_ROWS, Math.min(RIVER_MAX_ROWS, requiredRows));
    }

    private double resolveRiichiTileOffsetX(TableSide side) {
        return switch (side) {
            case TOP -> 10;
            case RIGHT -> 0;
            default -> -10;
        };
    }

    /**
     * 创建牌河单张牌节点。
     *
     * @param tile 牌值
     * @param riichiTile 是否为立直横置牌
     * @param side 相对方位
     * @return 图片节点
     */
    private StackPane createRiverTileNode(int tile, boolean riichiTile, TableSide side) {
        ImageView tileView = new ImageView(imageRepository.getTileImage(tile));
        tileView.setFitWidth(RIVER_TILE_WIDTH);
        tileView.setFitHeight(RIVER_TILE_HEIGHT);
        tileView.setPreserveRatio(true);
        tileView.setRotate(resolveRiverTileRotation(side, riichiTile));

        double slotWidth = riichiTile && isHorizontalRiver(side) ? RIVER_TILE_HEIGHT + RIICHI_RIVER_EXTRA_SPAN : (isHorizontalRiver(side) ? RIVER_TILE_WIDTH : RIVER_TILE_HEIGHT);
        double slotHeight = riichiTile && !isHorizontalRiver(side) ? RIVER_TILE_WIDTH + RIICHI_RIVER_EXTRA_SPAN : (isHorizontalRiver(side) ? RIVER_TILE_HEIGHT : RIVER_TILE_WIDTH);
        StackPane wrapper = new StackPane(tileView);
        wrapper.setPrefSize(slotWidth, slotHeight);
        wrapper.setMinSize(slotWidth, slotHeight);
        wrapper.setMaxSize(slotWidth, slotHeight);
        return wrapper;
    }

    /**
     * 创建风位角标。
     *
     * @param text 风位文本
     * @param color 背景色
     * @return 标签
     */
    private Label createWindBadge(String text, String color, double rotation) {
        Label label = new Label(text);
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        label.setStyle("-fx-background-color: " + color + "; -fx-text-fill: #f7ead1; "
                + "-fx-background-radius: 14; -fx-padding: 7 14 7 14; "
                + "-fx-border-color: rgba(20,21,36,0.8); -fx-border-width: 2; -fx-border-radius: 14;");
        label.setRotate(rotation);
        return label;
    }

    /**
     * 刷新固定门风组件的内容与样式。
     *
     * @param label 固定位置的门风组件
     * @param wind 当前显示门风
     * @param side 固定方位
     */
    private void configureWindBadge(Label label, Wind wind, TableSide side) {
        label.setText(wind.getDisplayName());
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 22));
        label.setStyle("-fx-background-color: " + resolveWindBadgeColor(wind) + "; -fx-text-fill: #f7ead1; "
                + "-fx-background-radius: 14; -fx-padding: 7 14 7 14; "
                + "-fx-border-color: rgba(20,21,36,0.8); -fx-border-width: 2; -fx-border-radius: 14;");
        label.setRotate(resolveSideRotation(side));
    }

    /**
     * 创建左上角宝牌信息框。
     *
     * @return 宝牌信息框
     */
    private VBox createDoraPanel() {
        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);

        int visibleIndicators = Math.min(tableState.getVisibleDoraIndicators().size(), 5);
        for (int i = 0; i < visibleIndicators; i++) {
            ImageView indicator = new ImageView(imageRepository.getTileImage(tableState.getVisibleDoraIndicators().get(i)));
            indicator.setFitWidth(50);
            indicator.setFitHeight(74);
            indicator.setPreserveRatio(true);
            topRow.getChildren().add(indicator);
        }

        for (int i = visibleIndicators; i < 5; i++) {
            ImageView back = new ImageView(imageRepository.getBackImage());
            back.setFitWidth(50);
            back.setFitHeight(74);
            back.setPreserveRatio(true);
            topRow.getChildren().add(back);
        }

        Label matchLabel = new Label(tableState.getMatchLabel());
        matchLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        matchLabel.setStyle("-fx-text-fill: #efc56f;");

        Label counterLabel = new Label("本场：" + tableState.getHonbaCount() + " | 供托：" + tableState.getKyotakuCount());
        counterLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
        counterLabel.setStyle("-fx-text-fill: rgba(220,228,244,0.75);");

        VBox panel = new VBox(8, topRow, matchLabel, counterLabel);
        panel.setPadding(new Insets(14, 16, 14, 16));
        panel.setStyle("-fx-background-color: rgba(12,18,35,0.82); -fx-background-radius: 18; "
                + "-fx-border-color: rgba(214,156,71,0.72); -fx-border-width: 2; -fx-border-radius: 18;");
        return panel;
    }

    /**
     * 创建顶部按钮。
     *
     * @param text 按钮文字
     * @return 按钮
     */
    private Button createTopButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        button.setStyle("-fx-background-color: rgba(26,36,67,0.88); -fx-text-fill: #d9c49a; "
                + "-fx-background-radius: 12; -fx-border-color: #5568a8; -fx-border-width: 2; "
                + "-fx-border-radius: 12;");
        button.setPrefSize(86, 56);
        return button;
    }

    /**
     * 创建本家动作按钮区。
     *
     * @return 动作面板
     */
    private Pane createActionPanel() {
        HBox panel = new HBox(18);
        panel.setAlignment(Pos.CENTER_LEFT);
        if (gameModel == null || gameModel.isShowcaseModeEnabled()) {
            panel.setVisible(false);
            panel.setManaged(false);
            return panel;
        }

        GameAction[] order = {
                GameAction.SKIP, GameAction.CHI, GameAction.PON,
                GameAction.GANG, GameAction.RIICHI, GameAction.CANCEL_RIICHI, GameAction.RON, GameAction.TSUMO, GameAction.ABORTIVE_DRAW
        };
        for (GameAction action : order) {
            if (!gameModel.isActionVisible(action)) {
                continue;
            }
            if (action == GameAction.CHI) {
                List<List<Integer>> chiPatterns = gameModel.getPendingChiPatterns();
                if (chiPatterns.size() > 1) {
                    if (!chiSelectionExpanded) {
                        panel.getChildren().add(createActionButton(action.getLabel(), action, () -> {
                            chiSelectionExpanded = true;
                            refreshFromModel();
                        }));
                    } else {
                        for (List<Integer> chiPattern : chiPatterns) {
                            panel.getChildren().add(createActionButton(buildChiActionLabel(chiPattern), action, () -> {
                                chiSelectionExpanded = false;
                                gameModel.performPendingChi(chiPattern);
                                refreshFromModel();
                                playNextAiTurnIfNeeded();
                            }));
                        }
                        panel.getChildren().add(createActionButton("返回", GameAction.SKIP, () -> {
                            chiSelectionExpanded = false;
                            refreshFromModel();
                        }));
                    }
                    continue;
                }
            }
            panel.getChildren().add(createActionButton(action.getLabel(), action, () -> {
                if (action != GameAction.CHI) {
                    chiSelectionExpanded = false;
                }
                gameModel.performAction(action);
                refreshFromModel();
                playNextAiTurnIfNeeded();
            }));
        }

        panel.setVisible(!panel.getChildren().isEmpty());
        panel.setManaged(!panel.getChildren().isEmpty());
        return panel;
    }

    private Button createActionButton(String label, GameAction action, Runnable onClick) {
        Button button = new Button(label);
        button.setPrefWidth(176);
        button.setPrefHeight(67);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 26));
        button.setStyle(buildActionButtonStyle(action));
        button.setOnAction(event -> {
            if (aiAnimationRunning || gameModel == null) {
                return;
            }
            onClick.run();
        });
        return button;
    }

    private String buildChiActionLabel(List<Integer> chiPattern) {
        if (chiPattern == null || chiPattern.size() != 2) {
            return GameAction.CHI.getLabel();
        }
        return "" + (chiPattern.get(0) % 10) + (chiPattern.get(1) % 10);
    }

    /**
     * 创建多人模式下本家的听牌提示区域。
     *
     * @return 听牌提示区域
     */
    private Pane createLocalTingPanel() {
        AnchorPane panel = new AnchorPane();
        panel.setPickOnBounds(false);
        panel.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        currentLocalTingInfoButton = null;
        boolean previewPinned = localTingPreviewPinned;
        localTingPreviewBox = null;
        localTingPreviewWrapper = null;
        localTingPreviewPinned = previewPinned;

        if (gameModel == null) {
            panel.setVisible(false);
            panel.setManaged(false);
            return panel;
        }

        List<Integer> tingTiles = gameModel.getLocalCurrentTingTiles();
        boolean shouldShowButton = !gameModel.isLocalTurn() && !tingTiles.isEmpty();
        Button tingInfoButton = null;
        if (shouldShowButton) {
            tingInfoButton = new Button("!");
            tingInfoButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
            tingInfoButton.setPrefSize(28, 28);
            tingInfoButton.setStyle("-fx-background-color: #f2e6bf; -fx-text-fill: #6a4a17; "
                    + "-fx-background-radius: 14; -fx-border-color: #9b7b35; -fx-border-width: 1.5; "
                    + "-fx-border-radius: 14;");
            currentLocalTingInfoButton = tingInfoButton;
        }

        HBox previewBox = new HBox(10);
        previewBox.setAlignment(Pos.CENTER);
        previewBox.setPadding(new Insets(10, 14, 10, 14));
        previewBox.setStyle("-fx-background-color: rgba(40,86,148,0.75); "
                + "-fx-background-radius: 14; -fx-border-radius: 14; "
                + "-fx-border-color: rgba(210,229,255,0.75); -fx-border-width: 1.5;");
        previewBox.setVisible(false);
        previewBox.setManaged(false);

        HBox previewWrapper = new HBox(previewBox);
        previewWrapper.setAlignment(Pos.CENTER);
        previewWrapper.setVisible(false);
        previewWrapper.setManaged(false);
        previewWrapper.setMouseTransparent(true);
        previewWrapper.setPrefWidth(DESIGN_WIDTH);

        localTingPreviewBox = previewBox;
        localTingPreviewWrapper = previewWrapper;

        if (localTingInfoHoldActive && !tingTiles.isEmpty()) {
            localTingPreviewPinned = true;
            populateCurrentLocalTingPreview(localTingPreviewBox, localTingPreviewWrapper, tingTiles, gameModel.isLocalCurrentTingFuriten());
        }

        if (tingInfoButton != null) {
            Button currentButton = tingInfoButton;
            tingInfoButton.setOnMousePressed(event -> beginLocalTingInfoHoldPreview(tingTiles));
            tingInfoButton.setOnMouseEntered(event -> currentLocalTingInfoButton = currentButton);
            tingInfoButton.focusedProperty().addListener((obs, oldValue, focused) -> {
                if (!focused && !refreshingFromModel && !localTingInfoHoldActive) {
                    cancelLocalTingInfoHoldPreview();
                }
            });
        }

        Point2 center = resolveCenterPanelCenter();
        double previewTop = center.y + CENTER_PANEL_HEIGHT / 2.0 + 32;
        double buttonLeft = DESIGN_WIDTH * 0.95 - 14;
        double buttonTop = DESIGN_HEIGHT * 0.90 - 14;

        if (tingInfoButton != null) {
            AnchorPane.setLeftAnchor(tingInfoButton, buttonLeft);
            AnchorPane.setTopAnchor(tingInfoButton, buttonTop);
        }
        AnchorPane.setLeftAnchor(previewWrapper, 0.0);
        AnchorPane.setRightAnchor(previewWrapper, 0.0);
        AnchorPane.setTopAnchor(previewWrapper, previewTop);

        if (tingInfoButton != null) {
            panel.getChildren().add(tingInfoButton);
        }
        panel.getChildren().add(previewWrapper);
        panel.setVisible(true);
        panel.setManaged(true);
        return panel;
    }

    private Label createLocalFuritenLabel() {
        Label label = new Label("振听");
        boolean visible = gameModel != null && gameModel.isLocalCurrentTingFuriten();
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 26));
        label.setStyle("-fx-text-fill: #ffe16b; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.62), 10, 0.25, 0, 2);");
        label.setVisible(visible);
        label.setManaged(visible);
        return label;
    }

    /**
     * 填充多人模式下的听牌提示内容。
     *
     * @param previewBox 内容框
     * @param previewWrapper 外层包裹
     * @param winningTiles 真正可和的听牌
     * @param noYaku 是否无役
     * @param furiten 是否振听
     */
    private void populateLocalTingPreview(HBox previewBox, HBox previewWrapper, List<Integer> winningTiles, boolean noYaku, boolean furiten) {
        previewBox.getChildren().clear();

        if (noYaku) {
            Label noYakuLabel = new Label("无役");
            noYakuLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
            noYakuLabel.setStyle("-fx-text-fill: #f5f9ff;");
            previewBox.getChildren().add(noYakuLabel);
        } else {
            if (furiten) {
                Label furitenTitle = new Label("振听");
                furitenTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
                furitenTitle.setStyle("-fx-text-fill: #ffd36a;");
                previewBox.getChildren().add(furitenTitle);
            }

            Label title = new Label("听牌");
            title.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
            title.setStyle("-fx-text-fill: #f5f9ff;");
            previewBox.getChildren().add(title);

            for (int tile : winningTiles) {
                VBox tileInfoBox = new VBox(2);
                tileInfoBox.setAlignment(Pos.CENTER);

                ImageView imageView = new ImageView(imageRepository.getTileImage(tile));
                imageView.setFitWidth(TING_PREVIEW_TILE_WIDTH);
                imageView.setFitHeight(TING_PREVIEW_TILE_HEIGHT);
                imageView.setPreserveRatio(false);

                Label remainingLabel = new Label("余" + gameModel.getLocalVisibleRemainingCount(tile));
                remainingLabel.setFont(Font.font("Microsoft YaHei", 10));
                remainingLabel.setStyle("-fx-text-fill: #f5f9ff;");

                tileInfoBox.getChildren().addAll(imageView, remainingLabel);
                previewBox.getChildren().add(tileInfoBox);
            }
        }

        previewBox.setVisible(true);
        previewBox.setManaged(true);
        previewWrapper.setVisible(true);
        previewWrapper.setManaged(true);
    }

    private void populateCurrentLocalTingPreview(HBox previewBox, HBox previewWrapper, List<Integer> tingTiles, boolean furiten) {
        previewBox.getChildren().clear();
        for (int tile : tingTiles) {
            previewBox.getChildren().add(createTingPreviewTileInfo(
                    tile,
                    gameModel.doesLocalCurrentTingTileHaveYaku(tile),
                    gameModel.isLocalCurrentTingTileFuriten(tile),
                    gameModel.getLocalVisibleRemainingCount(tile)
            ));
        }

        previewBox.setVisible(true);
        previewBox.setManaged(true);
        previewWrapper.setVisible(true);
        previewWrapper.setManaged(true);
    }

    /**
     * 隐藏多人模式下的听牌提示框。
     *
     * @param previewBox 内容框
     * @param previewWrapper 外层包裹
     */
    private void hideLocalTingPreview(HBox previewBox, HBox previewWrapper) {
        previewBox.setVisible(false);
        previewBox.setManaged(false);
        previewWrapper.setVisible(false);
        previewWrapper.setManaged(false);
    }

    private void beginLocalTingInfoHoldPreview(List<Integer> tingTiles) {
        if (localTingInfoHoldTransition != null) {
            localTingInfoHoldTransition.stop();
            localTingInfoHoldTransition = null;
        }
        localTingInfoHoldActive = true;
        localTingPreviewPinned = false;
        hideCurrentLocalTingPreview();
        if (tingTiles == null || tingTiles.isEmpty() || localTingPreviewBox == null || localTingPreviewWrapper == null || gameModel == null) {
            return;
        }
        localTingInfoHoldTransition = new PauseTransition(Duration.millis(180));
        localTingInfoHoldTransition.setOnFinished(event -> {
            localTingInfoHoldTransition = null;
            if (!localTingInfoHoldActive || localTingPreviewBox == null || localTingPreviewWrapper == null || gameModel == null) {
                return;
            }
            localTingPreviewPinned = true;
            populateCurrentLocalTingPreview(localTingPreviewBox, localTingPreviewWrapper, tingTiles, gameModel.isLocalCurrentTingFuriten());
        });
        localTingInfoHoldTransition.playFromStart();
    }

    private void cancelLocalTingInfoHoldPreview() {
        localTingInfoHoldActive = false;
        localTingPreviewPinned = false;
        if (localTingInfoHoldTransition != null) {
            localTingInfoHoldTransition.stop();
            localTingInfoHoldTransition = null;
        }
        hideCurrentLocalTingPreview();
    }

    private void configureGlobalTingPreviewHoldHandlers() {
        addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (localTingInfoHoldActive) {
                cancelLocalTingInfoHoldPreview();
            }
        });
        addEventFilter(MouseEvent.MOUSE_MOVED, this::handleGlobalTingPreviewPointerMove);
        addEventFilter(MouseEvent.MOUSE_DRAGGED, this::handleGlobalTingPreviewPointerMove);
    }

    private void handleGlobalTingPreviewPointerMove(MouseEvent event) {
        if (!localTingInfoHoldActive || refreshingFromModel || currentLocalTingInfoButton == null || getScene() == null) {
            return;
        }
        Bounds sceneBounds = currentLocalTingInfoButton.localToScene(currentLocalTingInfoButton.getBoundsInLocal());
        if (sceneBounds == null) {
            return;
        }
        if (!sceneBounds.contains(event.getSceneX(), event.getSceneY())) {
            cancelLocalTingInfoHoldPreview();
        }
    }

    private String buildActionButtonStyle(GameAction action) {
        String backgroundColor = switch (action) {
            case CHI -> "#b8ddb0";
            case PON -> "#a9cfee";
            case GANG -> "#ccb7e8";
            case SKIP -> "#a8a8a8";
            case RON, TSUMO -> "#d86b6b";
            case RIICHI -> "#d7b36a";
            case CANCEL_RIICHI -> "#7f95c7";
            case ABORTIVE_DRAW -> "#56356f";
        };
        String textColor = action == GameAction.ABORTIVE_DRAW ? "#f7efff" : "#2f2418";
        return "-fx-background-color: " + backgroundColor + "; -fx-text-fill: " + textColor
                + "; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 26px;";
    }

    /**
     * 创建设置面板。
     *
     * @return 设置面板
     */
    private VBox createSettingsPanel() {
        VBox panel = new VBox(12);
        panel.setVisible(settingsPanelVisible);
        panel.setManaged(settingsPanelVisible);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: rgba(15,22,40,0.92); -fx-background-radius: 14; "
                + "-fx-border-color: rgba(92,109,170,0.85); -fx-border-width: 2; -fx-border-radius: 14;");

        if (kanSettingsSubmenuVisible && gameModel != null && tableState.getVariant() == MahjongVariant.RIICHI) {
            Button backButton = createSettingsActionButton("返回设置");
            backButton.setOnAction(event -> {
                kanSettingsSubmenuVisible = false;
                buildLayout();
            });

            Label fixedRuleLabel = new Label("改变听牌：固定开启");
            fixedRuleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
            fixedRuleLabel.setWrapText(true);
            fixedRuleLabel.setTextFill(Color.web("#efe3c5"));
            fixedRuleLabel.setStyle("-fx-background-color: rgba(39,53,96,0.55); -fx-background-radius: 10; "
                    + "-fx-padding: 10 12 10 12;");
            fixedRuleLabel.setPrefWidth(204);

            Button handShapeButton = createSettingsActionButton(
                    gameModel.isRiichiKanHandShapeRuleEnabled() ? "改变手牌形状：开" : "改变手牌形状：关"
            );
            handShapeButton.setOnAction(event -> {
                gameModel.toggleRiichiKanHandShapeRuleEnabled();
                buildLayout();
            });

            Button waitShapeButton = createSettingsActionButton(
                    gameModel.isRiichiKanWaitShapeRuleEnabled() ? "改变听牌形状：开" : "改变听牌形状：关"
            );
            waitShapeButton.setOnAction(event -> {
                gameModel.toggleRiichiKanWaitShapeRuleEnabled();
                buildLayout();
            });

            Button sokanButton = createSettingsActionButton(
                    gameModel.isRiichiKanSokanRuleEnabled() ? "送杠：开" : "送杠：关"
            );
            sokanButton.setOnAction(event -> {
                gameModel.toggleRiichiKanSokanRuleEnabled();
                buildLayout();
            });

            panel.getChildren().addAll(backButton, fixedRuleLabel, handShapeButton, waitShapeButton, sokanButton);
            return panel;
        }

        if (abortiveDrawSettingsSubmenuVisible && gameModel != null && tableState.getVariant() == MahjongVariant.RIICHI) {
            Button backButton = createSettingsActionButton("返回设置");
            backButton.setOnAction(event -> {
                abortiveDrawSettingsSubmenuVisible = false;
                buildLayout();
            });

            Button kyuushuButton = createSettingsActionButton(
                    gameModel.isAbortiveDrawKyuushuukyuuhaiEnabled() ? "九种九牌：开" : "九种九牌：关"
            );
            kyuushuButton.setOnAction(event -> {
                gameModel.toggleAbortiveDrawKyuushuukyuuhaiEnabled();
                buildLayout();
            });

            Button suufonButton = createSettingsActionButton(
                    gameModel.isAbortiveDrawSuufonRendaEnabled() ? "四风连打：开" : "四风连打：关"
            );
            suufonButton.setOnAction(event -> {
                gameModel.toggleAbortiveDrawSuufonRendaEnabled();
                buildLayout();
            });

            Button suukaikanButton = createSettingsActionButton(
                    gameModel.isAbortiveDrawSuukaikanEnabled() ? "四杠散了：开" : "四杠散了：关"
            );
            suukaikanButton.setOnAction(event -> {
                gameModel.toggleAbortiveDrawSuukaikanEnabled();
                buildLayout();
            });

            Button suuchaRiichiButton = createSettingsActionButton(
                    gameModel.isAbortiveDrawSuuchaRiichiEnabled() ? "四家立直：开" : "四家立直：关"
            );
            suuchaRiichiButton.setOnAction(event -> {
                gameModel.toggleAbortiveDrawSuuchaRiichiEnabled();
                buildLayout();
            });

            Button sanchahouButton = createSettingsActionButton(
                    gameModel.isAbortiveDrawSanchahouEnabled() ? "三家和了：开" : "三家和了：关"
            );
            sanchahouButton.setOnAction(event -> {
                gameModel.toggleAbortiveDrawSanchahouEnabled();
                buildLayout();
            });

            panel.getChildren().addAll(backButton, kyuushuButton, suufonButton, suukaikanButton, suuchaRiichiButton, sanchahouButton);
            return panel;
        }

        Button toggleOpponentHands = createSettingsActionButton(showOpponentHands ? "显示他家手牌：开" : "显示他家手牌：关");
        toggleOpponentHands.setOnAction(event -> {
            showOpponentHands = !showOpponentHands;
            buildLayout();
        });

        Button toggleOpponentControl = createSettingsActionButton(allowOpponentHandControl ? "控制他家手牌：开" : "控制他家手牌：关");
        toggleOpponentControl.setDisable(gameModel == null);
        toggleOpponentControl.setOnAction(event -> {
            allowOpponentHandControl = !allowOpponentHandControl;
            buildLayout();
        });

        Button debugWallButton = createSettingsActionButton("牌山调试");
        debugWallButton.setDisable(gameModel == null);
        debugWallButton.setOnAction(event -> openDebugSetupDialog());

        Button inspectWallButton = createSettingsActionButton("查看牌山");
        inspectWallButton.setDisable(gameModel == null);
        inspectWallButton.setOnAction(event -> openWallDebugDialog());

        panel.getChildren().addAll(toggleOpponentHands, toggleOpponentControl, debugWallButton, inspectWallButton);

        if (gameModel != null && tableState.getVariant() == MahjongVariant.RIICHI) {
            Button abortiveDrawSettingsButton = createSettingsActionButton("流局设置");
            abortiveDrawSettingsButton.setOnAction(event -> {
                abortiveDrawSettingsSubmenuVisible = true;
                buildLayout();
            });
            panel.getChildren().add(abortiveDrawSettingsButton);

            Button riichiKanSettingsButton = createSettingsActionButton("暗杠设置");
            riichiKanSettingsButton.setOnAction(event -> {
                kanSettingsSubmenuVisible = true;
                buildLayout();
            });
            panel.getChildren().add(riichiKanSettingsButton);
        }

        if (gameModel != null && tableState.getVariant() == MahjongVariant.RIICHI) {
            Button toggleBustButton = createSettingsActionButton(gameModel.isBustEnabled() ? "击飞结算：开" : "击飞结算：关");
            toggleBustButton.setOnAction(event -> {
                gameModel.toggleBustEnabled();
                buildLayout();
            });
            panel.getChildren().add(toggleBustButton);
        }
        return panel;
    }

    private Button createSettingsActionButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 17));
        button.setStyle("-fx-background-color: rgba(39,53,96,0.94); -fx-text-fill: #efe3c5; "
                + "-fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-border-color: rgba(124,147,224,0.85); -fx-border-width: 1.5;");
        button.setPrefWidth(204);
        return button;
    }

    /**
     * 打开多人牌山调试设置。
     */
    private void openDebugSetupDialog() {
        if (gameModel == null) {
            return;
        }
        MultiPlayerDebugSetupDialog.DebugSetupResult result =
                debugSetupDialog.show(getScene() == null ? null : getScene().getWindow());
        if (result == null) {
            return;
        }
        gameModel.startDebugGame(result.getDebugHands(), result.getDebugWall(), result.getDebugDeadWall());
        refreshFromModel();
        playNextAiTurnIfNeeded();
    }

    private void openWallDebugDialog() {
        if (gameModel == null) {
            return;
        }
        wallDebugDialog.show(
                getScene() == null ? null : getScene().getWindow(),
                gameModel.createWallDebugSnapshot()
        );
    }

    /**
     * 创建右下角调试面板。
     *
     * @return 调试面板
     */
    private VBox createDebugPanel() {
        VBox panel = new VBox(8);
        panel.setVisible(gameModel != null);
        panel.setManaged(gameModel != null);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: rgba(15,22,40,0.82); -fx-background-radius: 14; "
                + "-fx-border-color: rgba(92,109,170,0.72); -fx-border-width: 1.5; -fx-border-radius: 14;");

        if (gameModel == null) {
            return panel;
        }

        for (TableSide side : List.of(TableSide.TOP, TableSide.RIGHT, TableSide.LEFT)) {
            PlayerSeatState seat = getSeat(side);
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_RIGHT);

            Label label = new Label(seat.getName() + ":");
            label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
            label.setStyle("-fx-text-fill: #efe3c5;");
            label.setPrefWidth(84);

            Button meldButton = new Button("鸣牌");
            meldButton.setPrefWidth(58);
            meldButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 10));
            meldButton.setStyle("-fx-background-color: #b8ddb0; -fx-text-fill: #2f2418; -fx-background-radius: 8;");
            meldButton.setOnAction(event -> {
                gameModel.debugSimulateOpponentMeld(side);
                refreshFromModel();
            });

            Button riichiButton = new Button("立直");
            riichiButton.setPrefWidth(58);
            riichiButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 10));
            riichiButton.setStyle("-fx-background-color: #d7b36a; -fx-text-fill: #2f2418; -fx-background-radius: 8;");
            riichiButton.setOnAction(event -> {
                gameModel.debugSimulateOpponentRiichi(side);
                refreshFromModel();
            });

            row.getChildren().addAll(label, meldButton, riichiButton);
            panel.getChildren().add(row);
        }
        return panel;
    }

    /**
     * 创建玩家座位信息块。
     *
     * @param seat 座位状态
     * @param alignment 对齐方式
     * @return 信息块
     */
    private VBox createSeatBlock(PlayerSeatState seat, Pos alignment) {
        Label nameLabel = new Label(seat.getName());
        nameLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
        nameLabel.setStyle("-fx-text-fill: #f5ead1;");

        VBox box = new VBox(8);
        box.setAlignment(alignment);
        box.getChildren().addAll(createAvatarNode(seat), createNamePlate(nameLabel));
        return box;
    }

    /**
     * 创建昵称底板。
     *
     * @param label 昵称标签
     * @return 底板节点
     */
    private StackPane createNamePlate(Label label) {
        StackPane plate = new StackPane(label);
        plate.setPadding(new Insets(4, 18, 4, 18));
        plate.setStyle("-fx-background-color: rgba(18,25,47,0.78); -fx-background-radius: 10;");
        return plate;
    }

    /**
     * 创建靠内侧的效果提示组件。
     *
     * @param side 方位
     * @param seat 座位状态
     * @return 提示组件
     */
    private Pane createSeatEffectIndicator(TableSide side, PlayerSeatState seat) {
        StackPane box = new StackPane();
        box.setPrefSize(side == TableSide.BOTTOM ? 360 : 260, side == TableSide.BOTTOM ? 136 : 104);
        boolean placeholder = seat.getTitle() == null || seat.getTitle().isBlank();
        if (placeholder && !DEBUG_ALWAYS_SHOW_DECORATIONS) {
            box.setVisible(false);
            box.setManaged(false);
            return box;
        }

        Label label = new Label(placeholder ? "提示" : seat.getTitle());
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 72));
        label.setStyle("-fx-text-fill: #fff1c7; -fx-background-color: transparent; "
                + "-fx-padding: 4 12 4 12;");
        label.setAlignment(Pos.CENTER);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setOpacity(placeholder ? 0.35 : 1.0);
        box.getChildren().add(label);
        box.setScaleX(1.0);
        box.setScaleY(1.0);
        box.setOpacity(1.0);

        if (placeholder) {
            return box;
        }

        ScaleTransition shrink = new ScaleTransition(Duration.millis(500), box);
        shrink.setFromX(1.0);
        shrink.setFromY(1.0);
        shrink.setToX(0.82);
        shrink.setToY(0.82);

        PauseTransition hold = new PauseTransition(Duration.millis(1500));

        ScaleTransition expand = new ScaleTransition(Duration.millis(500), box);
        expand.setFromX(0.82);
        expand.setFromY(0.82);
        expand.setToX(1.18);
        expand.setToY(1.18);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), box);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        ParallelTransition finish = new ParallelTransition(expand, fadeOut);
        SequentialTransition sequence = new SequentialTransition(shrink, hold, finish);
        sequence.setOnFinished(event -> {
            box.setVisible(false);
            box.setManaged(false);
        });
        sequence.play();
        return box;
    }

    /**
     * 创建顶部横向手牌。
     *
     * @param count 张数
     * @param rotation 旋转角度
     * @param width 宽度
     * @param height 高度
     * @param gap 间距
     * @return 容器
     */
    /**
     * 创建自家手牌区域。
     *
     * @return 容器
     */
    private HBox createSelfHand(PlayerSeatState seat) {
        HBox box = new HBox(-2);
        box.setAlignment(Pos.CENTER_LEFT);
        List<Integer> tiles = seat.getVisibleTiles();
        int concealedCount = seat.hasDrawnTile() ? Math.max(0, tiles.size() - 1) : tiles.size();
        boolean localTurn = gameModel == null || gameModel.isLocalTurn();
        for (int i = 0; i < concealedCount; i++) {
            boolean selectable = localTurn && (gameModel == null || gameModel.isLocalRiichiDiscardOption(i, false));
            box.getChildren().add(createSelfTileView(tiles.get(i), i, false, selectable));
        }

        if (seat.hasDrawnTile() && tiles.size() > concealedCount) {
            Region spacer = new Region();
            spacer.setPrefWidth(28);
            box.getChildren().add(spacer);
            boolean drawnSelectable = localTurn && (gameModel == null || gameModel.isLocalRiichiDiscardOption(-1, true));
            box.getChildren().add(createSelfTileView(tiles.get(tiles.size() - 1), -1, true, drawnSelectable));
        }
        return box;
    }

    /**
     * 创建他家暗手条。
     *
     * @param side 方位
     * @param count 张数
     * @return 暗手节点
     */
    private Pane createOpponentHandStrip(TableSide side, PlayerSeatState seat) {
        return createOpponentHandStrip(side, seat, showOpponentHands);
    }

    private Pane createTopHandPane(PlayerSeatState seat) {
        boolean revealTiles = showOpponentHands || shouldRevealDrawResultSeat(TableSide.TOP);
        Pane hand = createOpponentHandStrip(TableSide.TOP, seat, revealTiles);
        AnchorPane.setLeftAnchor(hand, TOP_HAND_LEFT);
        AnchorPane.setTopAnchor(hand, TOP_HAND_TOP);
        return hand;
    }

    private Pane createRightHandPane(PlayerSeatState seat) {
        boolean revealTiles = showOpponentHands || shouldRevealDrawResultSeat(TableSide.RIGHT);
        Pane hand = createOpponentHandStrip(TableSide.RIGHT, seat, revealTiles);
        AnchorPane.setLeftAnchor(hand, RIGHT_HAND_LEFT);
        AnchorPane.setTopAnchor(hand, RIGHT_HAND_TOP);
        return hand;
    }

    private Pane createLeftHandPane(PlayerSeatState seat) {
        boolean revealTiles = showOpponentHands || shouldRevealDrawResultSeat(TableSide.LEFT);
        Pane hand = createOpponentHandStrip(TableSide.LEFT, seat, revealTiles);
        AnchorPane.setLeftAnchor(hand, LEFT_HAND_LEFT);
        AnchorPane.setTopAnchor(hand, LEFT_HAND_TOP);
        return hand;
    }

    private boolean shouldRevealDrawResultSeat(TableSide side) {
        if (!tableState.isRoundResultVisible() || !isAutoCloseDrawResult()) {
            return false;
        }
        for (PlayerSeatState seat : resolveDrawResultDisplaySeats()) {
            if (seat.getSide() == side) {
                return true;
            }
        }
        return false;
    }

    private Pane createOpponentHandStrip(TableSide side, PlayerSeatState seat, boolean revealTiles) {
        Pane box = new Pane();
        int count = seat.getConcealedTileCount();
        boolean hasDrawnTile = seat.hasDrawnTile();
        int concealedCount = hasDrawnTile ? Math.max(0, count - 1) : count;
        int fixedHandSlots = 13;
        List<Integer> visibleTiles = seat.getVisibleTiles();

        switch (side) {
            case TOP -> {
                double width = fixedHandSlots * OPP_TILE_WIDTH;
                box.setPrefSize(width, OPP_TILE_HEIGHT);
                double startX = Math.max(0, (fixedHandSlots - concealedCount) * OPP_TILE_WIDTH);
                for (int i = 0; i < concealedCount; i++) {
                    int displayIndex = concealedCount - 1 - i;
                    box.getChildren().add(createOpponentHandTile(
                            side,
                            visibleTiles,
                            revealTiles,
                            displayIndex,
                            displayIndex,
                            false,
                            startX + i * OPP_TILE_WIDTH,
                            0,
                            180
                    ));
                }
                if (hasDrawnTile) {
                    box.getChildren().add(createOpponentHandTile(
                            side,
                            visibleTiles,
                            revealTiles,
                            visibleTiles.size() - 1,
                            -1,
                            true,
                            startX - (OPP_TILE_WIDTH + OPP_DRAW_SEPARATION),
                            0,
                            180
                    ));
                }
            }
            case RIGHT -> {
                double height = fixedHandSlots * OPP_TILE_WIDTH;
                box.setPrefSize(OPP_TILE_HEIGHT, height);
                double startY = Math.max(0, (fixedHandSlots - count) * OPP_TILE_WIDTH);
                for (int i = 0; i < concealedCount; i++) {
                    int displayIndex = concealedCount - 1 - i;
                    double y = startY + i * OPP_TILE_WIDTH;
                    box.getChildren().add(createOpponentHandTile(side, visibleTiles, revealTiles, displayIndex, displayIndex, false, 0, y, -90));
                }
                if (hasDrawnTile) {
                    box.getChildren().add(createOpponentHandTile(
                            side,
                            visibleTiles,
                            revealTiles,
                            visibleTiles.size() - 1,
                            -1,
                            true,
                            0,
                            startY - (OPP_TILE_WIDTH + OPP_DRAW_SEPARATION),
                            -90
                    ));
                }
            }
            case LEFT -> {
                box.setPrefSize(OPP_TILE_HEIGHT, concealedCount * OPP_TILE_WIDTH);
                for (int i = 0; i < concealedCount; i++) {
                    int displayIndex = concealedCount - 1 - i;
                    box.getChildren().add(createOpponentHandTile(
                            side,
                            visibleTiles,
                            revealTiles,
                            displayIndex,
                            displayIndex,
                            false,
                            0,
                            (concealedCount - 1 - i) * OPP_TILE_WIDTH,
                            90
                    ));
                }
                if (hasDrawnTile) {
                    box.getChildren().add(createOpponentHandTile(
                            side,
                            visibleTiles,
                            revealTiles,
                            visibleTiles.size() - 1,
                            -1,
                            true,
                            0,
                            concealedCount * OPP_TILE_WIDTH + OPP_DRAW_SEPARATION,
                            90
                        ));
                }
            }
            case BOTTOM -> {
                box.setPrefSize(0, 0);
            }
        }

        if (allowOpponentHandControl
                && !showOpponentHands
                && gameModel != null
                && gameModel.isManualOpponentDiscardAvailable(side)) {
            box.setCursor(Cursor.HAND);
            box.setOnMouseClicked(event -> handleOpponentHandClicked(side));
        }

        return box;
    }

    /**
     * 创建单张他家暗手牌背。
     *
     * @param x 横坐标
     * @param y 纵坐标
     * @param rotation 旋转角度
     * @return 节点
     */
    private Node createOpponentBackTile(TableSide side, double x, double y, double rotation) {
        Image backImage = resolveOpponentBackImage(side);
        ImageView tileView = new ImageView(backImage);
        boolean sideSeat = side == TableSide.LEFT || side == TableSide.RIGHT;
        if (sideSeat && backImage != null && backImage.getWidth() > 0 && backImage.getHeight() > 0) {
            double imageWidth = backImage.getWidth();
            double imageHeight = backImage.getHeight();
            double longEdge = Math.max(imageWidth, imageHeight);
            double shortEdge = Math.min(imageWidth, imageHeight);
            double targetLongEdge = OPP_TILE_WIDTH;
            double targetShortEdge = targetLongEdge * (shortEdge / longEdge);

            if (imageWidth >= imageHeight) {
                tileView.setFitWidth(targetLongEdge);
                tileView.setFitHeight(targetShortEdge);
            } else {
                tileView.setFitWidth(targetShortEdge);
                tileView.setFitHeight(targetLongEdge);
            }
            tileView.setPreserveRatio(true);
        } else {
            tileView.setFitWidth(OPP_TILE_WIDTH);
            tileView.setFitHeight(OPP_TILE_HEIGHT);
            tileView.setPreserveRatio(false);
        }
        tileView.setRotate(0);

        double width = Math.abs(rotation) == 90 ? OPP_TILE_HEIGHT : OPP_TILE_WIDTH;
        double height = Math.abs(rotation) == 90 ? OPP_TILE_WIDTH : OPP_TILE_HEIGHT;
        StackPane wrapper = new StackPane(tileView);
        wrapper.setPrefSize(width, height);
        wrapper.relocate(x, y);
        return wrapper;
    }

    /**
     * 创建他家手牌中的单张牌；开启设置后显示真实牌面，否则显示牌背。
     *
     * @param tiles 可见牌列表
     * @param index 牌下标
     * @param x 横坐标
     * @param y 纵坐标
     * @param rotation 旋转角度
     * @return 节点
     */
    private Node createOpponentHandTile(
            TableSide side,
            List<Integer> tiles,
            boolean revealTiles,
            int tileIndex,
            int handIndex,
            boolean drawnTile,
            double x,
            double y,
            double rotation
    ) {
        Node node;
        if (!revealTiles || tileIndex < 0 || tileIndex >= tiles.size()) {
            node = createOpponentBackTile(side, x, y, rotation);
        } else {
            ImageView tileView = new ImageView(imageRepository.getTileImage(tiles.get(tileIndex)));
            tileView.setFitWidth(OPP_TILE_WIDTH);
            tileView.setFitHeight(OPP_TILE_HEIGHT);
            tileView.setPreserveRatio(true);
            tileView.setRotate(rotation);

            double width = Math.abs(rotation) == 90 ? OPP_TILE_HEIGHT : OPP_TILE_WIDTH;
            double height = Math.abs(rotation) == 90 ? OPP_TILE_WIDTH : OPP_TILE_HEIGHT;
            StackPane wrapper = new StackPane(tileView);
            wrapper.setPrefSize(width, height);
            wrapper.relocate(x, y);
            if (allowOpponentHandControl
                    && gameModel != null
                    && gameModel.isManualOpponentDiscardAvailable(side)) {
                wrapper.setCursor(Cursor.HAND);
                wrapper.setOnMouseClicked(event -> handleOpponentHandTileClicked(side, handIndex, drawnTile));
            }
            node = wrapper;
        }

        return node;
    }

    private void handleOpponentHandClicked(TableSide side) {
        if (gameModel == null) {
            return;
        }
        gameModel.onOpponentHandClicked(side);
        refreshFromModel();
        playNextAiTurnIfNeeded();
    }

    private void handleOpponentHandTileClicked(TableSide side, int handIndex, boolean drawnTile) {
        if (gameModel == null) {
            return;
        }
        gameModel.onOpponentHandTileClicked(side, handIndex, drawnTile);
        refreshFromModel();
        playNextAiTurnIfNeeded();
    }

    private void positionOpenTilesByHandCenter(Pane openTiles, TableSide side) {
        Point2 handCenter = resolveHandCenterPoint(side);
        double leftAnchor = handCenter.x + resolveOpenTilesOffsetX(side);
        double topAnchor = handCenter.y + resolveOpenTilesOffsetY(side);
        if (side == TableSide.BOTTOM) {
            leftAnchor -= openTiles.getPrefWidth();
        }
        if (side == TableSide.LEFT) {
            topAnchor -= openTiles.getPrefHeight();
        }
        AnchorPane.setLeftAnchor(openTiles, leftAnchor);
        AnchorPane.setTopAnchor(openTiles, topAnchor);
    }

    private void positionEffectIndicatorByCenter(Pane indicator, TableSide side) {
        Point2 panelCenter = resolveCenterPanelCenter();
        AnchorPane.setLeftAnchor(indicator, panelCenter.x + resolveEffectOffsetX(side) - indicator.getPrefWidth() / 2.0);
        AnchorPane.setTopAnchor(indicator, panelCenter.y + resolveEffectOffsetY(side) - indicator.getPrefHeight() / 2.0);
    }

    private Point2 resolveCenterPanelCenter() {
        return new Point2(
                DESIGN_WIDTH / 2.0,
                TABLE_AREA_HEIGHT / 2.0 + TABLE_CENTER_OFFSET_Y
        );
    }

    private Point2 resolveHandCenterPoint(TableSide side) {
        return switch (side) {
            case TOP -> new Point2(
                    TOP_HAND_LEFT + OPP_TILE_WIDTH * 6.5,
                    TOP_HAND_TOP + OPP_TILE_HEIGHT / 2.0
            );
            case RIGHT -> new Point2(
                    RIGHT_HAND_LEFT + OPP_TILE_HEIGHT / 2.0,
                    RIGHT_HAND_TOP + OPP_TILE_WIDTH * 6.5
            );
            case BOTTOM -> new Point2(
                    HAND_BAND_LEFT_RESERVED_WIDTH + HAND_BAND_CONTENT_PADDING + SELF_TILE_WIDTH * 6.5,
                    HAND_BAND_TOP_Y + SELF_TILE_HEIGHT / 2.0
            );
            case LEFT -> new Point2(
                    LEFT_HAND_LEFT + OPP_TILE_HEIGHT / 2.0,
                    LEFT_HAND_TOP + OPP_TILE_WIDTH * 6.5
            );
        };
    }

    private double resolveOpenTilesOffsetX(TableSide side) {
        return switch (side) {
            case TOP -> OPEN_TOP_FROM_HAND_CENTER_X;
            case RIGHT -> OPEN_RIGHT_FROM_HAND_CENTER_X;
            case BOTTOM -> OPEN_BOTTOM_FROM_HAND_CENTER_X;
            case LEFT -> OPEN_LEFT_FROM_HAND_CENTER_X;
        };
    }

    private double resolveOpenTilesOffsetY(TableSide side) {
        return switch (side) {
            case TOP -> OPEN_TOP_FROM_HAND_CENTER_Y;
            case RIGHT -> OPEN_RIGHT_FROM_HAND_CENTER_Y;
            case BOTTOM -> OPEN_BOTTOM_FROM_HAND_CENTER_Y;
            case LEFT -> OPEN_LEFT_FROM_HAND_CENTER_Y;
        };
    }

    private double resolveEffectOffsetX(TableSide side) {
        return switch (side) {
            case TOP -> EFFECT_TOP_OFFSET_X;
            case RIGHT -> EFFECT_RIGHT_OFFSET_X;
            case BOTTOM -> EFFECT_BOTTOM_OFFSET_X;
            case LEFT -> EFFECT_LEFT_OFFSET_X;
        };
    }

    private double resolveEffectOffsetY(TableSide side) {
        return switch (side) {
            case TOP -> EFFECT_TOP_OFFSET_Y;
            case RIGHT -> EFFECT_RIGHT_OFFSET_Y;
            case BOTTOM -> EFFECT_BOTTOM_OFFSET_Y;
            case LEFT -> EFFECT_LEFT_OFFSET_Y;
        };
    }

    /**
     * 创建自家牌面节点。
     *
     * @param tile 牌值
     * @return 图片节点
     */
    private Node createSelfTileView(int tile, int handIndex, boolean drawnTile, boolean selectable) {
        ImageView tileView = new ImageView(imageRepository.getTileImage(tile));
        tileView.setFitWidth(SELF_TILE_WIDTH);
        tileView.setFitHeight(SELF_TILE_HEIGHT);
        tileView.setPreserveRatio(true);
        tileView.setMouseTransparent(true);
        StackPane hitBox = new StackPane(tileView);
        hitBox.setAlignment(Pos.BOTTOM_CENTER);
        hitBox.setPrefSize(SELF_TILE_WIDTH, SELF_TILE_HEIGHT + 12);
        hitBox.setMinSize(SELF_TILE_WIDTH, SELF_TILE_HEIGHT + 12);
        hitBox.setMaxSize(SELF_TILE_WIDTH, SELF_TILE_HEIGHT + 12);
        hitBox.setPickOnBounds(true);
        hitBox.setStyle(buildSelfTileBoxStyle(selectable));
        installSelfHandHoverBehavior(hitBox, tileView, selectable, handIndex, drawnTile);
        if (gameModel != null) {
            hitBox.setOnMouseClicked(event -> {
                if (aiAnimationRunning) {
                    return;
                }
                if (!selectable) {
                    return;
                }
                hoveredSelfHandIndex = Integer.MIN_VALUE;
                hoveredSelfDrawnTile = false;
                hideCurrentLocalTingPreview();
                tileView.setTranslateY(0);
                if (drawnTile) {
                    gameModel.onLocalDrawnTileClicked();
                } else {
                    gameModel.onLocalHandTileClicked(handIndex);
                }
                refreshFromModel();
                playNextAiTurnIfNeeded();
            });
        }
        return hitBox;
    }

    private String buildSelfTileBoxStyle(boolean selectable) {
        if (gameModel == null) {
            return "-fx-background-color: transparent;";
        }
        boolean riichiSelection = gameModel.isLocalPseudoRiichiArmed();
        boolean restrictedAfterCall = gameModel.isLocalTurn() && gameModel.isLocalPendingDiscardAfterCall();
        if (!riichiSelection && !restrictedAfterCall) {
            return "-fx-background-color: transparent;";
        }
        if (riichiSelection && selectable) {
            return "-fx-background-color: rgba(214,184,117,0.32);"
                    + "-fx-border-color: #b07b2c; -fx-border-width: 2; -fx-border-radius: 6;"
                    + "-fx-background-radius: 6;";
        }
        if (selectable) {
            return "-fx-background-color: transparent; -fx-opacity: 1.0;";
        }
        return "-fx-background-color: transparent; -fx-opacity: 0.46;";
    }

    /**
     * 为多人模式自家手牌安装悬停上浮效果。
     *
     * @param node 牌节点
     * @param selectable 当前是否可交互
     */
    private void installSelfHandHoverBehavior(Node hoverNode, Node animatedNode, boolean selectable, int handIndex, boolean drawnTile) {
        hoverNode.setOnMouseEntered(event -> {
            hoveredSelfHandIndex = handIndex;
            hoveredSelfDrawnTile = drawnTile;
            animatedNode.setTranslateY(-8);
            if (gameModel != null && gameModel.isLocalTurn()) {
                showDiscardPreviewOnHover(handIndex, drawnTile);
            } else if (!localTingPreviewPinned) {
                hideCurrentLocalTingPreview();
            }
        });
        hoverNode.setOnMouseExited(event -> {
            if (refreshingFromModel) {
                return;
            }
            if (hoveredSelfHandIndex == handIndex && hoveredSelfDrawnTile == drawnTile) {
                hoveredSelfHandIndex = Integer.MIN_VALUE;
                hoveredSelfDrawnTile = false;
            }
            animatedNode.setTranslateY(0);
            if (!localTingPreviewPinned) {
                hideCurrentLocalTingPreview();
            }
        });
    }

    private void showDiscardPreviewOnHover(int handIndex, boolean drawnTile) {
        if (gameModel == null || localTingPreviewBox == null || localTingPreviewWrapper == null) {
            return;
        }
        if (!gameModel.isLocalTurn()) {
            return;
        }

        List<Integer> tingTiles = drawnTile
                ? gameModel.getLocalTingTilesAfterDiscardDrawnTile()
                : gameModel.getLocalTingTilesAfterDiscardFromHand(handIndex);
        boolean furiten = drawnTile
                ? gameModel.isPreviewFuritenAfterDiscardDrawnTile()
                : gameModel.isPreviewFuritenAfterDiscardFromHand(handIndex);

        if (tingTiles.isEmpty()) {
            hideCurrentLocalTingPreview();
            return;
        }
        populateDiscardPreview(localTingPreviewBox, localTingPreviewWrapper, tingTiles, handIndex, drawnTile, furiten);
    }

    private void populateDiscardPreview(HBox previewBox, HBox previewWrapper, List<Integer> tingTiles, int handIndex, boolean drawnTile, boolean furiten) {
        previewBox.getChildren().clear();
        for (int tile : tingTiles) {
            boolean hasYaku = drawnTile
                    ? gameModel.doesPreviewTingTileHaveYakuAfterDiscardDrawnTile(tile)
                    : gameModel.doesPreviewTingTileHaveYakuAfterDiscardFromHand(handIndex, tile);
            boolean tileFuriten = drawnTile
                    ? gameModel.isPreviewTingTileFuritenAfterDiscardDrawnTile(tile)
                    : gameModel.isPreviewTingTileFuritenAfterDiscardFromHand(handIndex, tile);
            previewBox.getChildren().add(createTingPreviewTileInfo(tile, hasYaku, tileFuriten, gameModel.getLocalVisibleRemainingCount(tile)));
        }

        previewBox.setVisible(true);
        previewBox.setManaged(true);
        previewWrapper.setVisible(true);
        previewWrapper.setManaged(true);
    }

    private VBox createTingPreviewTileInfo(int tile, boolean hasYaku, boolean furiten, int remainingCount) {
        VBox tileInfoBox = new VBox(6);
        tileInfoBox.setAlignment(Pos.CENTER);

        Label furitenBadge = new Label("振听");
        furitenBadge.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        furitenBadge.setStyle("-fx-background-color: #c53b35; -fx-text-fill: white; "
                + "-fx-background-radius: 6; -fx-padding: 1 8 1 8;");
        furitenBadge.setVisible(furiten);
        furitenBadge.setManaged(furiten);

        ImageView imageView = new ImageView(imageRepository.getTileImage(tile));
        imageView.setFitWidth(TING_PREVIEW_TILE_WIDTH);
        imageView.setFitHeight(TING_PREVIEW_TILE_HEIGHT);
        imageView.setPreserveRatio(false);

        String text = hasYaku ? "余" + remainingCount : "无役";
        Label statusLabel = new Label(text);
        statusLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        statusLabel.setStyle(hasYaku
                ? "-fx-background-color: rgba(71,88,126,0.94); -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-padding: 2 10 2 10;"
                : "-fx-background-color: #d27b2f; -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-padding: 2 10 2 10;");

        tileInfoBox.getChildren().addAll(furitenBadge, imageView, statusLabel);
        return tileInfoBox;
    }

    private void hideCurrentLocalTingPreview() {
        if (localTingPreviewBox == null || localTingPreviewWrapper == null) {
            return;
        }
        hideLocalTingPreview(localTingPreviewBox, localTingPreviewWrapper);
    }

    private void restoreSelfHandHoverState(HBox selfHand) {
        if (selfHand == null || hoveredSelfHandIndex == Integer.MIN_VALUE) {
            return;
        }
        int targetIndex = hoveredSelfDrawnTile ? selfHand.getChildren().size() - 1 : hoveredSelfHandIndex;
        if (targetIndex < 0 || targetIndex >= selfHand.getChildren().size()) {
            return;
        }
        Node target = selfHand.getChildren().get(targetIndex);
        if (target instanceof Region region && region.getPrefWidth() == 24) {
            return;
        }
        extractSelfHandAnimatedNode(target).setTranslateY(-8);
        showDiscardPreviewOnHover(hoveredSelfHandIndex, hoveredSelfDrawnTile);
    }

    private Node extractSelfHandAnimatedNode(Node node) {
        if (node instanceof StackPane stackPane && !stackPane.getChildren().isEmpty()) {
            return stackPane.getChildren().get(0);
        }
        return node;
    }

    /**
     * 创建单张背牌。
     *
     * @param width 宽度
     * @param height 高度
     * @param rotation 旋转角度
     * @return 图片节点
     */
    private Pane createOpponentOpenTiles(TableSide side, PlayerSeatState seat) {
        Pane box = new Pane();
        List<OpenMeld> melds = seat.getOpenMelds();
        if (melds.isEmpty()) {
            box.setPrefSize(0, 0);
            return box;
        }

        List<Pane> meldNodes = new ArrayList<>();
        double totalPrimarySize = 0;
        double maxSecondarySize = 0;
        boolean horizontal = side == TableSide.TOP || side == TableSide.BOTTOM;

        for (OpenMeld meld : melds) {
            Pane meldNode = createOpenMeldNode(side, meld);
            meldNodes.add(meldNode);
            double primarySize = horizontal ? meldNode.getPrefWidth() : meldNode.getPrefHeight();
            double secondarySize = horizontal ? meldNode.getPrefHeight() : meldNode.getPrefWidth();
            totalPrimarySize += primarySize;
            maxSecondarySize = Math.max(maxSecondarySize, secondarySize);
        }
        totalPrimarySize += Math.max(0, meldNodes.size() - 1) * OPEN_MELD_GROUP_GAP;

        double cursor = 0;
        for (Pane meldNode : meldNodes) {
            double primarySize = horizontal ? meldNode.getPrefWidth() : meldNode.getPrefHeight();
            double position = cursor;
            if (side == TableSide.BOTTOM || side == TableSide.RIGHT || side == TableSide.LEFT) {
                position = totalPrimarySize - cursor - primarySize;
            }

            if (horizontal) {
                meldNode.relocate(position, 0);
            } else {
                meldNode.relocate(0, position);
            }
            cursor += primarySize + OPEN_MELD_GROUP_GAP;
            box.getChildren().add(meldNode);
        }

        if (horizontal) {
            box.setPrefSize(totalPrimarySize, maxSecondarySize);
        } else {
            box.setPrefSize(maxSecondarySize, totalPrimarySize);
        }
        return box;
    }

    private Pane createOpenMeldNode(TableSide side, OpenMeld meld) {
        Pane box = new Pane();
        List<Integer> tiles = meld.getTiles();
        if (tiles.isEmpty()) {
            box.setPrefSize(0, 0);
            return box;
        }

        double baseRotation = switch (side) {
            case TOP -> 180;
            case RIGHT -> -90;
            case LEFT -> 90;
            case BOTTOM -> 0;
        };
        boolean horizontal = side == TableSide.TOP || side == TableSide.BOTTOM;
        double width = OPEN_MELD_TILE_WIDTH;
        double height = OPEN_MELD_TILE_HEIGHT;
        double sidewaysWidth = OPEN_MELD_SIDEWAYS_WIDTH;
        double sidewaysHeight = OPEN_MELD_SIDEWAYS_HEIGHT;
        boolean concealedKan = meld.isConcealedKan();
        boolean addedKan = "加杠".equals(meld.getDisplaySuffix()) && tiles.size() == 4;
        int baseTileCount = addedKan ? 3 : tiles.size();
        int calledTileIndex = resolveCalledTileIndex(side, meld, baseTileCount);
        double cursor = 0;
        double minX = 0;
        double minY = 0;
        double maxX = 0;
        double maxY = 0;
        boolean firstTile = true;
        double calledTileX = 0;
        double calledTileY = 0;
        double calledTileWidth = 0;
        double calledTileHeight = 0;
        for (int i = 0; i < baseTileCount; i++) {
            Image image = concealedKan && (i == 0 || i == tiles.size() - 1)
                    ? imageRepository.getBackImage()
                    : imageRepository.getTileImage(tiles.get(i));
            ImageView tileView = new ImageView(image);
            boolean sideways = !concealedKan && i == calledTileIndex;
            tileView.setFitWidth(width);
            tileView.setFitHeight(height);
            tileView.setPreserveRatio(true);
            tileView.setRotate(baseRotation + (sideways ? 90 : 0));

            double wrapperWidth;
            double wrapperHeight;
            if (horizontal) {
                wrapperWidth = sideways ? sidewaysWidth : width;
                wrapperHeight = sideways ? sidewaysHeight : height;
            } else {
                wrapperWidth = sideways ? sidewaysWidth : height;
                wrapperHeight = sideways ? sidewaysHeight : width;
              }
              StackPane wrapper = new StackPane(tileView);
              wrapper.setPrefSize(wrapperWidth, wrapperHeight);
              double x;
              double y;
                if (horizontal) {
                    x = cursor;
                    y = 0;
                    if (side == TableSide.TOP && sideways) {
                        x += 0;
                        y -= 10;
                    } else if (side == TableSide.BOTTOM && sideways) {
                        y += 10;
                    }
                    wrapper.relocate(x, y);
                    cursor += wrapperWidth;
              } else {
                  x = 0;
                  y = cursor;
                  if (side == TableSide.RIGHT && sideways) {
                      x += 14;
                      y -= 10;
                  } else if (side == TableSide.LEFT && sideways) {
                      y += 10;
                      x -= 14;
                  }
                  wrapper.relocate(x, y);
                  cursor += wrapperHeight;
              }
              if (firstTile) {
                  minX = x;
                  minY = y;
                  maxX = x + wrapperWidth;
                  maxY = y + wrapperHeight;
                  firstTile = false;
              } else {
                  minX = Math.min(minX, x);
                  minY = Math.min(minY, y);
                  maxX = Math.max(maxX, x + wrapperWidth);
                  maxY = Math.max(maxY, y + wrapperHeight);
              }
              if (sideways) {
                  calledTileX = x;
                  calledTileY = y;
                  calledTileWidth = wrapperWidth;
                  calledTileHeight = wrapperHeight;
              }
              box.getChildren().add(wrapper);
        }

        if (addedKan) {
            ImageView addedTileView = new ImageView(imageRepository.getTileImage(tiles.get(3)));
            addedTileView.setFitWidth(width);
            addedTileView.setFitHeight(height);
            addedTileView.setPreserveRatio(true);
            addedTileView.setRotate(baseRotation + 90);

            StackPane addedWrapper = new StackPane(addedTileView);
            double addedX = calledTileX;
            double addedY = calledTileY;
            if (horizontal) {
                addedWrapper.setPrefSize(sidewaysWidth, sidewaysHeight);
                addedX += (calledTileWidth - sidewaysWidth) / 2;
                addedY += side == TableSide.BOTTOM ? -sidewaysHeight : calledTileHeight;
            } else {
                addedWrapper.setPrefSize(sidewaysWidth, sidewaysHeight);
                addedY += (calledTileHeight - sidewaysHeight) / 2;
                addedX += side == TableSide.RIGHT ? -sidewaysWidth : calledTileWidth;
            }
            addedWrapper.relocate(addedX, addedY);
            minX = Math.min(minX, addedX);
            minY = Math.min(minY, addedY);
            maxX = Math.max(maxX, addedX + addedWrapper.getPrefWidth());
            maxY = Math.max(maxY, addedY + addedWrapper.getPrefHeight());
            box.getChildren().add(addedWrapper);
        }

        if (minX < 0 || minY < 0) {
            double shiftX = minX < 0 && !(addedKan && !horizontal) ? -minX : 0;
            double shiftY = minY < 0 && !(addedKan && horizontal) ? -minY : 0;
            for (Node child : box.getChildren()) {
                child.relocate(child.getLayoutX() + shiftX, child.getLayoutY() + shiftY);
            }
            maxX += shiftX;
            maxY += shiftY;
        }
        box.setPrefSize(Math.max(0, maxX), Math.max(0, maxY));
        return box;
    }

    private int resolveCalledTileIndex(TableSide ownerSide, OpenMeld meld, int tileCount) {
        Integer calledTile = meld.getCalledTile();
        List<Integer> tiles = meld.getTiles();
        if (calledTile != null && tileCount > 0 && !tiles.isEmpty()) {
            int normalizedCalledTile = TileCatalog.normalizeForRiichi(calledTile);
            for (int i = 0; i < Math.min(tileCount, tiles.size()); i++) {
                if (TileCatalog.normalizeForRiichi(tiles.get(i)) == normalizedCalledTile) {
                    return i;
                }
            }
        }
        TableSide sourceSide = meld.getSourceSide();
        if (sourceSide == null || tileCount <= 0) {
            return -1;
        }
        TableSide previous = previousTableSide(ownerSide);
        TableSide next = nextTableSide(ownerSide);
        if (sourceSide == previous) {
            return 0;
        }
        if (sourceSide == next) {
            return tileCount - 1;
        }
        return Math.min(1, tileCount - 1);
    }

    private TableSide nextTableSide(TableSide side) {
        return switch (side) {
            case BOTTOM -> TableSide.RIGHT;
            case RIGHT -> TableSide.TOP;
            case TOP -> TableSide.LEFT;
            case LEFT -> TableSide.BOTTOM;
        };
    }

    private TableSide previousTableSide(TableSide side) {
        return switch (side) {
            case BOTTOM -> TableSide.LEFT;
            case LEFT -> TableSide.TOP;
            case TOP -> TableSide.RIGHT;
            case RIGHT -> TableSide.BOTTOM;
        };
    }

    /**
     * 播放最近一次摸牌或切牌的简短动画。
     *
     * @param selfHand 自家手牌
     * @param topHand 对家暗手
     * @param rightHand 下家暗手
     * @param leftHand 上家暗手
     * @param riverLayer 牌河层
     */
    private void playLatestActionAnimation(Pane selfHand, Pane topHand, Pane rightHand, Pane leftHand, Pane riverLayer) {
        if (gameModel == null || gameModel.getLastActionType() == MultiPlayerActionType.NONE || gameModel.getLastActionSide() == null) {
            return;
        }
        int actionSerial = gameModel.getLastActionSerial();
        if (actionSerial <= 0 || actionSerial == lastAnimatedActionSerial) {
            return;
        }
        lastAnimatedActionSerial = actionSerial;

        if (gameModel.getLastActionType() == MultiPlayerActionType.DRAW) {
            Node target = switch (gameModel.getLastActionSide()) {
                case BOTTOM -> findLatestDrawNode(selfHand);
                case TOP -> findLatestDrawNode(topHand);
                case RIGHT -> findLatestDrawNode(rightHand);
                case LEFT -> findLatestDrawNode(leftHand);
            };
            playDrawAnimation(target);
            return;
        }

        if (gameModel.getLastActionType() != MultiPlayerActionType.DISCARD
                && gameModel.getLastActionType() != MultiPlayerActionType.RIICHI) {
            return;
        }

        if (gameModel.getLastActionSide() != TableSide.BOTTOM && !gameModel.wasLastDiscardDrawnTile()) {
            Pane handPane = switch (gameModel.getLastActionSide()) {
                case TOP -> topHand;
                case RIGHT -> rightHand;
                case LEFT -> leftHand;
                case BOTTOM -> selfHand;
            };
            playOpponentHandCutAnimation(handPane, getSeat(gameModel.getLastActionSide()), gameModel.getLastActionSide(), gameModel.getLastDiscardHandIndex());
        } else if (gameModel.getLastActionSide() != TableSide.BOTTOM) {
            Pane handPane = switch (gameModel.getLastActionSide()) {
                case TOP -> topHand;
                case RIGHT -> rightHand;
                case LEFT -> leftHand;
                case BOTTOM -> selfHand;
            };
            playOpponentTsumogiriAnimation(handPane, getSeat(gameModel.getLastActionSide()), gameModel.getLastActionSide(), gameModel.getLastDiscardTile());
        }

        Pane riverBox = findRiverBox(riverLayer, gameModel.getLastActionSide());
        if (riverBox == null || riverBox.getChildren().isEmpty()) {
            return;
        }
        playDiscardAnimation(riverBox.getChildren().get(riverBox.getChildren().size() - 1), gameModel.getLastActionSide());
    }

    private void playOpponentHandCutAnimation(Pane handPane, PlayerSeatState seat, TableSide side, int handIndex) {
        if (handPane == null || seat == null || handIndex < 0) {
            return;
        }

        double shift = OPP_TILE_WIDTH + OPP_DRAW_SEPARATION;
        for (Node child : handPane.getChildren()) {
            if (child == null) {
                continue;
            }
            TranslateTransition slide = new TranslateTransition(Duration.millis(180), child);
            switch (side) {
                case TOP -> {
                    slide.setFromX(-shift);
                    slide.setToX(0);
                }
                case RIGHT -> {
                    slide.setFromY(-shift);
                    slide.setToY(0);
                }
                case LEFT -> {
                    slide.setFromY(shift);
                    slide.setToY(0);
                }
                case BOTTOM -> {
                    slide.setFromX(0);
                    slide.setToX(0);
                }
            }
            slide.play();
        }

        Node ghost = createOpponentDiscardGhost(seat, side, handIndex);
        if (ghost == null) {
            return;
        }
        handPane.getChildren().add(ghost);
        FadeTransition fade = new FadeTransition(Duration.millis(220), ghost);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(event -> handPane.getChildren().remove(ghost));
        fade.play();
    }

    private void playOpponentTsumogiriAnimation(Pane handPane, PlayerSeatState seat, TableSide side, Integer tile) {
        if (handPane == null || seat == null || tile == null) {
            return;
        }

        Node ghost = createOpponentTsumogiriGhost(seat, side, tile);
        if (ghost == null) {
            return;
        }
        handPane.getChildren().add(ghost);

        TranslateTransition translate = new TranslateTransition(Duration.millis(180), ghost);
        switch (side) {
            case TOP -> {
                translate.setFromY(0);
                translate.setToY(10);
            }
            case RIGHT -> {
                translate.setFromX(0);
                translate.setToX(-10);
            }
            case LEFT -> {
                translate.setFromX(0);
                translate.setToX(10);
            }
            default -> {
                translate.setFromX(0);
                translate.setToX(0);
            }
        }

        FadeTransition fade = new FadeTransition(Duration.millis(220), ghost);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(event -> handPane.getChildren().remove(ghost));
        new ParallelTransition(translate, fade).play();
    }

    private Node createOpponentDiscardGhost(PlayerSeatState seat, TableSide side, int handIndex) {
        double x;
        double y;
        switch (side) {
            case TOP -> {
                int concealedCount = Math.min(13, seat.getConcealedTileCount());
                double startX = (13 - concealedCount) * OPP_TILE_WIDTH;
                x = startX + handIndex * OPP_TILE_WIDTH;
                y = 0;
            }
            case RIGHT -> {
                int concealedCount = Math.min(13, seat.getConcealedTileCount());
                double startY = Math.max(0, 13 * OPP_TILE_WIDTH - concealedCount * OPP_TILE_WIDTH);
                x = 0;
                y = startY + handIndex * OPP_TILE_WIDTH;
            }
            case LEFT -> {
                x = 0;
                y = handIndex * OPP_TILE_WIDTH;
            }
            default -> {
                return null;
            }
        }

        return createOpponentBackTile(side, x, y, 0);
    }

    private Node createOpponentTsumogiriGhost(PlayerSeatState seat, TableSide side, Integer tile) {
        int concealedCount = Math.min(13, seat.getConcealedTileCount());
        double x;
        double y;
        double rotation;
        switch (side) {
            case TOP -> {
                double startX = Math.max(0, (13 - concealedCount) * OPP_TILE_WIDTH);
                x = startX - (OPP_TILE_WIDTH + OPP_DRAW_SEPARATION);
                y = 0;
                rotation = 180;
            }
            case RIGHT -> {
                double startY = Math.max(0, (13 - concealedCount) * OPP_TILE_WIDTH);
                x = 0;
                y = startY - (OPP_TILE_WIDTH + OPP_DRAW_SEPARATION);
                rotation = -90;
            }
            case LEFT -> {
                x = 0;
                y = concealedCount * OPP_TILE_WIDTH + OPP_DRAW_SEPARATION;
                rotation = 90;
            }
            default -> {
                return null;
            }
        }
        return createOpponentGhostTile(side, tile, x, y, rotation);
    }

    private Node createOpponentGhostTile(TableSide side, int tile, double x, double y, double rotation) {
        Node node;
        if (!showOpponentHands) {
            node = createOpponentBackTile(side, x, y, rotation);
        } else {
            ImageView tileView = new ImageView(imageRepository.getTileImage(tile));
            tileView.setFitWidth(OPP_TILE_WIDTH);
            tileView.setFitHeight(OPP_TILE_HEIGHT);
            tileView.setPreserveRatio(true);
            tileView.setRotate(rotation);
            double width = Math.abs(rotation) == 90 ? OPP_TILE_HEIGHT : OPP_TILE_WIDTH;
            double height = Math.abs(rotation) == 90 ? OPP_TILE_WIDTH : OPP_TILE_HEIGHT;
            StackPane wrapper = new StackPane(tileView);
            wrapper.setPrefSize(width, height);
            wrapper.relocate(x, y);
            node = wrapper;
        }
        node.setMouseTransparent(true);
        return node;
    }

    /**
     * 根据方位取得牌河文本框。
     *
     * @param riverLayer 牌河层
     * @param side 方位
     * @return 牌河文本框
     */
    private Pane findRiverBox(Pane riverLayer, TableSide side) {
        if (riverLayer.getChildren().size() < 4) {
            return null;
        }
        return switch (side) {
            case TOP -> (Pane) riverLayer.getChildren().get(0);
            case RIGHT -> (Pane) riverLayer.getChildren().get(1);
            case BOTTOM -> (Pane) riverLayer.getChildren().get(2);
            case LEFT -> (Pane) riverLayer.getChildren().get(3);
        };
    }

    /**
     * 获取某个手牌容器里最新摸到的那张牌节点。
     *
     * @param handPane 手牌容器
     * @return 摸牌节点；若没有则回退到容器本身
     */
    private Node findLatestDrawNode(Pane handPane) {
        if (handPane == null || handPane.getChildren().isEmpty()) {
            return handPane;
        }
        return handPane.getChildren().get(handPane.getChildren().size() - 1);
    }

    /**
     * 播放摸牌高亮动画。
     *
     * @param target 目标节点
     */
    private void playDrawAnimation(Node target) {
        if (target == null) {
            return;
        }
        TableSide side = gameModel == null ? TableSide.BOTTOM : gameModel.getLastActionSide();
        if (side == null) {
            side = TableSide.BOTTOM;
        }

        TranslateTransition translate = new TranslateTransition(Duration.millis(180), target);
        switch (side) {
            case BOTTOM -> {
                translate.setFromY(-10);
                translate.setToY(0);
            }
            case RIGHT -> {
                translate.setFromX(-10);
                translate.setToX(0);
            }
            case TOP -> {
                translate.setFromY(10);
                translate.setToY(0);
            }
            case LEFT -> {
                translate.setFromX(10);
                translate.setToX(0);
            }
        }

        FadeTransition fade = new FadeTransition(Duration.millis(180), target);
        fade.setFromValue(0.45);
        fade.setToValue(1.0);

        translate.play();
        fade.play();
    }

    /**
     * 播放切牌落位动画。
     *
     * @param target 目标节点
     */
    private void playDiscardAnimation(Node target, TableSide side) {
        if (target == null) {
            return;
        }
        TranslateTransition translate = new TranslateTransition(Duration.millis(180), target);
        switch (side) {
            case BOTTOM -> {
                translate.setFromY(10);
                translate.setToY(0);
            }
            case RIGHT -> {
                translate.setFromX(10);
                translate.setToX(0);
            }
            case TOP -> {
                translate.setFromY(-10);
                translate.setToY(0);
            }
            case LEFT -> {
                translate.setFromX(-10);
                translate.setToX(0);
            }
        }

        FadeTransition fade = new FadeTransition(Duration.millis(180), target);
        fade.setFromValue(0.45);
        fade.setToValue(1.0);

        translate.play();
        fade.play();
    }

    /**
     * 获取指定方位的座位状态。
     *
     * @param side 方位
     * @return 座位状态
     */
    private PlayerSeatState getSeat(TableSide side) {
        PlayerSeatState seat = tableState.findSeat(side);
        if (seat == null) {
            throw new IllegalStateException("缺少方位座位：" + side);
        }
        return seat;
    }

    /**
     * 初始化头像池。
     */
    private void initializeAvatarPool() {
        List<PlayerSeatState> seats = tableState.getSeats();
        List<Image> avatars = imageRepository.getRandomAvatarImages(seats.size());
        for (int i = 0; i < seats.size() && i < avatars.size(); i++) {
            avatarImages.put(seats.get(i).getSide(), avatars.get(i));
        }
    }

    /**
     * 创建头像节点。
     *
     * @param seat 座位状态
     * @return 头像组件
     */
    private StackPane createAvatarNode(PlayerSeatState seat) {
        StackPane avatarBox = new StackPane();
        avatarBox.setPrefSize(96, 96);
        avatarBox.setMaxSize(96, 96);
        avatarBox.setStyle("-fx-background-color: linear-gradient(to bottom, #7e5779, #3f335e); "
                + "-fx-background-radius: 18; -fx-border-color: #e1bf82; -fx-border-width: 3; -fx-border-radius: 18;");

        Image avatar = avatarImages.get(seat.getSide());
        if (avatar != null) {
            ImageView avatarView = new ImageView(avatar);
            avatarView.setFitWidth(90);
            avatarView.setFitHeight(90);
            avatarView.setPreserveRatio(false);
            Rectangle clip = new Rectangle(90, 90);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            avatarView.setClip(clip);
            avatarBox.getChildren().add(avatarView);
        }

        return avatarBox;
    }

    /**
     * 刷新中央风盘显示。
     */
    private void refreshCenterPanelValues() {
        PlayerSeatState bottomSeat = getSeat(TableSide.BOTTOM);
        PlayerSeatState topSeat = getSeat(TableSide.TOP);
        PlayerSeatState rightSeat = getSeat(TableSide.RIGHT);
        PlayerSeatState leftSeat = getSeat(TableSide.LEFT);

        configureWindBadge(centerBottomWindLabel, bottomSeat.getSeatWind(), TableSide.BOTTOM);
        configureWindBadge(centerTopWindLabel, topSeat.getSeatWind(), TableSide.TOP);
        configureWindBadge(centerRightWindLabel, rightSeat.getSeatWind(), TableSide.RIGHT);
        configureWindBadge(centerLeftWindLabel, leftSeat.getSeatWind(), TableSide.LEFT);

        centerPrimaryLabel.setText(tableState.getRoundLabel());
        centerSecondaryLabel.setText("余" + tableState.getRemainingCount());
        updateCenterValuePositions();

        if (showScoreDiff) {
            centerTopValueLabel.setText(formatScoreDiff(bottomSeat.getScore() - topSeat.getScore()));
            centerRightValueLabel.setText(formatScoreDiff(bottomSeat.getScore() - rightSeat.getScore()));
            centerBottomValueLabel.setText(formatScoreDiff(0));
            centerLeftValueLabel.setText(formatScoreDiff(bottomSeat.getScore() - leftSeat.getScore()));
            applyCenterValueRotations();
            return;
        }

        centerTopValueLabel.setText(String.valueOf(topSeat.getScore()));
        centerRightValueLabel.setText(String.valueOf(rightSeat.getScore()));
        centerBottomValueLabel.setText(String.valueOf(bottomSeat.getScore()));
        centerLeftValueLabel.setText(String.valueOf(leftSeat.getScore()));
        applyCenterValueRotations();
    }

    /**
     * 根据当前显示模式刷新中央四边数字的位置。
     */
    private void updateCenterValuePositions() {
        double scale = CENTER_PANEL_SCALE;
        double coreWidth = 220 * scale;
        double coreHeight = 184 * scale;
        double panelWidth = 340 * scale;
        double panelHeight = 300 * scale;
        double coreX = (panelWidth - coreWidth) / 2;
        double coreY = (panelHeight - coreHeight) / 2;
        Point2 coreOrigin = new Point2(coreX + coreWidth / 2, coreY + coreHeight / 2);

        placeByOrigin(centerTopValueLabel, coreOrigin, SCORE_TOP_OFFSET_X * scale, SCORE_TOP_OFFSET_Y * scale);
        placeByOrigin(centerRightValueLabel, coreOrigin, SCORE_RIGHT_OFFSET_X * scale, SCORE_RIGHT_OFFSET_Y * scale);
        placeByOrigin(centerBottomValueLabel, coreOrigin, SCORE_BOTTOM_OFFSET_X * scale, SCORE_BOTTOM_OFFSET_Y * scale);
        placeByOrigin(centerLeftValueLabel, coreOrigin, SCORE_LEFT_OFFSET_X * scale, SCORE_LEFT_OFFSET_Y * scale);
    }

    /**
     * 格式化点差文本。
     *
     * @param diff 点差
     * @return 带符号文本
     */
    private String formatScoreDiff(int diff) {
        if (diff > 0) {
            return "+" + diff;
        }
        return String.valueOf(diff);
    }

    private Label createSettlementSectionLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        label.setStyle("-fx-text-fill: rgba(244,249,255,0.96);");
        return label;
    }

    private List<Node> createSettlementTileNodes(List<Integer> tiles) {
        List<Node> nodes = new ArrayList<>();
        for (int tile : tiles) {
            nodes.add(createSettlementTileView(tile));
        }
        return nodes;
    }

    private Node createSettlementTileView(int tile) {
        ImageView imageView = new ImageView(imageRepository.getTileImage(tile));
        imageView.setFitWidth(56);
        imageView.setFitHeight(84);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    private List<Node> createSettlementDoraNodes() {
        List<Node> nodes = new ArrayList<>();
        for (int tile : tableState.getVisibleDoraIndicators()) {
            ImageView imageView = new ImageView(imageRepository.getTileImage(tile));
            imageView.setFitWidth(40);
            imageView.setFitHeight(60);
            imageView.setPreserveRatio(true);
            nodes.add(imageView);
        }
        return nodes;
    }

    /**
     * 应用中央四边点数的旋转方向。
     */
    private void applyCenterValueRotations() {
        centerTopValueLabel.setRotate(resolveSideRotation(TableSide.TOP));
        centerRightValueLabel.setRotate(resolveSideRotation(TableSide.RIGHT));
        centerBottomValueLabel.setRotate(resolveSideRotation(TableSide.BOTTOM));
        centerLeftValueLabel.setRotate(resolveSideRotation(TableSide.LEFT));
    }

    /**
     * 临时显示点差界面，5 秒后自动恢复。
     */
    private void showScoreDiffTemporarily() {
        showScoreDiff = true;
        refreshCenterPanelValues();
        scoreDiffResetTransition.playFromStart();
    }

    /**
     * 构建荒牌流局结果覆盖层。
     */
    private void buildResultOverlay() {
        resultDimmer.setStyle("-fx-background-color: rgba(0,0,0,0.52);");
        resultOverlay.setVisible(false);
        resultOverlay.setManaged(false);

        resultPanel.setAlignment(Pos.CENTER);
        resultPanel.setPrefSize(980, 470);
        resultPanel.setMaxSize(980, 470);
        resultPanel.setPadding(new Insets(28));
        resultPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #6ea3d7, #4f81b8); "
                + "-fx-background-radius: 18; -fx-border-radius: 18; "
                + "-fx-border-color: #d7ebff; -fx-border-width: 2;");

        resultTitleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 36));
        resultTitleLabel.setStyle("-fx-text-fill: white;");
        StackPane.setAlignment(resultTitleLabel, Pos.TOP_LEFT);
        StackPane.setMargin(resultTitleLabel, new Insets(8, 0, 0, 8));

        resultMethodBadge.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        resultMethodBadge.setStyle("-fx-background-color: rgba(255,255,255,0.92); "
                + "-fx-text-fill: #28507c; -fx-background-radius: 10; -fx-padding: 8 16 8 16;");
        StackPane.setAlignment(resultMethodBadge, Pos.TOP_LEFT);
        StackPane.setMargin(resultMethodBadge, new Insets(56, 0, 0, 8));

        rankingBox.setAlignment(Pos.CENTER_LEFT);
        rankingBox.setMaxWidth(420);
        StackPane.setAlignment(rankingBox, Pos.CENTER);

        settlementHandBox.setAlignment(Pos.BOTTOM_LEFT);
        settlementOpenMeldsBox.setAlignment(Pos.BOTTOM_LEFT);
        settlementWinningTileBox.setAlignment(Pos.BOTTOM_LEFT);
        settlementDoraBox.setAlignment(Pos.CENTER_LEFT);
        settlementHintLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 18));
        settlementHintLabel.setStyle("-fx-text-fill: rgba(244,249,255,0.96);");
        exhaustiveDrawTenpaiBox.setAlignment(Pos.TOP_LEFT);

        VBox doraSection = new VBox(8, createSettlementSectionLabel("宝牌"), settlementDoraBox);
        doraSection.setAlignment(Pos.TOP_LEFT);

        HBox handRow = new HBox(18, settlementHandBox, settlementOpenMeldsBox, settlementWinningTileBox);
        handRow.setAlignment(Pos.BOTTOM_LEFT);

        settlementContentBox.setAlignment(Pos.TOP_LEFT);
        settlementContentBox.getChildren().setAll(handRow, doraSection, settlementHintLabel, exhaustiveDrawTenpaiBox);
        StackPane.setAlignment(settlementContentBox, Pos.TOP_LEFT);
        StackPane.setMargin(settlementContentBox, new Insets(110, 0, 0, 24));

        resultConfirmButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        resultConfirmButton.setPrefWidth(96);
        resultConfirmButton.setPrefHeight(34);
        resultConfirmButton.setStyle("-fx-background-color: #f2e2b4; -fx-text-fill: #3d2f1d; "
                + "-fx-background-radius: 12; -fx-border-radius: 12; "
                + "-fx-border-color: #8d6b3f; -fx-border-width: 2;");
        resultConfirmButton.setOnAction(event -> hideResultOverlay());
        StackPane.setAlignment(resultConfirmButton, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(resultConfirmButton, new Insets(0, 12, 12, 0));

        drawResultDeskLayer.setVisible(false);
        drawResultDeskLayer.setManaged(false);
        drawResultDeskLayer.setMouseTransparent(true);
        drawResultDeskLayer.setPrefSize(DESIGN_WIDTH, TABLE_AREA_HEIGHT);

        resultPanel.getChildren().setAll(resultTitleLabel, resultMethodBadge, rankingBox, settlementContentBox, drawResultDeskLayer, resultConfirmButton);
        resultOverlay.getChildren().setAll(resultDimmer, resultPanel);
    }

    /**
     * 刷新结果覆盖层显示状态。
     */
    private void refreshResultOverlay() {
        boolean settlementVisible = shouldShowSettlementOverlay();
        boolean visible = (tableState.isRoundResultVisible() || tableState.isMatchFinished()) && !settlementVisible;
        applyResultOverlayLayout();
        boolean simpleDrawLayout = !tableState.isMatchFinished() && isAutoCloseDrawResult();
        resultTitleLabel.setText(tableState.getResultLabel() == null || tableState.getResultLabel().isBlank()
                ? "荒牌流局"
                : tableState.getResultLabel());
        resultMethodBadge.setText(tableState.getResultLabel() == null || tableState.getResultLabel().isBlank()
                ? "结果"
                : tableState.getResultLabel());
        refreshRankingBox();
        settlementContentBox.setVisible(!tableState.isMatchFinished() && !simpleDrawLayout);
        settlementContentBox.setManaged(!tableState.isMatchFinished() && !simpleDrawLayout);
        drawResultDeskLayer.setVisible(simpleDrawLayout);
        drawResultDeskLayer.setManaged(simpleDrawLayout);
        refreshRoundResultContent();
        resultOverlay.setVisible(visible);
        resultOverlay.setManaged(visible);
        if (visible && !resultOverlayWasVisible) {
            playResultEntranceAnimation();
        }
        resultOverlayAutoCloseTransition.stop();
        if (visible && !resultOverlayWasVisible) {
            drawResultScoreVisible = !tableState.isExhaustiveDraw();
            drawResultScoreRevealTransition.stop();
            if (tableState.isExhaustiveDraw() && !tableState.getSettlementScoreDeltas().isEmpty()) {
                drawResultScoreVisible = false;
                drawResultScoreRevealTransition.playFromStart();
            }
        } else if (!visible) {
            drawResultScoreRevealTransition.stop();
            drawResultScoreVisible = false;
        }
        if (visible && !resultOverlayWasVisible) {
            playResultVoiceIfNeeded();
        }
        refreshSettlementOverlay();
        resultOverlayWasVisible = visible;
    }

    private void applyResultOverlayLayout() {
        boolean simpleDrawLayout = !tableState.isMatchFinished() && isAutoCloseDrawResult();
        boolean exhaustiveDrawLayout = tableState.isExhaustiveDraw();
        if (simpleDrawLayout) {
            resultPanel.setAlignment(Pos.CENTER);
            resultPanel.setPrefSize(820, 360);
            resultPanel.setMaxSize(820, 360);
            resultPanel.setPadding(new Insets(22));
            resultPanel.setStyle("-fx-background-color: rgba(79,129,184,0.75); "
                    + "-fx-background-radius: 18; -fx-border-radius: 18; "
                    + "-fx-border-color: rgba(215,235,255,0.85); -fx-border-width: 2;");

            resultTitleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, exhaustiveDrawLayout ? 68 : 42));
            resultTitleLabel.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.52), 12, 0.2, 0, 2);");
            StackPane.setAlignment(resultTitleLabel, Pos.TOP_CENTER);
            StackPane.setMargin(resultTitleLabel, new Insets(34, 0, 0, 0));
            resultTitleLabel.setTranslateY(0);

            resultMethodBadge.setVisible(false);
            resultMethodBadge.setManaged(false);

            settlementContentBox.setVisible(false);
            settlementContentBox.setManaged(false);
            drawResultDeskLayer.setVisible(true);
            drawResultDeskLayer.setManaged(true);
            resultConfirmButton.setVisible(true);
            resultConfirmButton.setManaged(true);
            resultConfirmButton.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 24));
            resultConfirmButton.setPrefWidth(220);
            resultConfirmButton.setPrefHeight(68);
            resultConfirmButton.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-text-fill: white; "
                    + "-fx-background-radius: 10; -fx-border-radius: 10; "
                    + "-fx-border-color: rgba(255,255,255,0.35); -fx-border-width: 1.5;");
            StackPane.setAlignment(resultConfirmButton, Pos.BOTTOM_CENTER);
            StackPane.setMargin(resultConfirmButton, new Insets(0, 0, 24, 0));
            resultConfirmButton.setTranslateY(0);
            rankingBox.setVisible(false);
            rankingBox.setManaged(false);
        } else {
            resultPanel.setAlignment(Pos.CENTER);
            resultPanel.setPrefSize(980, 470);
            resultPanel.setMaxSize(980, 470);
            resultPanel.setPadding(new Insets(28));
            resultPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #6ea3d7, #4f81b8); "
                    + "-fx-background-radius: 18; -fx-border-radius: 18; "
                    + "-fx-border-color: #d7ebff; -fx-border-width: 2;");

            resultTitleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 36));
            resultTitleLabel.setStyle("-fx-text-fill: white;");
            StackPane.setAlignment(resultTitleLabel, Pos.TOP_LEFT);
            StackPane.setMargin(resultTitleLabel, new Insets(8, 0, 0, 8));
            resultTitleLabel.setTranslateY(0);

            resultMethodBadge.setVisible(true);
            resultMethodBadge.setManaged(true);
            StackPane.setAlignment(resultMethodBadge, Pos.TOP_LEFT);
            StackPane.setMargin(resultMethodBadge, new Insets(56, 0, 0, 8));

            settlementContentBox.setAlignment(Pos.TOP_LEFT);
            StackPane.setAlignment(settlementContentBox, Pos.TOP_LEFT);
            StackPane.setMargin(settlementContentBox, new Insets(110, 0, 0, 24));
            drawResultDeskLayer.setVisible(false);
            drawResultDeskLayer.setManaged(false);
            resultConfirmButton.setVisible(true);
            resultConfirmButton.setManaged(true);
            resultConfirmButton.setTranslateY(0);
        }
    }

    /**
     * 隐藏结果覆盖层。
     */
    private void hideResultOverlay() {
        resultOverlayAutoCloseTransition.stop();
        drawResultScoreRevealTransition.stop();
        if (resultEntranceAnimation != null) {
            resultEntranceAnimation.stop();
            resultEntranceAnimation = null;
        }
        resultOverlay.setVisible(false);
        resultOverlay.setManaged(false);
        resultOverlayWasVisible = false;
        drawResultScoreVisible = false;
        if (gameModel != null && tableState.isRoundResultVisible() && tableState.isExhaustiveDraw() && !tableState.isMatchFinished()) {
            gameModel.finalizeSettlement();
            refreshFromModel();
        }
        if (gameModel != null && tableState.isRoundResultVisible() && !tableState.isMatchFinished()) {
            gameModel.advanceRoundFlow();
            refreshFromModel();
            playNextAiTurnIfNeeded();
        }
    }

    private boolean shouldShowSettlementOverlay() {
        return tableState.isRoundResultVisible()
                && !tableState.isMatchFinished()
                && !tableState.isExhaustiveDraw()
                && ("荣和".equals(tableState.getResultLabel())
                || "自摸".equals(tableState.getResultLabel())
                || "流局满贯".equals(tableState.getResultLabel()));
    }

    private boolean isAutoCloseDrawResult() {
        if (!tableState.isRoundResultVisible()) {
            return false;
        }
        String label = tableState.getResultLabel();
        return tableState.isExhaustiveDraw()
                || "九种九牌".equals(label)
                || "四家立直".equals(label)
                || "四杠散了".equals(label)
                || "四风连打".equals(label);
    }

    private void playResultVoiceIfNeeded() {
        String label = tableState.getResultLabel();
        if ("九种九牌".equals(label)) {
            audioManager.playAbortiveDrawVoice("99");
        } else if ("四杠散了".equals(label)) {
            audioManager.playAbortiveDrawVoice("4kang");
        } else if ("四风连打".equals(label)) {
            audioManager.playAbortiveDrawVoice("4feng");
        }
    }

    private void refreshSettlementOverlay() {
        if (!shouldShowSettlementOverlay()) {
            settlementRevealDelayTransition.stop();
            settlementAutoCloseTransition.stop();
            settlementOverlayView.refresh(new SettlementOverlayData(
                    false, "", Wind.EAST, Wind.EAST, List.of(), List.of(), null, List.of(), 0, List.of(), 0, List.of(), 0, 0, 0, "", List.of(), false
            ));
            return;
        }

        if (!settlementOverlayView.isVisible() && settlementRevealDelayTransition.getStatus() != Animation.Status.RUNNING) {
            settlementRevealDelayTransition.playFromStart();
            settlementOverlayView.refresh(new SettlementOverlayData(
                    false, "", Wind.EAST, Wind.EAST, List.of(), List.of(), null, List.of(), 0, List.of(), 0, List.of(), 0, 0, 0, "", List.of(), false
            ));
            return;
        }

        if (settlementOverlayView.isVisible()) {
            settlementOverlayView.refresh(createSettlementOverlayData());
        }
    }

    private void showSettlementOverlayNow() {
        if (!shouldShowSettlementOverlay()) {
            return;
        }
        settlementOverlayView.refresh(createSettlementOverlayData());
        settlementOverlayView.playEntranceAnimation(Duration.seconds(0.5));
        settlementOverlayView.playContentRevealAnimation();
        settlementAutoCloseTransition.setDuration(settlementOverlayView.getContentRevealDuration().add(Duration.seconds(5)));
        settlementAutoCloseTransition.playFromStart();
    }

    private void hideSettlementOverlay() {
        settlementRevealDelayTransition.stop();
        settlementAutoCloseTransition.stop();
        if (gameModel != null) {
            gameModel.finalizeSettlement();
            refreshFromModel();
        }
        settlementOverlayView.refresh(new SettlementOverlayData(
                false, "", Wind.EAST, Wind.EAST, List.of(), List.of(), null, List.of(), 0, List.of(), 0, List.of(), 0, 0, 0, "", List.of(), false
        ));
        if (gameModel != null && tableState.isRoundResultVisible() && !tableState.isMatchFinished()) {
            gameModel.advanceRoundFlow();
            refreshFromModel();
            playNextAiTurnIfNeeded();
        }
    }

    /**
     * 刷新终局排名展示。
     */
    private void refreshRankingBox() {
        rankingBox.getChildren().clear();
        if (!tableState.isMatchFinished()) {
            rankingBox.setVisible(false);
            rankingBox.setManaged(false);
            return;
        }

        rankingBox.setVisible(true);
        rankingBox.setManaged(true);
        int rank = 1;
        for (PlayerSeatState seat : tableState.getRankingSeats()) {
            Label line = new Label(rank + ". " + seat.getName() + "  " + seat.getScore());
            line.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 24));
            line.setStyle("-fx-text-fill: rgba(245,247,255,0.96);");
            rankingBox.getChildren().add(line);
            rank++;
        }
    }

    private void refreshRoundResultContent() {
        if (tableState.isMatchFinished()) {
            drawResultDeskLayer.getChildren().clear();
            exhaustiveDrawTenpaiBox.getChildren().clear();
            return;
        }

        if (!isAutoCloseDrawResult()) {
            drawResultDeskLayer.getChildren().clear();
            exhaustiveDrawTenpaiBox.getChildren().clear();
            settlementHandBox.setVisible(false);
            settlementHandBox.setManaged(false);
            settlementOpenMeldsBox.setVisible(false);
            settlementOpenMeldsBox.setManaged(false);
            settlementWinningTileBox.setVisible(false);
            settlementWinningTileBox.setManaged(false);
            settlementDoraBox.setVisible(false);
            settlementDoraBox.setManaged(false);
            settlementHintLabel.setText("");
            settlementHintLabel.setVisible(false);
            settlementHintLabel.setManaged(false);
            return;
        }

        settlementHintLabel.setText("");
        settlementHintLabel.setVisible(false);
        settlementHintLabel.setManaged(false);
        settlementHandBox.setVisible(false);
        settlementHandBox.setManaged(false);
        settlementOpenMeldsBox.setVisible(false);
        settlementOpenMeldsBox.setManaged(false);
        settlementWinningTileBox.setVisible(false);
        settlementWinningTileBox.setManaged(false);
        settlementDoraBox.setVisible(false);
        settlementDoraBox.setManaged(false);

        drawResultDeskLayer.getChildren().clear();
        exhaustiveDrawTenpaiBox.getChildren().clear();
        if (shouldShowDrawResultScoreBox()) {
            Pane scoreChangeBox = createDrawResultScoreChangeBox();
            if (scoreChangeBox != null) {
                drawResultDeskLayer.getChildren().add(scoreChangeBox);
            }
        }
    }

    private Pane createExhaustiveDrawBackdropPanel() {
        if (!isAutoCloseDrawResult()) {
            return null;
        }
        Region panel = new Region();
        panel.setPrefSize(820, 360);
        panel.setStyle("-fx-background-color: rgba(79,129,184,0.75); "
                + "-fx-border-color: rgba(215,235,255,0.85); -fx-border-width: 2; "
                + "-fx-background-radius: 18; -fx-border-radius: 18;");
        StackPane container = new StackPane(panel);
        container.setAlignment(Pos.CENTER);
        container.setPrefSize(DESIGN_WIDTH, TABLE_AREA_HEIGHT);
        container.setMaxSize(DESIGN_WIDTH, TABLE_AREA_HEIGHT);
        container.setPickOnBounds(false);
        return container;
    }

    private List<PlayerSeatState> resolveDrawResultDisplaySeats() {
        if (tableState.isExhaustiveDraw()) {
            return tableState.getExhaustiveDrawTenpaiSeats();
        }
        if ("九种九牌".equals(tableState.getResultLabel())) {
            List<PlayerSeatState> seats = new ArrayList<>();
            for (PlayerSeatState seat : tableState.getSeats()) {
                if (seat.hasDrawnTile()) {
                    seats.add(seat);
                }
            }
            return seats;
        }
        if ("四家立直".equals(tableState.getResultLabel())) {
            return tableState.getSeats();
        }
        if ("三家和了".equals(tableState.getResultLabel())) {
            List<PlayerSeatState> seats = new ArrayList<>();
            for (PlayerSeatState seat : tableState.getSeats()) {
                if (tableState.getSettlementScoreDeltas().getOrDefault(seat.getSide(), 0) > 0) {
                    seats.add(seat);
                }
            }
            return seats;
        }
        return List.of();
    }

    private Pane createDrawResultScoreChangeBox() {
        Map<TableSide, Integer> scoreDeltas = tableState.getSettlementScoreDeltas();
        if (scoreDeltas.isEmpty()) {
            return null;
        }

        GridPane box = new GridPane();
        box.setAlignment(Pos.CENTER);
        box.setHgap(12);
        box.setVgap(12);
        boolean exhaustiveDrawLayout = tableState.isExhaustiveDraw();
        box.setPadding(exhaustiveDrawLayout ? new Insets(20, 32, 20, 32) : new Insets(12, 18, 12, 18));
        box.setStyle(exhaustiveDrawLayout
                ? "-fx-background-color: rgba(0,0,0,0.36); "
                    + "-fx-border-color: rgba(255,255,255,0.18); -fx-border-width: 1; "
                    + "-fx-background-radius: 0; -fx-border-radius: 0;"
                : "-fx-background-color: rgba(31,44,66,0.88); "
                    + "-fx-background-radius: 16; -fx-border-radius: 16; "
                    + "-fx-border-color: rgba(220,235,255,0.75); -fx-border-width: 2;");

        int index = 0;
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            PlayerSeatState seat = getSeat(side);
            int delta = scoreDeltas.getOrDefault(side, 0);
            Label nameLabel = new Label(resolveSettlementSeatLabel(side) + " " + seat.getScore());
            nameLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, exhaustiveDrawLayout ? 18 : 16));
            nameLabel.setStyle("-fx-text-fill: rgba(244,249,255,0.96);");
            nameLabel.setWrapText(true);
            nameLabel.setAlignment(Pos.CENTER);
            nameLabel.setMaxWidth(Double.MAX_VALUE);

            String deltaText = delta > 0 ? "+" + delta : String.valueOf(delta);
            Label deltaLabel = new Label(deltaText);
            deltaLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, exhaustiveDrawLayout ? 18 : 15));
            deltaLabel.setStyle(delta > 0
                    ? "-fx-text-fill: #7df08e;"
                    : delta < 0
                    ? "-fx-text-fill: #ff7b7b;"
                    : "-fx-text-fill: rgba(244,249,255,0.85);");
            deltaLabel.setAlignment(Pos.CENTER);
            deltaLabel.setMaxWidth(Double.MAX_VALUE);

            VBox row = new VBox(4, nameLabel, deltaLabel);
            row.setAlignment(Pos.CENTER);
            row.setPrefWidth(exhaustiveDrawLayout ? 138 : 122);
            row.setMinWidth(exhaustiveDrawLayout ? 138 : 122);
            row.setPadding(new Insets(8, 10, 8, 10));
            row.setStyle("-fx-background-color: rgba(0,0,0,0.18); "
                    + "-fx-border-color: rgba(255,255,255,0.16); -fx-border-width: 1; "
                    + "-fx-background-radius: 8; -fx-border-radius: 8;");
            box.add(row, index % 2, index / 2);
            index++;
        }

        Point2 center = resolveCenterPanelCenter();
        box.applyCss();
        box.layout();
        double width = box.prefWidth(-1);
        double height = box.prefHeight(-1);
        double y = exhaustiveDrawLayout ? center.y - 58 - height / 2 : center.y - height / 2;
        box.relocate(center.x - width / 2, y);
        return box;
    }

    private boolean shouldShowDrawResultScoreBox() {
        if (!tableState.isExhaustiveDraw()) {
            return !tableState.getSettlementScoreDeltas().isEmpty();
        }
        if (pendingNagashiManganWinner(tableState)) {
            return false;
        }
        return drawResultScoreVisible && !tableState.getSettlementScoreDeltas().isEmpty();
    }

    private boolean pendingNagashiManganWinner(MultiPlayerTableState state) {
        return state != null
                && "荒牌流局".equals(state.getResultLabel())
                && state.getSettlementWinnerSide() != null;
    }

    /**
     * 刷新多人和牌结算内容。
     */
    private SettlementOverlayData createSettlementOverlayData() {
        TableSide winnerSide = tableState.getSettlementWinnerSide() == null ? TableSide.BOTTOM : tableState.getSettlementWinnerSide();
        PlayerSeatState winnerSeat = getSeat(winnerSide);
        List<Integer> handTiles = new ArrayList<>(winnerSeat.getVisibleTiles());
        Integer winningTile = tableState.getSettlementWinningTile();
        RiichiSettlementResult settlementResult = tableState.getSettlementResult();
        boolean summaryOnly = false;
        if ("自摸".equals(tableState.getResultLabel()) && winnerSeat.hasDrawnTile() && !handTiles.isEmpty()) {
            if (winningTile == null) {
                winningTile = handTiles.get(handTiles.size() - 1);
            }
            handTiles.remove(handTiles.size() - 1);
        }
        if (summaryOnly) {
            handTiles.clear();
            winningTile = null;
        }

        List<Integer> doraIndicators = new ArrayList<>(tableState.getAllDoraIndicators());
        while (doraIndicators.size() < 5) {
            doraIndicators.add(0);
        }
        List<Integer> uraIndicators = new ArrayList<>(tableState.getAllUraIndicators());
        while (uraIndicators.size() < 5) {
            uraIndicators.add(0);
        }
        List<SettlementOverlayData.ScoreChangeEntry> scoreChangeEntries = new ArrayList<>();
        Map<TableSide, Integer> scoreDeltas = tableState.getSettlementScoreDeltas();
        for (TableSide side : List.of(TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT)) {
            PlayerSeatState seat = getSeat(side);
            int delta = scoreDeltas.getOrDefault(side, 0);
            scoreChangeEntries.add(new SettlementOverlayData.ScoreChangeEntry(
                    resolveSettlementSeatLabel(side),
                    seat.getScore(),
                    delta
            ));
        }
        return new SettlementOverlayData(
                true,
                tableState.getResultLabel(),
                winnerSeat.getSeatWind(),
                resolvePrevailingWind(),
                handTiles,
                summaryOnly ? List.of() : winnerSeat.getOpenMelds(),
                winningTile,
                summaryOnly ? List.of() : doraIndicators,
                summaryOnly ? 0 : tableState.getVisibleDoraIndicators().size(),
                summaryOnly ? List.of() : uraIndicators,
                summaryOnly ? 0 : tableState.getVisibleUraCount(),
                settlementResult.getScoringItems(),
                settlementResult.getHan(),
                settlementResult.getFu(),
                settlementResult.getPoints(),
                resolveSettlementLimitText(settlementResult),
                scoreChangeEntries,
                summaryOnly
        );
    }

    private Wind resolvePrevailingWind() {
        String roundLabel = tableState == null ? "" : tableState.getRoundLabel();
        if (roundLabel == null || roundLabel.isBlank()) {
            return Wind.EAST;
        }
        return switch (roundLabel.charAt(0)) {
            case '南' -> Wind.SOUTH;
            case '西' -> Wind.WEST;
            case '北' -> Wind.NORTH;
            default -> Wind.EAST;
        };
    }

    private Node createSettlementOpenMeldNode(OpenMeld meld, double width, double height) {
        HBox box = new HBox(0);
        box.setAlignment(Pos.BOTTOM_LEFT);
        List<Integer> tiles = meld.getTiles();
        boolean concealedKan = meld.isConcealedKan();
        for (int i = 0; i < tiles.size(); i++) {
            Image image = concealedKan && (i == 0 || i == tiles.size() - 1)
                    ? imageRepository.getBackImage()
                    : imageRepository.getTileImage(tiles.get(i));
            ImageView tileView = new ImageView(image);
            tileView.setFitWidth(width);
            tileView.setFitHeight(height);
            tileView.setPreserveRatio(true);
            box.getChildren().add(tileView);
        }
        return box;
    }

    private String resolveSettlementSeatLabel(TableSide side) {
        return switch (side) {
            case BOTTOM -> "本家";
            case RIGHT -> "下家";
            case TOP -> "对家";
            case LEFT -> "上家";
        };
    }

    private String resolveSettlementLimitText(RiichiSettlementResult settlementResult) {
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
     * 播放结果覆盖层入场动画。
     */
    private void playResultEntranceAnimation() {
        if (resultEntranceAnimation != null) {
            resultEntranceAnimation.stop();
        }

        resultDimmer.setOpacity(0.0);
        resultPanel.setOpacity(0.0);
        resultPanel.setTranslateY(38);
        resultPanel.setScaleX(0.92);
        resultPanel.setScaleY(0.92);

        FadeTransition dimFade = new FadeTransition(Duration.millis(350), resultDimmer);
        dimFade.setFromValue(0.0);
        dimFade.setToValue(1.0);

        FadeTransition panelFade = new FadeTransition(Duration.seconds(2), resultPanel);
        panelFade.setFromValue(0.0);
        panelFade.setToValue(1.0);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(2), resultPanel);
        slide.setFromY(38);
        slide.setToY(0);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(2), resultPanel);
        scale.setFromX(0.92);
        scale.setFromY(0.92);
        scale.setToX(1.0);
        scale.setToY(1.0);

        resultEntranceAnimation = new ParallelTransition(dimFade, panelFade, slide, scale);
        resultEntranceAnimation.play();
    }

    /**
     * 从运行时模型刷新当前桌面。
     */
    private void refreshFromModel() {
        if (gameModel == null) {
            return;
        }
        refreshingFromModel = true;
        tableState = gameModel.createTableStateSnapshot();
        if (!gameModel.hasPendingActionWindow() || !gameModel.isActionVisible(GameAction.CHI)) {
            chiSelectionExpanded = false;
        }
        showScoreDiff = false;
        if (shouldPlayOpeningDealAnimation()) {
            openingDealAnimationRunning = true;
            buildLayout();
            refreshResultOverlay();
            startOpeningDealAnimation();
            refreshingFromModel = false;
            return;
        }
        openingDealAnimationRunning = false;
        buildLayout();
        restoreHeldLocalTingPreviewAfterRefresh();
        refreshResultOverlay();
        playActionAudioIfNeeded();
        refreshingFromModel = false;
    }

    private void restoreHeldLocalTingPreviewAfterRefresh() {
        if (!localTingInfoHoldActive || gameModel == null || localTingPreviewBox == null || localTingPreviewWrapper == null) {
            return;
        }
        List<Integer> tingTiles = gameModel.getLocalCurrentTingTiles();
        if (tingTiles == null || tingTiles.isEmpty()) {
            return;
        }
        localTingPreviewPinned = true;
        populateCurrentLocalTingPreview(localTingPreviewBox, localTingPreviewWrapper, tingTiles, gameModel.isLocalCurrentTingFuriten());
    }

    private void stopAllMultiplayerFeedback() {
        audioManager.stopAll();
        aiDrawPauseTransition.stop();
        aiDiscardPauseTransition.stop();
        localDrawPauseTransition.stop();
        localRiichiAutoDiscardPauseTransition.stop();
        scoreDiffResetTransition.stop();
        resultOverlayAutoCloseTransition.stop();
        settlementRevealDelayTransition.stop();
        settlementAutoCloseTransition.stop();
        if (resultEntranceAnimation != null) {
            resultEntranceAnimation.stop();
        }
        aiAnimationRunning = false;
        openingDealAnimationRunning = false;
    }

    private void playActionAudioIfNeeded() {
        if (gameModel == null) {
            return;
        }
        int queuedVoiceSerial = gameModel.getPendingVoiceActionSerial();
        if (queuedVoiceSerial > 0 && queuedVoiceSerial != lastHandledQueuedVoiceSerial) {
            String queuedVoiceName = gameModel.getPendingVoiceActionName();
            if (queuedVoiceName != null && !queuedVoiceName.isBlank()) {
                audioManager.playActionVoice(queuedVoiceName);
            }
            lastHandledQueuedVoiceSerial = queuedVoiceSerial;
            gameModel.clearPendingVoiceAction();
        }
        int actionSerial = gameModel.getLastActionSerial();
        if (actionSerial <= 0 || actionSerial == lastHandledActionSerial) {
            return;
        }
        lastHandledActionSerial = actionSerial;
        switch (gameModel.getLastActionType()) {
            case DRAW -> audioManager.playDraw();
            case DISCARD -> audioManager.playDiscard();
            case RIICHI -> {
                audioManager.playDiscard();
                audioManager.playActionVoice("riichi");
            }
            case CHI -> audioManager.playActionVoice("chi");
            case PON -> audioManager.playActionVoice("pong");
            case GANG -> audioManager.playActionVoice("kang");
            case RON -> audioManager.playActionVoice("ron");
            case TSUMO -> audioManager.playActionVoice("tsumo");
            default -> {
            }
        }
    }

    /**
     * 如果当前轮到他家，则播放一段摸牌与打牌动画。
     */
    private void playNextAiTurnIfNeeded() {
        if (gameModel == null || gameModel.isShowcaseModeEnabled() || aiAnimationRunning || openingDealAnimationRunning) {
            return;
        }

        if (gameModel.hasPendingLocalDraw()) {
            aiAnimationRunning = true;
            localDrawPauseTransition.playFromStart();
            return;
        }

        if (gameModel.shouldAutoLocalRiichiTsumogiri()) {
            aiAnimationRunning = true;
            localRiichiAutoDiscardPauseTransition.playFromStart();
            return;
        }

        if (!gameModel.hasPendingAiTurn()) {
            return;
        }

        if (allowOpponentHandControl && gameModel.isPendingAiReadyToDiscard()) {
            return;
        }

        aiAnimationRunning = true;
        if (gameModel.isPendingAiReadyToDiscard()) {
            aiDiscardPauseTransition.playFromStart();
            return;
        }
        aiDrawPauseTransition.playFromStart();
    }

    /**
     * 判断当前是否应播放开局配牌动画。
     *
     * @return 若应播放则返回 true
     */
    private boolean shouldPlayOpeningDealAnimation() {
        if (gameModel == null || gameModel.isShowcaseModeEnabled() || gameModel.isDebugRoundLoaded() || tableState.isExhaustiveDraw() || tableState.isMatchFinished()) {
            return false;
        }
        for (PlayerSeatState seat : tableState.getSeats()) {
            if (!seat.getRiverTiles().isEmpty()) {
                return false;
            }
        }
        return tableState.getSeats().stream().mapToInt(PlayerSeatState::getConcealedTileCount).sum() >= 53;
    }

    /**
     * 启动开局配牌动画。
     */
    private void startOpeningDealAnimation() {
        if (openingDealLayer == null) {
            finishOpeningDealAnimation();
            return;
        }

        SequentialTransition sequence = new SequentialTransition();
        TableSide dealerSide = resolveDealerSide();
        TableSide[] order = new TableSide[]{
                dealerSide,
                nextClockwiseSide(dealerSide),
                nextClockwiseSide(nextClockwiseSide(dealerSide)),
                nextClockwiseSide(nextClockwiseSide(nextClockwiseSide(dealerSide)))
        };

        for (int round = 0; round < 3; round++) {
            for (TableSide side : order) {
                sequence.getChildren().add(createDealStepTransition(side, 4));
            }
        }

        for (TableSide side : order) {
            sequence.getChildren().add(createDealStepTransition(side, side == dealerSide ? 2 : 1));
        }

        PauseTransition finishPause = new PauseTransition(Duration.millis(220));
        finishPause.setOnFinished(event -> finishOpeningDealAnimation());
        sequence.getChildren().add(finishPause);
        sequence.play();
    }

    /**
     * 结束开局配牌动画并切回正常流程。
     */
    private void finishOpeningDealAnimation() {
        openingDealAnimationRunning = false;
        openingDealLayer = null;
        buildLayout();
        refreshResultOverlay();
        playNextAiTurnIfNeeded();
    }

    /**
     * 创建一次配牌步骤。
     *
     * @param side 方位
     * @param count 本次增加张数
     * @return 步骤动画
     */
    private PauseTransition createDealStepTransition(TableSide side, int count) {
        PauseTransition step = new PauseTransition(Duration.millis(180));
        step.setOnFinished(event -> appendOpeningDealTiles(side, count));
        return step;
    }

    /**
     * 在开局配牌层中给指定方位追加牌背。
     *
     * @param side 方位
     * @param count 增加张数
     */
    private void appendOpeningDealTiles(TableSide side, int count) {
        if (openingDealLayer == null) {
            return;
        }
        if (count > 0) {
            audioManager.playOpeningDraw();
        }
        Node node = openingDealLayer.lookup("#opening-" + side.name().toLowerCase());
        if (!(node instanceof Pane target)) {
            return;
        }
        int existing = target.getChildren().size();
        for (int i = 0; i < count; i++) {
            target.getChildren().add(createOpeningDealTile(side, existing + i));
        }
    }

    /**
     * 创建开局配牌动画层。
     *
     * @return 动画层
     */
    private Pane createOpeningDealLayer() {
        Pane layer = new Pane();
        layer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        layer.setMouseTransparent(true);

        Pane topBox = new Pane();
        topBox.setId("opening-top");
        topBox.setPrefSize(700, OPP_TILE_HEIGHT);
        topBox.relocate(735.0, 64.0);

        Pane rightBox = new Pane();
        rightBox.setId("opening-right");
        rightBox.setPrefSize(OPP_TILE_HEIGHT, 700);
        rightBox.relocate(1620.0, 268.0);

        Pane bottomBox = new Pane();
        bottomBox.setId("opening-bottom");
        bottomBox.setPrefSize(1400, SELF_TILE_HEIGHT);
        bottomBox.relocate(HAND_BAND_LEFT_RESERVED_WIDTH + HAND_BAND_CONTENT_PADDING, HAND_BAND_TOP_Y);

        Pane leftBox = new Pane();
        leftBox.setId("opening-left");
        leftBox.setPrefSize(OPP_TILE_HEIGHT, 700);
        leftBox.relocate(180.0, 260.0);

        layer.getChildren().addAll(topBox, rightBox, bottomBox, leftBox);
        return layer;
    }

    /**
     * 创建开局动画中的单张牌背。
     *
     * @param side 方位
     * @param index 当前索引
     * @return 牌背节点
     */
    private Node createOpeningDealTile(TableSide side, int index) {
        return switch (side) {
            case TOP -> createStaticDealTile(
                    (13 - index) * OPP_TILE_WIDTH - 30,
                    0,
                    OPP_TILE_WIDTH,
                    OPP_TILE_HEIGHT,
                    180
            );
            case RIGHT -> createStaticDealTile(
                    0,
                    (13 - index) * OPP_TILE_WIDTH - 55,
                    OPP_TILE_WIDTH,
                    OPP_TILE_HEIGHT,
                    -90
            );
            case BOTTOM -> createStaticDealTile(index * SELF_TILE_WIDTH, 0, SELF_TILE_WIDTH, SELF_TILE_HEIGHT, 0);
            case LEFT -> createStaticDealTile(0, index * OPP_TILE_WIDTH, OPP_TILE_WIDTH, OPP_TILE_HEIGHT, 90);
        };
    }

    /**
     * 创建静态牌背节点。
     *
     * @param x 横坐标
     * @param y 纵坐标
     * @param width 宽度
     * @param height 高度
     * @param rotation 旋转角度
     * @return 牌背节点
     */
    private Node createStaticDealTile(double x, double y, double width, double height, double rotation) {
        ImageView tileView = new ImageView(imageRepository.getBackImage());
        tileView.setFitWidth(width);
        tileView.setFitHeight(height);
        tileView.setPreserveRatio(false);
        tileView.setRotate(rotation);

        double wrapperWidth = Math.abs(rotation) == 90 ? height : width;
        double wrapperHeight = Math.abs(rotation) == 90 ? width : height;
        StackPane wrapper = new StackPane(tileView);
        wrapper.setPrefSize(wrapperWidth, wrapperHeight);
        wrapper.relocate(x, y);
        return wrapper;
    }

    private Image resolveOpponentBackImage(TableSide side) {
        return switch (side) {
            case LEFT -> imageRepository.getLeftHandBackImage();
            case TOP -> imageRepository.getTopHandBackImage();
            case RIGHT -> imageRepository.getRightHandBackImage();
            default -> imageRepository.getBackImage();
        };
    }

    /**
     * 获取当前庄家所在方位。
     *
     * @return 庄家方位
     */
    private TableSide resolveDealerSide() {
        for (PlayerSeatState seat : tableState.getSeats()) {
            if (seat.getSeatWind() == Wind.EAST) {
                return seat.getSide();
            }
        }
        return TableSide.BOTTOM;
    }

    /**
     * 获取逆时针下一家。
     *
     * @param side 当前方位
     * @return 逆时针下一家
     */
    private TableSide nextClockwiseSide(TableSide side) {
        return switch (side) {
            case BOTTOM -> TableSide.RIGHT;
            case RIGHT -> TableSide.TOP;
            case TOP -> TableSide.LEFT;
            case LEFT -> TableSide.BOTTOM;
        };
    }

    /**
     * 获取逆时针下一家。
     *
     * @param side 当前方位
     * @return 逆时针下一家
     */
    private TableSide nextCounterClockwiseSide(TableSide side) {
        return switch (side) {
            case BOTTOM -> TableSide.LEFT;
            case LEFT -> TableSide.TOP;
            case TOP -> TableSide.RIGHT;
            case RIGHT -> TableSide.BOTTOM;
        };
    }

    /**
     * 根据风位返回旋转角度。
     *
     * @param wind 风位
     * @return 旋转角度
     */
    private double resolveWindRotation(Wind wind) {
        return switch (wind) {
            case EAST -> 0;
            case SOUTH -> -90;
            case WEST -> -180;
            case NORTH -> -270;
        };
    }

    /**
     * 根据固定方位返回组件朝向。
     *
     * @param side 固定方位
     * @return 旋转角度
     */
    private double resolveSideRotation(TableSide side) {
        return switch (side) {
            case BOTTOM -> 0;
            case RIGHT -> -90;
            case TOP -> -180;
            case LEFT -> 90;
        };
    }

    /**
     * 判断牌河是否为横向文本框。
     *
     * @param side 方位
     * @return 若为横向则返回 true
     */
    private boolean isHorizontalRiver(TableSide side) {
        return side == TableSide.TOP || side == TableSide.BOTTOM;
    }

    /**
     * 获取某家牌河的基础旋转角度。
     *
     * @param side 方位
     * @return 角度
     */
    private double resolveRiverBaseRotation(TableSide side) {
        return switch (side) {
            case BOTTOM -> 0;
            case RIGHT -> -90;
            case TOP -> 180;
            case LEFT -> 90;
        };
    }

    /**
     * 获取牌河单张牌实际旋转角度。
     *
     * @param side 方位
     * @param riichiTile 是否为立直横牌
     * @return 旋转角度
     */
    private double resolveRiverTileRotation(TableSide side, boolean riichiTile) {
        if (!riichiTile) {
            return resolveRiverBaseRotation(side);
        }
        return switch (side) {
            case BOTTOM -> -90;
            case TOP -> 90;
            case RIGHT -> 180;
            case LEFT -> 0;
        };
    }

    /**
     * 获取他家手牌牌背朝向。
     *
     * @param side 方位
     * @return 旋转角度
     */
    private double resolveOpponentHandBoardRotation(TableSide side) {
        return switch (side) {
            case TOP -> 180;
            case RIGHT -> 90;
            case LEFT -> -90;
            case BOTTOM -> 0;
        };
    }

    /**
     * 将“底部文本框”的逻辑坐标映射到各家牌河。
     *
     * @param side 方位
     * @param localCol 底部文本框列
     * @param localRow 底部文本框行
     * @return 目标槽位
     */
    private SlotPosition resolveRiverSlot(
            TableSide side,
            double localX,
            double localY,
            double wrapperWidth,
            double wrapperHeight,
            double boxWidth,
            double boxHeight
    ) {
        return switch (side) {
            case BOTTOM -> new SlotPosition(localX, localY);
            case TOP -> new SlotPosition(
                    boxWidth - wrapperWidth - localX,
                    boxHeight - wrapperHeight - localY
            );
            case RIGHT -> new SlotPosition(
                    localY,
                    boxHeight - wrapperHeight - localX
            );
            case LEFT -> new SlotPosition(
                    boxWidth - wrapperWidth - localY,
                    localX
            );
        };
    }

    /**
     * 计算立直宣言牌所在同巡里，后续牌需要整体右移的距离。
     *
     * @param seat 座位
     * @param localRow 当前行
     * @param localCol 当前列
     * @return 让位距离
     */
    private double resolveRiichiRowShift(PlayerSeatState seat, int localRow, int localCol) {
        int riichiIndex = seat.getRiichiTileIndex();
        if (riichiIndex < 0) {
            return 0;
        }

        int riichiRow = riichiIndex / RIVER_COLUMNS;
        int riichiCol = riichiIndex % RIVER_COLUMNS;
        if (riichiRow != localRow || localCol <= riichiCol) {
            return 0;
        }
        return RIICHI_RIVER_EXTRA_SPAN;
    }

    /**
     * 统计给定牌之前已经出现的横置牌额外占用。
     *
     * @param seat 座位
     * @param exclusiveIndex 截止下标（不含）
     * @return 额外占用次数
     */
    private int countRiichiExtraBefore(PlayerSeatState seat, int exclusiveIndex) {
        if (seat.getRiichiTileIndex() < 0 || seat.getRiichiTileIndex() >= exclusiveIndex) {
            return 0;
        }
        return 1;
    }

    /**
     * 根据风位返回角标颜色。
     *
     * @param wind 风位
     * @return 背景色
     */
    private String resolveWindBadgeColor(Wind wind) {
        return wind == Wind.EAST ? "#d04048" : "#454d77";
    }

    /**
     * 创建立直棒展示节点。
     *
     * @param side 方位
     * @param layoutX 横坐标
     * @param layoutY 纵坐标
     * @return 节点
     */
    private Node createRiichiStick(TableSide side, Point2 origin, double offsetX, double offsetY) {
        Region spacer = new Region();
        spacer.setPrefSize(0, 0);
        placeByOrigin(spacer, origin, offsetX, offsetY);
        if (!DEBUG_ALWAYS_SHOW_DECORATIONS && (gameModel == null || !gameModel.isRiichiStickVisible(side))) {
            spacer.setVisible(false);
            spacer.setManaged(false);
            return spacer;
        }

        boolean horizontal = side == TableSide.TOP || side == TableSide.BOTTOM;
        double imageWidth = 123;
        double imageHeight = 27;
        double wrapperWidth = horizontal ? imageWidth : imageHeight;
        double wrapperHeight = horizontal ? imageHeight : imageWidth;

        ImageView stickImageView = new ImageView(imageRepository.getRiichiStickImage());
        stickImageView.setFitWidth(imageWidth);
        stickImageView.setFitHeight(imageHeight);
        stickImageView.setPreserveRatio(true);
        if (side == TableSide.RIGHT) {
            stickImageView.setRotate(90);
        } else if (side == TableSide.LEFT) {
            stickImageView.setRotate(-90);
        } else if (side == TableSide.TOP) {
            stickImageView.setRotate(180);
        }

        StackPane stick = new StackPane(stickImageView);
        stick.setPrefSize(wrapperWidth, wrapperHeight);
        stick.setMinSize(wrapperWidth, wrapperHeight);
        stick.setMaxSize(wrapperWidth, wrapperHeight);
        placeByOrigin(stick, origin, offsetX, offsetY);
        return stick;
    }

    /**
     * 创建风盘四边的行动提示组件。
     *
     * @param side 固定方位
     * @param origin 风盘中心原点
     * @param offsetX 偏移
     * @param offsetY 偏移
     * @return 行动提示节点
     */
    private Node createActionPrompt(TableSide side, Point2 origin, double offsetX, double offsetY) {
        StackPane box = new StackPane();
        box.setPrefSize(side == TableSide.TOP || side == TableSide.BOTTOM ? 144 : 24,
                side == TableSide.TOP || side == TableSide.BOTTOM ? 24 : 144);
        placeByOrigin(box, origin, offsetX, offsetY);

        if (gameModel == null || gameModel.getActionPromptSide() != side) {
            box.setVisible(false);
            box.setManaged(false);
            return box;
        }

        Region indicator = new Region();
        indicator.setPrefSize(side == TableSide.TOP || side == TableSide.BOTTOM ? 144 : 24,
                side == TableSide.TOP || side == TableSide.BOTTOM ? 24 : 144);
        indicator.setStyle("-fx-background-color: #FFEC6C; -fx-background-radius: 4;");
        box.getChildren().add(indicator);

        FadeTransition blink = new FadeTransition(Duration.millis(650), box);
        blink.setFromValue(1.0);
        blink.setToValue(0.08);
        blink.setCycleCount(Animation.INDEFINITE);
        blink.setAutoReverse(true);
        blink.play();
        return box;
    }

    /**
     * 表示二维直角坐标系中的一点。
     */
    private static final class Point2 {
        private final double x;
        private final double y;

        private Point2(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * 表示牌河中的离散槽位坐标。
     */
    private static final class SlotPosition {
        private final double pixelX;
        private final double pixelY;

        private SlotPosition(double pixelX, double pixelY) {
            this.pixelX = pixelX;
            this.pixelY = pixelY;
        }
    }
}
