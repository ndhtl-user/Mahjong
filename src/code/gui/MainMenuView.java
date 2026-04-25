package gui;

import config.*;
import debug.*;
import model.*;
import tile.*;
import win.*;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * 主菜单视图。
 */
public class MainMenuView extends StackPane {

    /**
     * 创建主菜单视图。
     *
     * @param onSinglePlayer 点击单人模式后的回调
     * @param onMultiPlayer 点击多人牌桌后的回调
     * @param onExit 点击退出后的回调
     */
    public MainMenuView(Runnable onSinglePlayer, Runnable onMultiPlayer, Runnable onExit) {
        setStyle("-fx-background-color: #efe2c6;");

        Text title = new Text("麻将游戏");
        title.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 42));

        Button singlePlayerButton = createMenuButton("单人模式");
        singlePlayerButton.setOnAction(event -> onSinglePlayer.run());

        Button multiPlayerButton = createMenuButton("多人牌桌(测试中)");
        multiPlayerButton.setOnAction(event -> onMultiPlayer.run());

        Button exitButton = createMenuButton("退出");
        exitButton.setOnAction(event -> onExit.run());

        VBox content = new VBox(24, title, singlePlayerButton, multiPlayerButton, exitButton);
        content.setAlignment(Pos.CENTER);

        getChildren().add(content);
    }

    /**
     * 创建主菜单按钮。
     *
     * @param text 按钮文本
     * @return 已设置样式的按钮
     */
    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 20));
        button.setPrefWidth(220);
        button.setPrefHeight(54);
        button.setStyle("-fx-background-color: #d3b98f; -fx-text-fill: #3d2f1d; -fx-background-radius: 12;");
        return button;
    }
}
