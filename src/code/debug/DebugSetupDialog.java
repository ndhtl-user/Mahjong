package debug;

import config.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;

/**
 * 调试牌局设置弹窗。
 */
public class DebugSetupDialog {

    /**
     * 打开调试设置弹窗并返回解析结果。
     *
     * @param owner 所属窗口
     * @return 调试设置结果；若取消则返回 null
     */
    public DebugSetupResult show(Window owner) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("调试牌局");
        dialog.setHeaderText("自定义手牌、牌山与王牌山");
        if (owner != null) {
            dialog.initOwner(owner);
        }

        ButtonType applyButtonType = new ButtonType("载入", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(applyButtonType, ButtonType.CANCEL);

        Label handLabel = new Label("手牌（13 张起手，或 14 张含当前摸牌）");
        TextArea handInput = new TextArea();
        handInput.setPromptText("例如：123m456p789s东南白 或 123m456p789s东南白1m");
        handInput.setPrefRowCount(2);

        Label wallLabel = new Label("牌山顺序（第一张即当前摸牌）");
        TextArea wallInput = new TextArea();
        wallInput.setPromptText("例如：5m 6m 7m 8m 9m");
        wallInput.setPrefRowCount(3);

        Label deadWallLabel = new Label("王牌山（最多 14 张，按 5里 5表 4里 4表 ... 1里 1表 4岭上 3岭上 2岭上 1岭上）");
        TextArea deadWallInput = new TextArea();
        deadWallInput.setPromptText("例如：1z 2z 3z 4z 5z 6z 7z 1m 2m 3m 4m 5m 6m 7m");
        deadWallInput.setPrefRowCount(3);

        Label hintLabel = new Label("支持 0m/0p/0s、1234567z、东南西北白发中；可用空格、逗号或直接连写。");
        hintLabel.setStyle("-fx-text-fill: #5d4b31;");

        VBox content = new VBox(10, handLabel, handInput, wallLabel, wallInput, deadWallLabel, deadWallInput, hintLabel);
        content.setPadding(new Insets(8, 0, 0, 0));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(600);

        dialog.setResultConverter(buttonType -> buttonType);
        while (true) {
            ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);
            if (result != applyButtonType) {
                return null;
            }
            try {
                List<Integer> debugHand = DebugTileParser.parseTiles(handInput.getText());
                List<Integer> debugWall = DebugTileParser.parseTiles(wallInput.getText());
                List<Integer> debugDeadWall = DebugTileParser.parseTiles(deadWallInput.getText());
                if (debugDeadWall.size() > 14) {
                    throw new IllegalArgumentException("王牌山最多只能设置 14 张");
                }
                return new DebugSetupResult(debugHand, debugWall, debugDeadWall);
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

    /**
     * 调试设置结果。
     */
    public static class DebugSetupResult {
        private final List<Integer> debugHand;
        private final List<Integer> debugWall;
        private final List<Integer> debugDeadWall;

        /**
         * 创建一组调试设置结果。
         *
         * @param debugHand 手牌
         * @param debugWall 牌山前缀
         * @param debugDeadWall 王牌山配置
         */
        public DebugSetupResult(List<Integer> debugHand, List<Integer> debugWall, List<Integer> debugDeadWall) {
            this.debugHand = debugHand;
            this.debugWall = debugWall;
            this.debugDeadWall = debugDeadWall;
        }

        /**
         * 获取调试手牌。
         *
         * @return 调试手牌
         */
        public List<Integer> getDebugHand() {
            return debugHand;
        }

        /**
         * 获取调试牌山前缀。
         *
         * @return 调试牌山前缀
         */
        public List<Integer> getDebugWall() {
            return debugWall;
        }

        /**
         * 获取调试王牌山配置。
         *
         * @return 调试王牌山配置
         */
        public List<Integer> getDebugDeadWall() {
            return debugDeadWall;
        }
    }
}
