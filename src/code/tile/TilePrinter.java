package tile;

import config.*;
import debug.*;
import gui.*;
import model.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

public class TilePrinter {
    private static final boolean ANSI_COLORS_ENABLED = detectAnsiColorSupport();
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_DORA_YELLOW = "\u001B[38;5;228m";

    /**
     * 将单张牌值转换为可读文本。
     *
     * @param tile 牌值
     * @return 例如 1m、9p、东、白 这类可读表示
     */
    public static String toString(int tile) {
        if (tile >= 1 && tile <= 9) return tile + "m";
        if (tile >= 11 && tile <= 19) return (tile - 10) + "p";
        if (tile >= 21 && tile <= 29) return (tile - 20) + "s";
        if (tile == TileCatalog.RED_FIVE_MAN) return "0m";
        if (tile == TileCatalog.RED_FIVE_PIN) return "0p";
        if (tile == TileCatalog.RED_FIVE_SOU) return "0s";

        switch (tile) {
            case 31: return "1z";
            case 32: return "2z";
            case 33: return "3z";
            case 34: return "4z";
            case 35: return "5z";
            case 36: return "6z";
            case 37: return "7z";
            case TileCatalog.FLOWER_SPRING: return "春";
            case TileCatalog.FLOWER_SUMMER: return "夏";
            case TileCatalog.FLOWER_AUTUMN: return "秋";
            case TileCatalog.FLOWER_WINTER: return "冬";
            case TileCatalog.FLOWER_PLUM: return "梅";
            case TileCatalog.FLOWER_ORCHID: return "兰";
            case TileCatalog.FLOWER_BAMBOO: return "竹";
            case TileCatalog.FLOWER_CHRYSANTHEMUM: return "菊";
            default: return "未知(" + tile + ")";
        }
    }

    /**
     * 按升序输出一组牌的文本表示。
     *
     * @param tiles 需要输出的牌列表
     * @return 排序后的牌面字符串；若为空则返回“无”
     */
    public static String printTiles(List<Integer> tiles) {
        return printTiles(tiles, List.of());
    }

    /**
     * 按升序输出一组牌的文本表示，并标记当前宝牌。
     *
     * @param tiles 需要输出的牌列表
     * @param doraIndicators 当前可见的宝牌指示牌
     * @return 排序后的牌面字符串；若为空则返回“无”
     */
    public static String printTiles(List<Integer> tiles, List<Integer> doraIndicators) {
        if (tiles == null || tiles.isEmpty()) {
            return "无";
        }

        List<Integer> copy = new ArrayList<>(tiles);
        copy.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        StringBuilder sb = new StringBuilder();
        for (int tile : copy) {
            sb.append(formatTile(tile, doraIndicators)).append(" ");
        }
        return sb.toString().trim();
    }

    /**
     * 输出当前手牌以及摸入牌的展示文本。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入但尚未打出的牌
     * @return 带“手牌：”前缀的可读字符串
     */
    public static String printHandWithDraw(List<Integer> hand, Integer drawnTile) {
        return printHandWithDraw(hand, drawnTile, List.of());
    }

    /**
     * 输出当前手牌以及摸入牌的展示文本，并标记当前宝牌。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入但尚未打出的牌
     * @param doraIndicators 当前可见的宝牌指示牌
     * @return 带“手牌：”前缀的可读字符串
     */
    public static String printHandWithDraw(List<Integer> hand, Integer drawnTile, List<Integer> doraIndicators) {
        List<Integer> copy = new ArrayList<>(hand);
        copy.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        StringBuilder sb = new StringBuilder("手牌：");
        for (int tile : copy) {
            sb.append(formatTile(tile, doraIndicators)).append(" ");
        }

        if (drawnTile != null) {
            sb.append("     ").append(formatTile(drawnTile, doraIndicators));
        }

        return sb.toString().trim();
    }

    /**
     * 生成暗杠的副露展示文本。
     *
     * @param tiles 被暗杠的四张牌
     * @return 暗杠在副露区中的展示字符串
     */
    public static String formatAnGang(List<Integer> tiles) {
        List<Integer> copy = new ArrayList<>(tiles);
        copy.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < copy.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(toString(copy.get(i)));
        }
        return sb.append("（暗）-> 暗杠").toString();
    }

    /**
     * 输出可供玩家选择打出的牌及对应下标。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入但尚未打出的牌
     * @return 带编号的打牌选项文本
     */
    public static String printIndexedChoices(List<Integer> hand, Integer drawnTile) {
        List<Integer> copy = new ArrayList<>(hand);
        copy.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        StringBuilder sb = new StringBuilder("可选牌：");
        for (int i = 0; i < copy.size(); i++) {
            sb.append(i).append(":").append(toString(copy.get(i))).append("  ");
        }

        if (drawnTile != null) {
            sb.append("m:").append(toString(drawnTile)).append("(模切)");
        }

        return sb.toString().trim();
    }

    /**
     * 输出副露区的展示文本。
     *
     * @param melds 已经形成的副露或杠列表
     * @return 带“副露区：”前缀的可读字符串
     */
    public static String printOpenMelds(List<OpenMeld> melds, List<Integer> doraIndicators) {
        if (melds == null || melds.isEmpty()) {
            return "副露区：无";
        }

        StringBuilder sb = new StringBuilder("副露区：");
        for (int i = 0; i < melds.size(); i++) {
            OpenMeld meld = melds.get(i);
            sb.append(System.lineSeparator())
                    .append("  ")
                    .append(i + 1)
                    .append(". ")
                    .append(printTiles(meld.getTiles(), doraIndicators))
                    .append(meld.getSuffix());
        }
        return sb.toString();
    }

    /**
     * 输出牌河的展示文本。
     *
     * @param river 已打出的牌列表
     * @return 带“牌河：”前缀的可读字符串
     */
    public static String printRiver(List<Integer> river) {
        return printRiver(river, List.of());
    }

    /**
     * 输出牌河的展示文本，并标记当前宝牌。
     *
     * @param river 已打出的牌列表
     * @param doraIndicators 当前可见的宝牌指示牌
     * @return 带“牌河：”前缀的可读字符串
     */
    public static String printRiver(List<Integer> river, List<Integer> doraIndicators) {
        if (river == null || river.isEmpty()) {
            return "牌河：无";
        }

        List<Integer> copy = new ArrayList<>(river);

        StringBuilder sb = new StringBuilder("牌河：");
        for (int i = 0; i < copy.size(); i++) {
            if (i > 0) {
                if (i % 6 == 0) {
                    sb.append(System.lineSeparator()).append("      ");
                } else {
                    sb.append(" ");
                }
            }
            sb.append(formatTile(copy.get(i), doraIndicators));
        }
        return sb.toString();
    }

    /**
     * 输出听牌及对应剩余枚数的展示文本。
     *
     * @param tingTiles 听牌列表
     * @param wall 当前牌墙
     * @return 例如“听牌详情：7m（余3） 8m（余2）”这类文本
     */
    public static String printTingDetails(List<Integer> tingTiles, Wall wall) {
        return printTingDetails(tingTiles, wall, List.of());
    }

    /**
     * 输出听牌及对应剩余枚数的展示文本，并标记当前宝牌。
     *
     * @param tingTiles 听牌列表
     * @param wall 当前牌墙
     * @param doraIndicators 当前可见的宝牌指示牌
     * @return 听牌详情文本
     */
    public static String printTingDetails(List<Integer> tingTiles, Wall wall, List<Integer> doraIndicators) {
        if (tingTiles == null || tingTiles.isEmpty()) {
            return "听牌详情：无";
        }

        List<Integer> copy = new ArrayList<>(tingTiles);
        copy.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        StringBuilder sb = new StringBuilder("听牌详情：");
        for (int i = 0; i < copy.size(); i++) {
            int tile = copy.get(i);
            if (i > 0) {
                sb.append("  ");
            }
            sb.append(formatTile(tile, doraIndicators))
                    .append("（余")
                    .append(wall.getRemainingOfTile(tile))
                    .append("）");
        }
        return sb.toString();
    }

    /**
     * 输出当前手牌状态与振听状态。
     *
     * @param handStatus 手牌状态
     * @param furitenStatus 振听状态
     * @return 状态展示文本
     */
    public static String printStatusLine(HandStatus handStatus, FuritenStatus furitenStatus) {
        if (furitenStatus == null || furitenStatus == FuritenStatus.NONE) {
            return "";
        }
        return "振听";
    }

    /**
     * 输出宝牌信息。
     *
     * @param wall 牌墙
     * @return 宝牌信息文本
     */
    public static String printDoraInfo(Wall wall) {
        return "宝牌：" + printIndicatorSlots(
                wall.getAllDoraIndicators(),
                wall.getVisibleDoraIndicators().size(),
                wall.getVisibleDoraIndicators()
        );
    }

    /**
     * 输出里宝牌信息。
     *
     * @param wall 牌墙
     * @return 里宝牌信息文本
     */
    public static String printUraDoraInfo(Wall wall) {
        return "里宝：" + printIndicatorSlots(
                wall.getAllUraIndicators(),
                wall.getVisibleUraIndicators().size(),
                wall.getVisibleUraIndicators()
        );
    }

    /**
     * 按规则给单张牌添加颜色标记。
     *
     * @param tile 牌值
     * @param doraIndicators 当前可见的宝牌指示牌
     * @return 带颜色的牌面文本
     */
    public static String formatTile(int tile, List<Integer> doraIndicators) {
        String baseText = toString(tile);
        if (!ANSI_COLORS_ENABLED) {
            if (TileCatalog.isDoraTile(tile, doraIndicators)) {
                return baseText + "*";
            }
            return baseText;
        }
        if (TileCatalog.isRedFive(tile)) {
            return ANSI_RED + baseText + ANSI_RESET;
        }
        if (TileCatalog.isDoraTile(tile, doraIndicators)) {
            return ANSI_DORA_YELLOW + baseText + ANSI_RESET;
        }
        return baseText;
    }

    /**
     * 按固定槽位格式输出宝牌或里宝牌指示牌。
     *
     * @param allIndicators 全部指示牌槽位
     * @param visibleCount 当前已翻开的数量
     * @param doraIndicators 当前可见的宝牌指示牌，用于着色
     * @return 例如“1m | ? | ? | ? | ? |”这类文本
     */
    private static String printIndicatorSlots(List<Integer> allIndicators, int visibleCount, List<Integer> doraIndicators) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < allIndicators.size(); i++) {
            if (i < visibleCount) {
                sb.append(formatTile(allIndicators.get(i), doraIndicators));
            } else {
                sb.append("?");
            }
            sb.append(" | ");
        }
        return sb.toString().trim();
    }

    /**
     * 检测当前运行环境是否支持 ANSI 颜色。
     *
     * @return 若支持 ANSI 颜色则返回 true
     */
    private static boolean detectAnsiColorSupport() {
        String ansicon = System.getenv("ANSICON");
        String wtSession = System.getenv("WT_SESSION");
        String conEmuAnsi = System.getenv("ConEmuANSI");
        String term = System.getenv("TERM");

        if (ansicon != null && !ansicon.isBlank()) {
            return true;
        }
        if (wtSession != null && !wtSession.isBlank()) {
            return true;
        }
        if (conEmuAnsi != null && "ON".equalsIgnoreCase(conEmuAnsi)) {
            return true;
        }
        return term != null && !term.isBlank() && !"dumb".equalsIgnoreCase(term);
    }
}
