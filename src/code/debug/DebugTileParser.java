package debug;

import config.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 解析调试面板中输入的牌面文本。
 */
public final class DebugTileParser {
    private DebugTileParser() {
    }

    /**
     * 将牌面字符串解析为牌值列表。
     *
     * @param input 例如 123m456p789s123z0m 或 东南白 的输入
     * @return 解析后的牌值列表
     */
    public static List<Integer> parseTiles(String input) {
        List<Integer> tiles = new ArrayList<>();
        if (input == null || input.isBlank()) {
            return tiles;
        }

        String normalized = input
                .replace("，", " ")
                .replace(",", " ")
                .replace("、", " ")
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("\t", " ");

        int index = 0;
        while (index < normalized.length()) {
            char current = normalized.charAt(index);
            if (Character.isWhitespace(current)) {
                index++;
                continue;
            }

            if (Character.isDigit(current)) {
                int start = index;
                while (index < normalized.length() && Character.isDigit(normalized.charAt(index))) {
                    index++;
                }
                if (index >= normalized.length()) {
                    throw new IllegalArgumentException("数牌输入缺少花色后缀");
                }
                char suit = Character.toLowerCase(normalized.charAt(index));
                if (suit != 'm' && suit != 'p' && suit != 's' && suit != 'z') {
                    throw new IllegalArgumentException("无法识别的花色后缀: " + normalized.charAt(index));
                }
                String digits = normalized.substring(start, index);
                for (int i = 0; i < digits.length(); i++) {
                    tiles.add(parseSuitTile(digits.charAt(i), suit));
                }
                index++;
                continue;
            }

            Integer honorTile = parseHonorOrFlower(current);
            if (honorTile == null) {
                throw new IllegalArgumentException("无法识别的牌字符: " + current);
            }
            tiles.add(honorTile);
            index++;
        }

        return tiles;
    }

    /**
     * 解析单张数牌。
     *
     * @param digit 数字字符
     * @param suit 花色字符
     * @return 对应牌值
     */
    private static int parseSuitTile(char digit, char suit) {
        return switch (suit) {
            case 'm' -> digit == '0' ? TileCatalog.RED_FIVE_MAN : digit - '0';
            case 'p' -> digit == '0' ? TileCatalog.RED_FIVE_PIN : 10 + (digit - '0');
            case 's' -> digit == '0' ? TileCatalog.RED_FIVE_SOU : 20 + (digit - '0');
            case 'z' -> parseHonorRank(digit);
            default -> throw new IllegalArgumentException("无法识别的花色后缀: " + suit);
        };
    }

    /**
     * 解析 z 牌表示法中的字牌序号。
     *
     * @param digit 序号字符
     * @return 对应字牌牌值
     */
    private static int parseHonorRank(char digit) {
        if (digit < '1' || digit > '7') {
            throw new IllegalArgumentException("字牌序号必须在 1z 到 7z 之间");
        }
        return 30 + (digit - '0');
    }

    /**
     * 解析字牌或花牌。
     *
     * @param token 单个字符
     * @return 对应牌值；若无法识别则返回 null
     */
    private static Integer parseHonorOrFlower(char token) {
        return switch (token) {
            case '东' -> 31;
            case '南' -> 32;
            case '西' -> 33;
            case '北' -> 34;
            case '白' -> 35;
            case '发' -> 36;
            case '中' -> 37;
            case '春' -> TileCatalog.FLOWER_SPRING;
            case '夏' -> TileCatalog.FLOWER_SUMMER;
            case '秋' -> TileCatalog.FLOWER_AUTUMN;
            case '冬' -> TileCatalog.FLOWER_WINTER;
            case '梅' -> TileCatalog.FLOWER_PLUM;
            case '兰' -> TileCatalog.FLOWER_ORCHID;
            case '竹' -> TileCatalog.FLOWER_BAMBOO;
            case '菊' -> TileCatalog.FLOWER_CHRYSANTHEMUM;
            default -> null;
        };
    }
}
