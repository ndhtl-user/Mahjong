package gui;

import javafx.animation.FadeTransition;
import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import model.OpenMeld;
import model.Wind;
import win.RiichiYaku;
import win.ScoringItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 可复用的结算覆盖层。
 */
public class SettlementOverlayView extends StackPane {
    private final TileImageRepository imageRepository;
    private final AudioManager audioManager;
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
    private final GridPane settlementScoreChangeBox = new GridPane();
    private final Button settlementPeekButton = new Button("👁");
    private final VBox settlementHanCard = new VBox();
    private final VBox settlementFuCard = new VBox();
    private final VBox settlementPointCard = new VBox();
    private final StackPane settlementLimitCard = new StackPane();
    private final VBox settlementScoreChangeCard = new VBox();
    private final VBox settlementHandSection = new VBox(8);
    private final VBox settlementDoraSection = new VBox(8);
    private final VBox settlementYakuSection = new VBox(10);
    private final HBox settlementLowerRow = new HBox(28);
    private Animation contentRevealAnimation;
    private int contentRevealSerial;
    private List<ScoringItem> currentSortedScoringItems = List.of();
    private Wind currentSeatWind = Wind.EAST;
    private Wind currentPrevailingWind = Wind.EAST;
    private Runnable onConfirm = () -> {
    };

    public SettlementOverlayView(TileImageRepository imageRepository) {
        this(imageRepository, null);
    }

    public SettlementOverlayView(TileImageRepository imageRepository, AudioManager audioManager) {
        this.imageRepository = imageRepository;
        this.audioManager = audioManager;
        buildLayout();
    }

    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm == null ? () -> {
        } : onConfirm;
    }

    public void refresh(SettlementOverlayData data) {
        boolean visible = data != null && data.isVisible();
        setVisible(visible);
        setManaged(visible);
        if (!visible || data == null) {
            setPeekMode(false);
            return;
        }

        settlementMethodBadge.setText(data.getMethodLabel());
        currentSeatWind = data.getSeatWind();
        currentPrevailingWind = data.getPrevailingWind();
        settlementHandBox.getChildren().setAll(createTileNodes(data.getHandTiles(), 52, 78));
        settlementOpenMeldsBox.getChildren().clear();
        for (OpenMeld meld : data.getOpenMelds()) {
            settlementOpenMeldsBox.getChildren().add(createOpenMeldNode(meld));
        }

        settlementWinningTileBox.getChildren().clear();
        if (data.getWinningTile() != null) {
            settlementWinningTileBox.getChildren().add(createImageView(imageRepository.getTileImage(data.getWinningTile()), 52, 78));
        }

        settlementDoraBox.getChildren().setAll(createIndicatorNodes(data.getAllDoraIndicators(), data.getVisibleDoraCount()));
        settlementUraDoraBox.getChildren().setAll(createIndicatorNodes(data.getAllUraIndicators(), data.getVisibleUraCount()));
        settlementHanValueLabel.setText(String.valueOf(data.getHan()));
        settlementFuValueLabel.setText(String.valueOf(data.getFu()));
        settlementPointValueLabel.setText(String.valueOf(data.getPoints()));
        settlementLimitLabel.setText(data.getLimitText());
        settlementLimitLabel.getParent().setVisible(!settlementLimitLabel.getText().isEmpty());
        settlementLimitLabel.getParent().setManaged(!settlementLimitLabel.getText().isEmpty());
        currentSortedScoringItems = sortSettlementItems(data.getScoringItems());
        settlementYakuPane.getChildren().setAll(createSettlementYakuNodes(currentSortedScoringItems));
        settlementScoreChangeBox.getChildren().clear();
        List<Node> scoreChangeNodes = createScoreChangeNodes(data.getScoreChangeEntries());
        for (int i = 0; i < scoreChangeNodes.size(); i++) {
            settlementScoreChangeBox.add(scoreChangeNodes.get(i), i % 2, i / 2);
        }

        boolean hasYakuman = data.getScoringItems().stream().anyMatch(ScoringItem::isYakuman);
        boolean hideHanFu = hasYakuman || "流局满贯".equals(data.getMethodLabel());
        boolean summaryOnly = data.isSummaryOnly();
        setScoreCardVisible(settlementHanValueLabel, !hideHanFu && !summaryOnly);
        setScoreCardVisible(settlementFuValueLabel, !hideHanFu && !summaryOnly);
        settlementHandSection.setVisible(!summaryOnly);
        settlementHandSection.setManaged(!summaryOnly);
        settlementDoraSection.setVisible(!summaryOnly);
        settlementDoraSection.setManaged(!summaryOnly);
        settlementYakuSection.setVisible(!summaryOnly);
        settlementYakuSection.setManaged(!summaryOnly);
    }

    public void playEntranceAnimation(Duration duration) {
        settlementDimmer.setOpacity(0.0);
        settlementPanel.setOpacity(0.0);
        settlementPanel.setTranslateY(38);
        settlementPanel.setScaleX(0.92);
        settlementPanel.setScaleY(0.92);

        FadeTransition dimFade = new FadeTransition(duration, settlementDimmer);
        dimFade.setFromValue(0.0);
        dimFade.setToValue(1.0);

        FadeTransition panelFade = new FadeTransition(duration, settlementPanel);
        panelFade.setFromValue(0.0);
        panelFade.setToValue(1.0);

        TranslateTransition slide = new TranslateTransition(duration, settlementPanel);
        slide.setFromY(38);
        slide.setToY(0);

        ScaleTransition scale = new ScaleTransition(duration, settlementPanel);
        scale.setFromX(0.92);
        scale.setFromY(0.92);
        scale.setToX(1.0);
        scale.setToY(1.0);

        new ParallelTransition(dimFade, panelFade, slide, scale).play();
    }

    public void playContentRevealAnimation() {
        if (!isVisible()) {
            return;
        }
        if (contentRevealAnimation != null) {
            contentRevealAnimation.stop();
        }
        contentRevealSerial++;
        int revealSerial = contentRevealSerial;

        List<Node> yakuNodes = new ArrayList<>(settlementYakuPane.getChildren());
        for (Node node : yakuNodes) {
            node.setOpacity(0.0);
            node.setTranslateX(36);
        }

        boolean showHan = settlementHanCard.isManaged();
        boolean showFu = settlementFuCard.isManaged();
        boolean showLimit = settlementLimitCard.isManaged();
        boolean summaryOnly = !settlementYakuSection.isManaged();
        prepareRevealNode(settlementHanCard, showHan);
        prepareRevealNode(settlementFuCard, showFu);
        prepareRevealNode(settlementPointCard, true);
        prepareRevealNode(settlementLimitCard, showLimit);
        prepareRevealNode(settlementScoreChangeCard, true);

        SequentialTransition sequence = new SequentialTransition();
        sequence.getChildren().add(new javafx.animation.PauseTransition(Duration.seconds(1)));
        if (summaryOnly) {
            javafx.animation.PauseTransition showPointsPause = new javafx.animation.PauseTransition(Duration.seconds(1));
            showPointsPause.setOnFinished(event -> {
                setRevealNodeVisible(settlementPointCard, true);
                if (audioManager != null && !currentSortedScoringItems.isEmpty()) {
                    audioManager.playYakuVoice(currentSortedScoringItems.get(0), currentSeatWind, currentPrevailingWind, currentSortedScoringItems);
                }
            });
            sequence.getChildren().add(showPointsPause);

            javafx.animation.PauseTransition showLimitAndScorePause = new javafx.animation.PauseTransition(Duration.seconds(1));
            showLimitAndScorePause.setOnFinished(event -> {
                setRevealNodeVisible(settlementLimitCard, showLimit);
                setRevealNodeVisible(settlementScoreChangeCard, true);
                if (audioManager != null && showLimit) {
                    audioManager.playPointVoice(settlementLimitLabel.getText());
                }
            });
            sequence.getChildren().add(showLimitAndScorePause);
            contentRevealAnimation = sequence;
            contentRevealAnimation.playFromStart();
            return;
        }
        PauseTransition startPause = new PauseTransition(Duration.seconds(1));
        startPause.setOnFinished(event -> playYakuRevealStep(yakuNodes, 0, showHan, showFu, showLimit, revealSerial));
        contentRevealAnimation = startPause;
        contentRevealAnimation.playFromStart();
    }

    public Duration getContentRevealDuration() {
        int yakuCount = settlementYakuPane.getChildren().size();
        double totalSeconds = 1.0 + yakuCount * 2.0 + 3.0;
        return Duration.seconds(totalSeconds);
    }

    private void playYakuRevealStep(List<Node> yakuNodes, int index, boolean showHan, boolean showFu, boolean showLimit, int revealSerial) {
        if (revealSerial != contentRevealSerial || !isVisible()) {
            return;
        }
        if (index >= yakuNodes.size()) {
            SequentialTransition tailSequence = new SequentialTransition();
            javafx.animation.PauseTransition showHanFuPause = new javafx.animation.PauseTransition(Duration.seconds(1));
            showHanFuPause.setOnFinished(event -> {
                if (revealSerial != contentRevealSerial) {
                    return;
                }
                setRevealNodeVisible(settlementHanCard, showHan);
                setRevealNodeVisible(settlementFuCard, showFu);
            });
            tailSequence.getChildren().add(showHanFuPause);

            javafx.animation.PauseTransition showPointsPause = new javafx.animation.PauseTransition(Duration.seconds(1));
            showPointsPause.setOnFinished(event -> {
                if (revealSerial != contentRevealSerial) {
                    return;
                }
                setRevealNodeVisible(settlementPointCard, true);
            });
            tailSequence.getChildren().add(showPointsPause);

            javafx.animation.PauseTransition showLimitAndScorePause = new javafx.animation.PauseTransition(Duration.seconds(1));
            showLimitAndScorePause.setOnFinished(event -> {
                if (revealSerial != contentRevealSerial) {
                    return;
                }
                setRevealNodeVisible(settlementLimitCard, showLimit);
                setRevealNodeVisible(settlementScoreChangeCard, true);
                if (audioManager != null && showLimit) {
                    audioManager.playPointVoice(settlementLimitLabel.getText());
                }
            });
            tailSequence.getChildren().add(showLimitAndScorePause);
            contentRevealAnimation = tailSequence;
            tailSequence.playFromStart();
            return;
        }

        Node node = yakuNodes.get(index);
        ScoringItem scoringItem = index < currentSortedScoringItems.size() ? currentSortedScoringItems.get(index) : null;
        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        TranslateTransition slide = new TranslateTransition(Duration.seconds(0.5), node);
        slide.setFromX(36);
        slide.setToX(0);
        ParallelTransition reveal = new ParallelTransition(fade, slide);
        reveal.setOnFinished(event -> {
            if (revealSerial != contentRevealSerial) {
                return;
            }
            if (audioManager != null) {
                audioManager.playYakuVoice(scoringItem, currentSeatWind, currentPrevailingWind, currentSortedScoringItems, () -> {
                    PauseTransition nextPause = new PauseTransition(Duration.seconds(0.5));
                    nextPause.setOnFinished(pauseEvent -> playYakuRevealStep(yakuNodes, index + 1, showHan, showFu, showLimit, revealSerial));
                    contentRevealAnimation = nextPause;
                    nextPause.playFromStart();
                });
            } else {
                PauseTransition nextPause = new PauseTransition(Duration.seconds(0.5));
                nextPause.setOnFinished(pauseEvent -> playYakuRevealStep(yakuNodes, index + 1, showHan, showFu, showLimit, revealSerial));
                contentRevealAnimation = nextPause;
                nextPause.playFromStart();
            }
        });
        contentRevealAnimation = reveal;
        reveal.playFromStart();
    }

    private void buildLayout() {
        settlementDimmer.setStyle("-fx-background-color: rgba(0,0,0,0.5);");
        setVisible(false);
        setManaged(false);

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

        settlementHandSection.setAlignment(Pos.TOP_LEFT);
        settlementHandSection.getChildren().setAll(handRow);

        settlementDoraSection.setAlignment(Pos.TOP_LEFT);
        settlementDoraSection.getChildren().setAll(
                createSettlementLabel("宝牌"),
                createIndicatorGroup(settlementDoraBox),
                createSettlementLabel("里宝牌"),
                createIndicatorGroup(settlementUraDoraBox)
        );

        settlementYakuPane.setHgap(10);
        settlementYakuPane.setVgap(10);
        settlementYakuPane.setPrefWrapLength(3 * 146 + 2 * 10);

        settlementYakuSection.setAlignment(Pos.TOP_LEFT);
        settlementYakuSection.setPrefWidth(3 * 146 + 2 * 10);
        settlementYakuSection.getChildren().setAll(settlementYakuPane);

        settlementLowerRow.setAlignment(Pos.TOP_LEFT);
        settlementLowerRow.getChildren().setAll(settlementDoraSection, settlementYakuSection, createScoreChangeCard());

        VBox bodyColumn = new VBox(10, settlementHandSection, settlementLowerRow);
        bodyColumn.setAlignment(Pos.TOP_LEFT);

        HBox confirmRow = new HBox(12);
        confirmRow.setAlignment(Pos.CENTER_RIGHT);
        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);

        settlementPeekButton.setPrefWidth(48);
        settlementPeekButton.setPrefHeight(40);
        settlementPeekButton.setStyle("-fx-background-color: #e8f3ff; -fx-text-fill: #28507c; -fx-font-size: 18; "
                + "-fx-font-weight: bold; -fx-background-radius: 8;");
        settlementPeekButton.pressedProperty().addListener((obs, oldValue, pressed) -> setPeekMode(pressed));
        settlementPeekButton.setOnMouseReleased(event -> setPeekMode(false));

        Button confirmButton = new Button("确认");
        confirmButton.setPrefWidth(100);
        confirmButton.setPrefHeight(40);
        confirmButton.setStyle("-fx-background-color: #e8f3ff; -fx-text-fill: #28507c; -fx-font-weight: bold; -fx-background-radius: 8;");
        confirmButton.setOnAction(event -> {
            setPeekMode(false);
            onConfirm.run();
        });
        confirmRow.getChildren().addAll(settlementPeekButton, buttonSpacer, confirmButton);

        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        settlementPanel.getChildren().addAll(titleRow, methodRow, bodyColumn, bottomSpacer, confirmRow);
        getChildren().addAll(settlementDimmer, settlementPanel);
    }

    private void setPeekMode(boolean peeking) {
        if (!isVisible()) {
            return;
        }
        settlementPanel.setOpacity(peeking ? 0.0 : 1.0);
        settlementPanel.setMouseTransparent(peeking);
        settlementDimmer.setVisible(!peeking);
        settlementDimmer.setManaged(!peeking);
    }

    private Label createSettlementLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
        label.setStyle("-fx-text-fill: white;");
        return label;
    }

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

    private Node createLimitCard() {
        settlementLimitLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 16));
        settlementLimitLabel.setStyle("-fx-text-fill: #fff1c9;");

        settlementLimitCard.getChildren().setAll(settlementLimitLabel);
        settlementLimitCard.setAlignment(Pos.CENTER);
        settlementLimitCard.setPadding(new Insets(8, 14, 8, 14));
        settlementLimitCard.setStyle("-fx-background-color: rgba(255,199,99,0.22); -fx-background-radius: 10; "
                + "-fx-border-color: rgba(255,231,177,0.55); -fx-border-radius: 10;");
        settlementLimitCard.setMinWidth(116);
        return settlementLimitCard;
    }

    private Node createScoreChangeCard() {
        Label titleLabel = new Label("点数变化");
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        titleLabel.setStyle("-fx-text-fill: #eef8ff;");

        settlementScoreChangeBox.setAlignment(Pos.CENTER);
        settlementScoreChangeBox.setHgap(10);
        settlementScoreChangeBox.setVgap(10);

        settlementScoreChangeCard.getChildren().setAll(titleLabel, settlementScoreChangeBox);
        settlementScoreChangeCard.setAlignment(Pos.TOP_LEFT);
        settlementScoreChangeCard.setPadding(new Insets(10, 14, 10, 14));
        settlementScoreChangeCard.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-background-radius: 10;");
        settlementScoreChangeCard.setMinWidth(260);
        return settlementScoreChangeCard;
    }

    private Node createScoreStatCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
        titleLabel.setStyle("-fx-text-fill: #e5f4ff;");

        valueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 20));
        valueLabel.setStyle("-fx-text-fill: white;");

        VBox card = switch (title) {
            case "番数" -> settlementHanCard;
            case "符数" -> settlementFuCard;
            case "得点" -> settlementPointCard;
            default -> new VBox();
        };
        card.getChildren().setAll(titleLabel, valueLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8, 14, 8, 14));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.18); -fx-background-radius: 10;");
        card.setMinWidth(84);
        card.setPrefWidth(Region.USE_COMPUTED_SIZE);
        card.setMaxWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(card, Priority.NEVER);
        return card;
    }

    private List<Node> createScoreChangeNodes(List<SettlementOverlayData.ScoreChangeEntry> entries) {
        List<Node> nodes = new ArrayList<>();
        for (SettlementOverlayData.ScoreChangeEntry entry : entries) {
            Label scoreLabel = new Label(entry.getLabel() + "  " + entry.getScore());
            scoreLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
            scoreLabel.setStyle("-fx-text-fill: #ffffff;");
            scoreLabel.setWrapText(true);
            scoreLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            scoreLabel.setAlignment(Pos.CENTER);
            scoreLabel.setMaxWidth(Double.MAX_VALUE);

            String deltaText = entry.getDelta() > 0 ? "+" + entry.getDelta() : String.valueOf(entry.getDelta());
            Label deltaLabel = new Label(deltaText);
            deltaLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 13));
            String deltaColor = entry.getDelta() > 0 ? "#6fe27c" : (entry.getDelta() < 0 ? "#ff7474" : "#e6edf7");
            deltaLabel.setStyle("-fx-text-fill: " + deltaColor + ";");
            deltaLabel.setAlignment(Pos.CENTER);
            deltaLabel.setMaxWidth(Double.MAX_VALUE);

            VBox row = new VBox(2, scoreLabel, deltaLabel);
            row.setAlignment(Pos.CENTER);
            row.setPrefWidth(108);
            row.setMinWidth(108);
            row.setPadding(new Insets(8, 10, 8, 10));
            row.setStyle("-fx-background-color: rgba(0,0,0,0.18); "
                    + "-fx-border-color: rgba(255,255,255,0.18); -fx-border-width: 1; "
                    + "-fx-background-radius: 8; -fx-border-radius: 8;");
            nodes.add(row);
        }
        return nodes;
    }

    private void setScoreCardVisible(Label valueLabel, boolean visible) {
        if (valueLabel.getParent() == null || valueLabel.getParent().getParent() == null) {
            return;
        }
        Node card = valueLabel.getParent();
        card.setVisible(visible);
        card.setManaged(visible);
        card.setOpacity(visible ? 1.0 : 0.0);
    }

    private void prepareRevealNode(Node node, boolean keepLayout) {
        if (node == null) {
            return;
        }
        if (keepLayout) {
            node.setVisible(true);
            node.setManaged(true);
            node.setOpacity(0.0);
            return;
        }
        node.setVisible(false);
        node.setManaged(false);
        node.setOpacity(0.0);
    }

    private void setRevealNodeVisible(Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
        node.setOpacity(visible ? 1.0 : 0.0);
    }

    private List<Node> createSettlementYakuNodes(List<ScoringItem> scoringItems) {
        List<Node> nodes = new ArrayList<>();
        for (ScoringItem item : scoringItems) {
            nodes.add(createSettlementYakuNode(item));
        }
        return nodes;
    }

    private List<ScoringItem> sortSettlementItems(List<ScoringItem> scoringItems) {
        List<ScoringItem> sortedItems = new ArrayList<>(scoringItems);
        sortedItems.sort(Comparator
                .comparingInt(this::resolveSettlementItemDisplayGroup)
                .thenComparingInt(this::resolveSettlementItemDisplayOrder)
                .thenComparing(ScoringItem::getDisplayName));
        return sortedItems;
    }

    private int resolveSettlementItemDisplayGroup(ScoringItem item) {
        String displayName = item.getDisplayName();
        if ("宝牌".equals(displayName) || "赤宝牌".equals(displayName) || "里宝牌".equals(displayName)) {
            return 1;
        }
        return 0;
    }

    private int resolveSettlementItemDisplayOrder(ScoringItem item) {
        String displayName = item.getDisplayName();
        int yakuOrder = resolveRiichiYakuDisplayOrder(displayName);
        if (yakuOrder >= 0) {
            return yakuOrder;
        }
        return switch (displayName) {
            case "宝牌" -> 10_000;
            case "赤宝牌" -> 10_001;
            case "里宝牌" -> 10_002;
            default -> 20_000;
        };
    }

    private int resolveRiichiYakuDisplayOrder(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return -1;
        }
        RiichiYaku[] orderedYakus = RiichiYaku.values();
        for (int i = 0; i < orderedYakus.length; i++) {
            if (orderedYakus[i].getDisplayName().equals(displayName)) {
                return i;
            }
        }
        return -1;
    }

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

    private List<Node> createTileNodes(List<Integer> tiles, double width, double height) {
        List<Node> nodes = new ArrayList<>();
        for (int tile : tiles) {
            nodes.add(createImageView(imageRepository.getTileImage(tile), width, height));
        }
        return nodes;
    }

    private List<Node> createIndicatorNodes(List<Integer> allIndicators, int visibleCount) {
        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < allIndicators.size(); i++) {
            Image image = i < visibleCount ? imageRepository.getTileImage(allIndicators.get(i)) : imageRepository.getBackImage();
            nodes.add(createImageView(image, 42, 63));
        }
        return nodes;
    }

    private Node createIndicatorGroup(HBox content) {
        StackPane wrapper = new StackPane(content);
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.setPadding(new Insets(8));
        wrapper.setStyle("-fx-background-color: rgba(255,248,235,0.72); -fx-border-color: #8d6b3f; "
                + "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        return wrapper;
    }

    private Node createOpenMeldNode(OpenMeld meld) {
        HBox box = new HBox(0);
        box.setAlignment(Pos.BOTTOM_LEFT);
        List<Integer> tiles = meld.getTiles();
        boolean concealedKan = meld.isConcealedKan();
        for (int i = 0; i < tiles.size(); i++) {
            Image image;
            if (concealedKan && (i == 0 || i == tiles.size() - 1)) {
                image = imageRepository.getBackImage();
            } else {
                image = imageRepository.getTileImage(tiles.get(i));
            }
            box.getChildren().add(createImageView(image, 52, 78));
        }
        return box;
    }

    private ImageView createImageView(Image image, double width, double height) {
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        return view;
    }
}
