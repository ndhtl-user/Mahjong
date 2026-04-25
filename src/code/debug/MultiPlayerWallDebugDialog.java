package debug;

import gui.TileImageRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;
import model.MultiPlayerWallDebugState;
import model.Wind;

import java.util.List;

/**
 * 多人模式下查看当前牌山与手牌构成的调试弹窗。
 */
public class MultiPlayerWallDebugDialog {
    private static final double TILE_WIDTH = 32;
    private static final double TILE_HEIGHT = 46;
    private static final double HAND_TILE_WIDTH = 30;
    private static final double HAND_TILE_HEIGHT = 43;
    private static final double GAP = 4;
    private final TileImageRepository imageRepository;

    public MultiPlayerWallDebugDialog(TileImageRepository imageRepository) {
        this.imageRepository = imageRepository;
    }

    public void show(Window owner, MultiPlayerWallDebugState state) {
        if (state == null) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("当前牌山查看");
        dialog.setHeaderText("手牌 / 牌山 / 王牌山");
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(18,
                createHandsSection(state),
                createLiveWallSection(state),
                createDeadWallSection(state)
        );
        content.setPadding(new Insets(8));

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportWidth(1040);
        scrollPane.setPrefViewportHeight(760);
        scrollPane.setStyle("-fx-background: #10203a; -fx-background-color: #10203a;");
        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().setPrefSize(1100, 840);
        dialog.showAndWait();
    }

    private Node createHandsSection(MultiPlayerWallDebugState state) {
        VBox box = new VBox(8);
        box.getChildren().add(createSectionTitle("部分1 - 各家手牌"));
        for (MultiPlayerWallDebugState.HandRow row : state.getHandRows()) {
            HBox line = new HBox(8);
            line.setAlignment(Pos.CENTER_LEFT);
            Label label = new Label(resolveWindLabel(row.getWind()));
            label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
            label.setTextFill(Color.web("#e6eefc"));
            label.setMinWidth(64);
            line.getChildren().add(label);

            List<Integer> tiles = row.getConcealedTiles();
            for (int i = 0; i < 13; i++) {
                Integer tile = i < tiles.size() ? tiles.get(i) : null;
                line.getChildren().add(createTileNode(tile, HAND_TILE_WIDTH, HAND_TILE_HEIGHT, false, false));
            }
            box.getChildren().add(line);
        }
        return wrapSection(box);
    }

    private Node createLiveWallSection(MultiPlayerWallDebugState state) {
        VBox box = new VBox(8);
        box.getChildren().add(createSectionTitle("部分2 - 可摸牌牌山"));

        FlowPane flow = new FlowPane();
        flow.setHgap(GAP);
        flow.setVgap(GAP);
        flow.setPrefWrapLength(960);

        List<Integer> liveWallTiles = state.getLiveWallTiles();
        int frontGrayCount = Math.min(state.getNormalDrawCount(), liveWallTiles.size());
        int backGrayCount = Math.min(state.getRinshanBackfillCount(), Math.max(0, liveWallTiles.size() - frontGrayCount));
        for (int i = 0; i < liveWallTiles.size(); i++) {
            boolean gray = i < frontGrayCount || i >= liveWallTiles.size() - backGrayCount;
            flow.getChildren().add(createTileNode(liveWallTiles.get(i), TILE_WIDTH, TILE_HEIGHT, gray, false));
        }

        Label hint = new Label("灰色表示已摸走，白色表示仍未摸到");
        hint.setFont(Font.font("Microsoft YaHei", 13));
        hint.setTextFill(Color.web("#b9c7df"));

        box.getChildren().addAll(hint, flow);
        return wrapSection(box);
    }

    private Node createDeadWallSection(MultiPlayerWallDebugState state) {
        VBox box = new VBox(8);
        box.getChildren().add(createSectionTitle("部分3 - 王牌山"));

        HBox row = new HBox(GAP);
        row.setAlignment(Pos.CENTER_LEFT);

        List<Integer> deadWallTiles = state.getDeadWallTilesInDebugOrder();
        int rinshanDrawCount = state.getRinshanDrawCount();
        int supplementCount = Math.min(rinshanDrawCount, deadWallTiles.size());
        for (int i = 0; i < deadWallTiles.size(); i++) {
            if (i == supplementCount + 10) {
                Region spacer = new Region();
                spacer.setMinWidth(28);
                HBox.setHgrow(spacer, Priority.NEVER);
                row.getChildren().add(spacer);
            }
            boolean isIndicatorZone = i >= supplementCount && i < supplementCount + 10;
            boolean isUraIndicator = isIndicatorZone && ((i - supplementCount) % 2 == 0);
            boolean isDoraIndicator = isIndicatorZone && !isUraIndicator;
            Color accent = null;
            if (isUraIndicator) {
                accent = Color.rgb(63, 149, 86, 0.55);
            } else if (isDoraIndicator) {
                accent = Color.rgb(64, 118, 201, 0.55);
            }
            row.getChildren().add(createTileNode(deadWallTiles.get(i), TILE_WIDTH, TILE_HEIGHT, false, false, accent));
        }

        Label hint = new Label("顺序与调试面板第三部分一致；表宝牌为蓝色，里宝牌为绿色，开杠后活牌山最后一张会补到最前面");
        hint.setFont(Font.font("Microsoft YaHei", 13));
        hint.setTextFill(Color.web("#b9c7df"));

        box.getChildren().addAll(hint, row);
        return wrapSection(box);
    }

    private Node createTileNode(Integer tile, double width, double height, boolean gray, boolean faceDown) {
        return createTileNode(tile, width, height, gray, faceDown, null);
    }

    private Node createTileNode(Integer tile, double width, double height, boolean gray, boolean faceDown, Color accent) {
        StackPane stack = new StackPane();
        stack.setPrefSize(width, height);
        Rectangle background = new Rectangle(width, height);
        background.setArcWidth(8);
        background.setArcHeight(8);
        if (gray) {
            background.setFill(Color.rgb(122, 128, 139, 0.9));
        } else if (accent != null) {
            background.setFill(accent);
        } else {
            background.setFill(Color.rgb(248, 250, 255, 0.96));
        }
        background.setStroke(Color.rgb(54, 71, 105, 0.88));
        background.setStrokeWidth(1.2);
        stack.getChildren().add(background);

        if (tile != null) {
            Image image = faceDown ? imageRepository.getBackImage() : imageRepository.getTileImage(tile);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width - 2);
            imageView.setFitHeight(height - 2);
            imageView.setPreserveRatio(false);
            if (gray) {
                imageView.setOpacity(0.55);
            }
            stack.getChildren().add(imageView);
        }
        return stack;
    }

    private Label createSectionTitle(String text) {
        Label title = new Label(text);
        title.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 17));
        title.setTextFill(Color.web("#f5f7fd"));
        return title;
    }

    private Node wrapSection(VBox content) {
        VBox wrapper = new VBox(content);
        wrapper.setPadding(new Insets(12));
        wrapper.setStyle("-fx-background-color: rgba(23,36,63,0.92); -fx-background-radius: 12; "
                + "-fx-border-color: rgba(105,130,189,0.85); -fx-border-width: 1.5; -fx-border-radius: 12;");
        return wrapper;
    }

    private String resolveWindLabel(Wind wind) {
        return switch (wind) {
            case EAST -> "东家";
            case SOUTH -> "南家";
            case WEST -> "西家";
            case NORTH -> "北家";
        };
    }
}
