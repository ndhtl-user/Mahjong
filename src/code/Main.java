import gui.MahjongApplication;

/**
 * 程序入口类，用于启动 JavaFX GUI 版本。
 */
public class Main {
    /**
     * 启动 GUI 程序。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        javafx.application.Application.launch(MahjongApplication.class, args);
    }
}

