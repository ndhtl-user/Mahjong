/**
 * 控制台版本入口类。
 */
public class ConsoleMain {
    /**
     * 启动控制台单人麻将。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SinglePlayer game = new SinglePlayer();
        game.startGame();
    }
}
