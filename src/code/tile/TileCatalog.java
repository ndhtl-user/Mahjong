package tile;

import config.*;
import debug.*;
import gui.*;
import model.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 提供麻将牌值常量、牌值转换与牌墙构造能力。
 */
public final class TileCatalog {

    public static final int RED_FIVE_MAN = 40;
    public static final int RED_FIVE_PIN = 41;
    public static final int RED_FIVE_SOU = 42;

    public static final int FLOWER_SPRING = 50;
    public static final int FLOWER_SUMMER = 51;
    public static final int FLOWER_AUTUMN = 52;
    public static final int FLOWER_WINTER = 53;
    public static final int FLOWER_PLUM = 54;
    public static final int FLOWER_ORCHID = 55;
    public static final int FLOWER_BAMBOO = 56;
    public static final int FLOWER_CHRYSANTHEMUM = 57;

    private static final int[] BASE_HU_TILES = {
            1, 2, 3, 4, 5, 6, 7, 8, 9,
            11, 12, 13, 14, 15, 16, 17, 18, 19,
            21, 22, 23, 24, 25, 26, 27, 28, 29,
            31, 32, 33, 34, 35, 36, 37
    };

    private static final int[] FLOWER_TILES = {
            FLOWER_SPRING, FLOWER_SUMMER, FLOWER_AUTUMN, FLOWER_WINTER,
            FLOWER_PLUM, FLOWER_ORCHID, FLOWER_BAMBOO, FLOWER_CHRYSANTHEMUM
    };

    private TileCatalog() {
    }

    /**
     * 根据宝牌指示牌获取实际宝牌。
     *
     * @param indicator 宝牌指示牌
     * @return 实际宝牌的基础牌值
     */
    public static int getDoraFromIndicator(int indicator) {
        int normalized = normalizeForRiichi(indicator);

        if (normalized >= 1 && normalized <= 9) {
            return normalized == 9 ? 1 : normalized + 1;
        }
        if (normalized >= 11 && normalized <= 19) {
            return normalized == 19 ? 11 : normalized + 1;
        }
        if (normalized >= 21 && normalized <= 29) {
            return normalized == 29 ? 21 : normalized + 1;
        }

        switch (normalized) {
            case 31: return 32;
            case 32: return 33;
            case 33: return 34;
            case 34: return 31;
            case 35: return 36;
            case 36: return 37;
            case 37: return 35;
            default: return normalized;
        }
    }

    /**
     * 判断某张牌在当前宝牌指示牌下是否为宝牌。
     *
     * @param tile 待判断的牌
     * @param indicators 当前可见的宝牌指示牌
     * @return 若该牌是宝牌则返回 true
     */
    public static boolean isDoraTile(int tile, List<Integer> indicators) {
        int normalizedTile = normalizeForRiichi(tile);
        for (int indicator : indicators) {
            if (getDoraFromIndicator(indicator) == normalizedTile) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取可用于通常和牌判定的基础牌值列表。
     *
     * @return 基础牌值数组
     */
    public static int[] getBaseHuTiles() {
        return BASE_HU_TILES.clone();
    }

    /**
     * 判断某张牌是否是基础牌值。
     *
     * @param tile 牌值
     * @return 若属于数牌或字牌基础编码则返回 true
     */
    public static boolean isBaseHuTile(int tile) {
        for (int value : BASE_HU_TILES) {
            if (value == tile) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断某张牌是否是赤宝牌。
     *
     * @param tile 牌值
     * @return 若是红五万、红五饼、红五索之一则返回 true
     */
    public static boolean isRedFive(int tile) {
        return tile == RED_FIVE_MAN || tile == RED_FIVE_PIN || tile == RED_FIVE_SOU;
    }

    /**
     * 判断某张牌是否是花牌。
     *
     * @param tile 牌值
     * @return 若是春夏秋冬梅兰竹菊之一则返回 true
     */
    public static boolean isFlowerTile(int tile) {
        for (int value : FLOWER_TILES) {
            if (value == tile) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断某张牌是否可用于立直麻将牌组。
     *
     * @param tile 牌值
     * @return 若是基础牌或赤宝牌则返回 true
     */
    public static boolean isRiichiTile(int tile) {
        return isBaseHuTile(tile) || isRedFive(tile);
    }

    /**
     * 判断某张牌是否被当前规则允许使用。
     *
     * @param tile 牌值
     * @param config 规则配置
     * @return 若当前规则允许使用该牌则返回 true
     */
    public static boolean isTileAllowedByConfig(int tile, RuleConfig config) {
        if (isFlowerTile(tile)) {
            return config.isUseFlowerTiles();
        }
        if (isRedFive(tile)) {
            return config.isUseAkaDora();
        }
        if (tile >= 31 && tile <= 37) {
            return config.isUseHonorTiles();
        }
        return isBaseHuTile(tile);
    }

    /**
     * 将牌值转换为立直麻将判定时使用的基础牌值。
     *
     * @param tile 原始牌值
     * @return 归一化后的基础牌值
     */
    public static int normalizeForRiichi(int tile) {
        if (tile == RED_FIVE_MAN) {
            return 5;
        }
        if (tile == RED_FIVE_PIN) {
            return 15;
        }
        if (tile == RED_FIVE_SOU) {
            return 25;
        }
        return tile;
    }

    /**
     * 判断某张归一化后的牌是否属于数牌。
     *
     * @param normalizedTile 已归一化的牌值
     * @return 若属于万、饼、索数牌则返回 true
     */
    public static boolean isSuitTile(int normalizedTile) {
        return (normalizedTile >= 1 && normalizedTile <= 9)
                || (normalizedTile >= 11 && normalizedTile <= 19)
                || (normalizedTile >= 21 && normalizedTile <= 29);
    }

    /**
     * 判断某张牌是否属于幺九牌或字牌。
     *
     * @param tile 原始牌值
     * @return 若为 1、9、字牌则返回 true
     */
    public static boolean isTerminalOrHonor(int tile) {
        int normalized = normalizeForRiichi(tile);
        return normalized == 1 || normalized == 9
                || normalized == 11 || normalized == 19
                || normalized == 21 || normalized == 29
                || (normalized >= 31 && normalized <= 37);
    }

    /**
     * 获取牌值排序时使用的权重。
     *
     * @param tile 原始牌值
     * @return 越小越靠前的排序权重
     */
    public static int getSortKey(int tile) {
        if (isFlowerTile(tile)) {
            return 1000 + tile;
        }

        int normalized = normalizeForRiichi(tile);
        int offset = isRedFive(tile) ? 1 : 0;
        return normalized * 10 + offset;
    }

    /**
     * 构造一副符合指定规则的牌墙牌组。
     *
     * @param config 规则配置
     * @return 按张数展开后的整副牌列表
     */
    public static List<Integer> createWallTiles(RuleConfig config) {
        List<Integer> tiles = new ArrayList<>();

        for (int tile : BASE_HU_TILES) {
            if (!config.isUseHonorTiles() && tile >= 31 && tile <= 37) {
                continue;
            }
            if (config.isUseAkaDora() && tile == 5) {
                addTiles(tiles, tile, 3);
                tiles.add(RED_FIVE_MAN);
            } else if (config.isUseAkaDora() && tile == 15) {
                addTiles(tiles, tile, 3);
                tiles.add(RED_FIVE_PIN);
            } else if (config.isUseAkaDora() && tile == 25) {
                addTiles(tiles, tile, 3);
                tiles.add(RED_FIVE_SOU);
            } else {
                addTiles(tiles, tile, 4);
            }
        }

        if (config.isUseFlowerTiles()) {
            for (int flowerTile : FLOWER_TILES) {
                tiles.add(flowerTile);
            }
        }

        return tiles;
    }

    /**
     * 向列表中追加指定张数的同一种牌。
     *
     * @param tiles 目标列表
     * @param tile 牌值
     * @param count 张数
     */
    private static void addTiles(List<Integer> tiles, int tile, int count) {
        for (int i = 0; i < count; i++) {
            tiles.add(tile);
        }
    }
}
