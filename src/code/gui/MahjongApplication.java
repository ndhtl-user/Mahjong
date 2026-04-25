package gui;

import config.*;
import debug.*;
import model.*;
import tile.*;
import win.*;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX GUI 程序入口。
 */
public class MahjongApplication extends Application {
    private Stage primaryStage;
    private final TileImageRepository imageRepository = new TileImageRepository();
    private final MahjongRuleSet singlePlayerRuleSet = MahjongRuleSets.riichi();
    private final MahjongRuleSet multiPlayerRuleSet = MahjongRuleSets.riichi();

    /**
     * 启动 JavaFX 主窗口。
     *
     * @param stage 主舞台
     */
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("麻将游戏");
        showMainMenu();
        stage.setWidth(1280);
        stage.setHeight(800);
        stage.setMinWidth(1080);
        stage.setMinHeight(720);
        stage.setResizable(true);
        stage.show();
    }

    /**
     * 显示主菜单。
     */
    private void showMainMenu() {
        MainMenuView menuView = new MainMenuView(
                () -> showGameView(singlePlayerRuleSet),
                () -> showMultiPlayerTableView(multiPlayerRuleSet),
                () -> primaryStage.close()
        );
        primaryStage.setScene(new Scene(menuView, 1280, 800));
    }

    /**
     * 显示游戏桌面。
     */
    private void showGameView(MahjongRuleSet ruleSet) {
        SinglePlayerGameModel model = new SinglePlayerGameModel(ruleSet.createRuleConfig());
        model.startNewGame();
        MahjongGameView gameView = new MahjongGameView(model, imageRepository, this::showMainMenu);
        primaryStage.setScene(new Scene(gameView, 1280, 800));
    }

    /**
     * 显示多人麻将桌面 UI 骨架。
     */
    private void showMultiPlayerTableView(MahjongRuleSet ruleSet) {
        MultiPlayerGameModel gameModel = new MultiPlayerGameModel(ruleSet);
        gameModel.startNewMatch();
        MultiPlayerTableView tableView = new MultiPlayerTableView(imageRepository, gameModel, this::showMainMenu);
        primaryStage.setScene(new Scene(tableView, 1280, 800));
    }
}
