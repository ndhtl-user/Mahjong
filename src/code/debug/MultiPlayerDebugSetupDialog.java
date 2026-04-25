package debug;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.TableSide;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 多人模式调试牌局设置弹窗。
 */
public class MultiPlayerDebugSetupDialog {

    /**
     * 打开调试设置弹窗并返回解析结果。
     *
     * @param owner 所属窗口
     * @return 调试设置结果；若取消则返回 null
     */
    public DebugSetupResult show(Window owner) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("多人牌山调试");
        dialog.setHeaderText("自定义四家手牌、牌山与王牌山");
        if (owner != null) {
            dialog.initOwner(owner);
        }

        ButtonType applyButtonType = new ButtonType("载入", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(applyButtonType, ButtonType.CANCEL);

        Label handsLabel = new Label("四家手牌（四行输入）");
        TextArea handsInput = new TextArea();
        handsInput.setPromptText("""
                第一行 - 本家手牌
                第二行 - 下家手牌
                第三行 - 对家手牌
                第四行 - 上家手牌""");
        handsInput.setPrefRowCount(6);

        Label wallLabel = new Label("牌山顺序（第一张即下一次摸牌）");
        TextArea wallInput = new TextArea();
        wallInput.setPromptText("例如：5m 6m 7m 8m 9m");
        wallInput.setPrefRowCount(3);

        Label deadWallLabel = new Label("王牌山（最多 14 张，顺序与单人调试一致）");
        TextArea deadWallInput = new TextArea();
        deadWallInput.setPromptText("例如：1z 2z 3z 4z 5z 6z 7z 1m 2m 3m 4m 5m 6m 7m");
        deadWallInput.setPrefRowCount(3);

        Label hintLabel = new Label("四家手牌每行可为空；空行会自动随机补手牌。非空行需为 13 张，且最多一行可为 14 张表示当前已摸牌。");
        hintLabel.setStyle("-fx-text-fill: #5d4b31;");

        VBox content = new VBox(10, handsLabel, handsInput, wallLabel, wallInput, deadWallLabel, deadWallInput, hintLabel);
        content.setPadding(new Insets(8, 0, 0, 0));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(620);

        dialog.setResultConverter(buttonType -> buttonType);
        while (true) {
            ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);
            if (result != applyButtonType) {
                return null;
            }
            try {
                Map<TableSide, List<Integer>> debugHands = parseHands(handsInput.getText());
                List<Integer> debugWall = DebugTileParser.parseTiles(wallInput.getText());
                List<Integer> debugDeadWall = DebugTileParser.parseTiles(deadWallInput.getText());
                if (debugDeadWall.size() > 14) {
                    throw new IllegalArgumentException("王牌山最多只能设置 14 张");
                }
                return new DebugSetupResult(debugHands, debugWall, debugDeadWall);
            } catch (IllegalArgumentException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("调试载入失败");
                alert.setHeaderText("输入格式或牌张数量不正确");
                alert.setContentText(ex.getMessage());
                if (owner != null) {
                    alert.initOwner(owner);
                }
                alert.showAndWait();
            }
        }
    }

    private Map<TableSide, List<Integer>> parseHands(String input) {
        String normalized = input == null ? "" : input.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);

        Map<TableSide, List<Integer>> hands = new EnumMap<>(TableSide.class);
        TableSide[] order = {TableSide.BOTTOM, TableSide.RIGHT, TableSide.TOP, TableSide.LEFT};
        int fourteenCount = 0;
        for (int i = 0; i < 4; i++) {
            String lineText = i < lines.length && lines[i] != null ? lines[i].trim() : "";
            if (lineText.isBlank()) {
                hands.put(order[i], List.of());
                continue;
            }
            List<Integer> tiles = DebugTileParser.parseTiles(lineText);
            if (tiles.size() != 13 && tiles.size() != 14) {
                throw new IllegalArgumentException("第 " + (i + 1) + " 行手牌必须为 13 张或 14 张");
            }
            if (tiles.size() == 14) {
                fourteenCount++;
            }
            hands.put(order[i], tiles);
        }

        if (fourteenCount > 1) {
            throw new IllegalArgumentException("四家手牌中最多只能有一行为 14 张");
        }
        return hands;
    }

    /**
     * 多人调试设置结果。
     */
    public static class DebugSetupResult {
        private final Map<TableSide, List<Integer>> debugHands;
        private final List<Integer> debugWall;
        private final List<Integer> debugDeadWall;

        public DebugSetupResult(Map<TableSide, List<Integer>> debugHands, List<Integer> debugWall, List<Integer> debugDeadWall) {
            this.debugHands = debugHands;
            this.debugWall = debugWall;
            this.debugDeadWall = debugDeadWall;
        }

        public Map<TableSide, List<Integer>> getDebugHands() {
            return debugHands;
        }

        public List<Integer> getDebugWall() {
            return debugWall;
        }

        public List<Integer> getDebugDeadWall() {
            return debugDeadWall;
        }
    }
}
