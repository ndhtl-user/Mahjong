package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RiichiHuChecker {

    // 1-9 万
    // 11-19 饼
    // 21-29 条
    // 31-37 东南西北白发中
    private static final int[] ALL_TILES = TileCatalog.getBaseHuTiles();

    // 国士无双的13种幺九牌
    private static final int[] KOKUSHI_TILES = {
            1, 9, 11, 19, 21, 29,
            31, 32, 33, 34, 35, 36, 37
    };

    /**
     * 检查当前牌组在门清状态下是否可以和牌。
     *
     * @param tiles 当前闭手部分加上摸入牌后的完整牌组
     * @return 和牌结果，包含是否可和以及和牌类型
     */
    public HuResult checkHu(int[] tiles) {
        return checkHu(tiles, 0);
    }

    /**
     * 检查当前牌组在已有固定面子的情况下是否可以和牌。
     *
     * @param tiles 当前仍在闭手中的牌，加上本次摸入牌后的牌组
     * @param fixedMeldCount 已经固定下来的面子数量，例如吃、碰、杠
     * @return 和牌结果，包含是否可和以及和牌类型
     * @throws IllegalArgumentException 当牌数或固定面子数不合法时抛出
     */
    public HuResult checkHu(int[] tiles, int fixedMeldCount) {
        validateTiles(tiles);
        validateFixedMeldCount(fixedMeldCount);

        int expectedTileCount = 14 - fixedMeldCount * 3;
        if (tiles.length != expectedTileCount) {
            throw new IllegalArgumentException(
                    "checkHu 需要传入 " + expectedTileCount + " 张闭手牌，当前张数: "
                            + tiles.length + "，已固定面子数: " + fixedMeldCount
            );
        }

        int[] counts = buildCounts(tiles);
        HuResult result = new HuResult();

        if (fixedMeldCount == 0 && isKokushiMusou(counts)) {
            result.setCanHu(true);
            result.setHuType("国士无双");
            return result;
        }

        if (fixedMeldCount == 0 && isChiitoitsu(counts)) {
            result.setCanHu(true);
            result.setHuType("七对子");
            return result;
        }

        if (isStandardHu(Arrays.copyOf(counts, counts.length), 4 - fixedMeldCount)) {
            result.setCanHu(true);
            result.setHuType("普通形");
            return result;
        }

        result.setCanHu(false);
        result.setHuType("未和牌");
        return result;
    }

    /**
     * 检查门清状态下的闭手牌当前听哪些牌。
     *
     * @param tiles13 当前闭手中的 13 张牌
     * @return 所有可以使当前牌组和牌的听牌列表
     */
    public List<Integer> getTingTiles(int[] tiles13) {
        return getTingTiles(tiles13, 0);
    }

    /**
     * 检查已有固定面子时，闭手部分当前听哪些牌。
     *
     * @param tiles13 当前仍在闭手中的牌
     * @param fixedMeldCount 已经固定下来的面子数量，例如吃、碰、杠
     * @return 所有可以使当前牌组和牌的听牌列表
     * @throws IllegalArgumentException 当牌数或固定面子数不合法时抛出
     */
    public List<Integer> getTingTiles(int[] tiles13, int fixedMeldCount) {
        validateTiles(tiles13);
        validateFixedMeldCount(fixedMeldCount);

        int expectedTileCount = 13 - fixedMeldCount * 3;
        if (tiles13.length != expectedTileCount) {
            throw new IllegalArgumentException(
                    "getTingTiles 需要传入 " + expectedTileCount + " 张闭手牌，当前张数: "
                            + tiles13.length + "，已固定面子数: " + fixedMeldCount
            );
        }

        int[] counts = buildCounts(tiles13);
        List<Integer> result = new ArrayList<>();

        for (int tile : ALL_TILES) {
            if (counts[tile] >= 4) {
                continue;
            }

            counts[tile]++;

            boolean canHu = isStandardHu(Arrays.copyOf(counts, counts.length), 4 - fixedMeldCount);
            if (fixedMeldCount == 0) {
                canHu = canHu || isKokushiMusou(counts) || isChiitoitsu(counts);
            }

            if (canHu) {
                result.add(tile);
            }

            counts[tile]--;
        }

        return result;
    }

    /**
     * 判断牌组是否满足普通和牌形。
     *
     * @param counts 每种牌的计数数组
     * @param targetMeldCount 还需要在闭手中凑出的面子数量
     * @return 若能够组成指定数量的面子和一对将则返回 true
     */
    private boolean isStandardHu(int[] counts, int targetMeldCount) {
        for (int tile : ALL_TILES) {
            if (counts[tile] >= 2) {
                counts[tile] -= 2; // 取将

                if (canFormAllMelds(counts, targetMeldCount)) {
                    counts[tile] += 2;
                    return true;
                }

                counts[tile] += 2; // 回溯
            }
        }
        return false;
    }

    /**
     * 递归检查剩余牌是否都能组成指定数量的面子。
     *
     * @param counts 每种牌的计数数组
     * @param remainingMelds 当前还需要组成的面子数量
     * @return 若剩余牌可以全部拆成面子则返回 true
     */
    private boolean canFormAllMelds(int[] counts, int remainingMelds) {
        if (remainingMelds == 0) {
            return findFirstNonZero(counts) == -1;
        }

        int firstTile = findFirstNonZero(counts);

        if (firstTile == -1) {
            return false;
        }

        // 先尝试刻子
        if (counts[firstTile] >= 3) {
            counts[firstTile] -= 3;
            if (canFormAllMelds(counts, remainingMelds - 1)) {
                counts[firstTile] += 3;
                return true;
            }
            counts[firstTile] += 3;
        }

        // 再尝试顺子
        if (canStartSequence(firstTile, counts)) {
            counts[firstTile]--;
            counts[firstTile + 1]--;
            counts[firstTile + 2]--;

            if (canFormAllMelds(counts, remainingMelds - 1)) {
                counts[firstTile]++;
                counts[firstTile + 1]++;
                counts[firstTile + 2]++;
                return true;
            }

            counts[firstTile]++;
            counts[firstTile + 1]++;
            counts[firstTile + 2]++;
        }

        return false;
    }

    /**
     * 判断牌组是否满足七对子。
     *
     * @param counts 每种牌的计数数组
     * @return 若恰好由七个对子组成则返回 true
     */
    private boolean isChiitoitsu(int[] counts) {
        int pairCount = 0;

        for (int tile : ALL_TILES) {
            if (counts[tile] == 2) {
                pairCount++;
            } else if (counts[tile] == 0) {
                continue;
            } else {
                return false;
            }
        }

        return pairCount == 7;
    }

    /**
     * 判断牌组是否满足国士无双。
     *
     * @param counts 每种牌的计数数组
     * @return 若 13 种幺九牌齐全且其中一种成对则返回 true
     */
    private boolean isKokushiMusou(int[] counts) {
        int pairCount = 0;

        for (int tile : KOKUSHI_TILES) {
            if (counts[tile] == 0) {
                return false;
            } else if (counts[tile] == 2) {
                pairCount++;
            } else if (counts[tile] > 2) {
                return false;
            }
        }

        for (int tile : ALL_TILES) {
            if (!contains(KOKUSHI_TILES, tile) && counts[tile] > 0) {
                return false;
            }
        }

        return pairCount == 1;
    }

    /**
     * 找到计数数组中第一张剩余数量大于 0 的牌。
     *
     * @param counts 每种牌的计数数组
     * @return 第一张仍有剩余的牌值；若没有则返回 -1
     */
    private int findFirstNonZero(int[] counts) {
        for (int tile : ALL_TILES) {
            if (counts[tile] > 0) {
                return tile;
            }
        }
        return -1;
    }

    /**
     * 判断某张牌能否作为顺子的起点。
     *
     * @param tile 待判断的牌
     * @param counts 每种牌的计数数组
     * @return 若该牌及其后两张牌都存在且属于同一花色数牌则返回 true
     */
    private boolean canStartSequence(int tile, int[] counts) {
        if (!isSuitTile(tile)) {
            return false;
        }

        int rank = tile % 10;
        if (rank > 7) {
            return false;
        }

        return counts[tile + 1] > 0 && counts[tile + 2] > 0;
    }

    /**
     * 判断某张牌是否属于数牌。
     *
     * @param tile 待判断的牌
     * @return 若是万、饼、条中的数牌则返回 true
     */
    private boolean isSuitTile(int tile) {
        return (tile >= 1 && tile <= 9)
                || (tile >= 11 && tile <= 19)
                || (tile >= 21 && tile <= 29);
    }

    /**
     * 将牌组转换成每种牌的计数数组。
     *
     * @param tiles 牌组数组
     * @return 下标为牌值、值为出现次数的计数数组
     */
    private int[] buildCounts(int[] tiles) {
        int[] counts = new int[38];
        for (int tile : tiles) {
            counts[TileCatalog.normalizeForRiichi(tile)]++;
        }
        return counts;
    }

    /**
     * 检查牌组输入是否合法。
     *
     * @param tiles 待校验的牌组
     * @throws IllegalArgumentException 当牌组为 null、含非法牌值或同牌超过四张时抛出
     */
    private void validateTiles(int[] tiles) {
        if (tiles == null) {
            throw new IllegalArgumentException("牌数组不能为 null");
        }

        int[] counts = new int[38];

        for (int tile : tiles) {
            if (!TileCatalog.isRiichiTile(tile)) {
                throw new IllegalArgumentException("非法牌值: " + tile);
            }

            int normalizedTile = TileCatalog.normalizeForRiichi(tile);
            counts[normalizedTile]++;
            if (counts[normalizedTile] > 4) {
                throw new IllegalArgumentException("同一种牌不能超过4张: " + tile);
            }
        }
    }

    /**
     * 检查固定面子数量是否合法。
     *
     * @param fixedMeldCount 已固定的面子数量
     * @throws IllegalArgumentException 当固定面子数不在 0 到 4 之间时抛出
     */
    private void validateFixedMeldCount(int fixedMeldCount) {
        if (fixedMeldCount < 0 || fixedMeldCount > 4) {
            throw new IllegalArgumentException("固定面子数必须在 0 到 4 之间: " + fixedMeldCount);
        }
    }

    /**
     * 判断数组中是否包含指定元素。
     *
     * @param arr 待查找的数组
     * @param target 目标元素
     * @return 若数组中存在目标元素则返回 true
     */
    private boolean contains(int[] arr, int target) {
        for (int value : arr) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }
}
