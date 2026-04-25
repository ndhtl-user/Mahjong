package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 表示麻将牌墙，负责初始化、洗牌、摸牌和剩余牌查询。
 */
public class Wall {
    private static final int DEAD_WALL_SIZE = 14;
    private static final int INITIAL_DORA_COUNT = 1;
    private static final int MAX_DORA_COUNT = 5;

    private final List<Integer> liveWallTiles = new ArrayList<>();
    private final List<Integer> initialLiveWallTiles = new ArrayList<>();
    private final List<Integer> deadWallTiles = new ArrayList<>();
    private final List<Integer> deadWallSupplementTiles = new ArrayList<>();
    private final List<Integer> rinshanTiles = new ArrayList<>();
    private final List<Integer> doraIndicators = new ArrayList<>();
    private final List<Integer> uraIndicators = new ArrayList<>();
    private final RuleConfig config;
    private int revealedDoraCount = INITIAL_DORA_COUNT;
    private int rinshanDrawCount = 0;

    /**
     * 创建并初始化一副已洗好的牌墙。
     */
    public Wall() {
        this(RuleConfig.defaultRiichi());
    }

    /**
     * 按指定规则创建并初始化一副已洗好的牌墙。
     *
     * @param config 规则配置
     */
    public Wall(RuleConfig config) {
        this.config = config;
        shuffle();
    }

    /**
     * 按标准张数初始化整副牌墙。
     */
    private void initialize() {
        liveWallTiles.clear();
        initialLiveWallTiles.clear();
        deadWallTiles.clear();
        deadWallSupplementTiles.clear();
        rinshanTiles.clear();
        doraIndicators.clear();
        uraIndicators.clear();

        List<Integer> allTiles = TileCatalog.createWallTiles(config);
        Collections.shuffle(allTiles);

        if (allTiles.size() < DEAD_WALL_SIZE) {
            throw new IllegalStateException("牌数不足，无法构成王牌山");
        }

        int splitIndex = allTiles.size() - DEAD_WALL_SIZE;
        liveWallTiles.addAll(allTiles.subList(0, splitIndex));
        initialLiveWallTiles.addAll(liveWallTiles);
        deadWallTiles.addAll(allTiles.subList(splitIndex, allTiles.size()));

        for (int i = 0; i < 4; i++) {
            rinshanTiles.add(deadWallTiles.get(i));
        }
        for (int i = 0; i < MAX_DORA_COUNT; i++) {
            doraIndicators.add(deadWallTiles.get(4 + i * 2));
            uraIndicators.add(deadWallTiles.get(5 + i * 2));
        }

        revealedDoraCount = INITIAL_DORA_COUNT;
        rinshanDrawCount = 0;
    }

    /**
     * 随机打乱当前牌墙顺序。
     */
    public void shuffle() {
        initialize();
    }

    /**
     * 使用调试指定的手牌与牌山顺序重建牌墙。
     *
     * @param reservedTiles 已经被手牌或其他区域占用的牌
     * @param liveWallPrefix 牌墙前缀，按之后的摸牌顺序排列
     * @param deadWallConfig 王牌山配置，按调试面板顺序输入
     */
    public void setupDebugWall(List<Integer> reservedTiles, List<Integer> liveWallPrefix, List<Integer> deadWallConfig) {
        liveWallTiles.clear();
        initialLiveWallTiles.clear();
        deadWallTiles.clear();
        deadWallSupplementTiles.clear();
        rinshanTiles.clear();
        doraIndicators.clear();
        uraIndicators.clear();

        List<Integer> remainingTiles = TileCatalog.createWallTiles(config);
        removeTiles(remainingTiles, reservedTiles);
        removeTiles(remainingTiles, liveWallPrefix);
        removeTiles(remainingTiles, deadWallConfig);

        int missingDeadWallCount = Math.max(0, DEAD_WALL_SIZE - Math.min(DEAD_WALL_SIZE, deadWallConfig.size()));
        if (remainingTiles.size() < missingDeadWallCount) {
            throw new IllegalArgumentException("自定义牌过多，无法补齐王牌山");
        }

        Collections.shuffle(remainingTiles);

        List<Integer> resolvedDeadWall = buildDebugDeadWall(deadWallConfig, remainingTiles);
        deadWallTiles.addAll(resolvedDeadWall);
        liveWallTiles.addAll(liveWallPrefix);
        liveWallTiles.addAll(remainingTiles);
        initialLiveWallTiles.addAll(liveWallTiles);

        for (int i = 0; i < 4; i++) {
            rinshanTiles.add(deadWallTiles.get(i));
        }
        for (int i = 0; i < MAX_DORA_COUNT; i++) {
            doraIndicators.add(deadWallTiles.get(4 + i * 2));
            uraIndicators.add(deadWallTiles.get(5 + i * 2));
        }

        revealedDoraCount = INITIAL_DORA_COUNT;
        rinshanDrawCount = 0;
    }

    /**
     * 构造调试模式下的王牌山顺序。
     *
     * @param deadWallConfig 调试面板输入的王牌山顺序
     * @param remainingTiles 剩余可用牌池
     * @return 按内部使用顺序排好的 14 张王牌山
     */
    private List<Integer> buildDebugDeadWall(List<Integer> deadWallConfig, List<Integer> remainingTiles) {
        Integer[] mappedDeadWall = new Integer[DEAD_WALL_SIZE];
        int[] mapping = {13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0};

        for (int i = 0; i < deadWallConfig.size() && i < DEAD_WALL_SIZE; i++) {
            mappedDeadWall[mapping[i]] = deadWallConfig.get(i);
        }

        List<Integer> result = new ArrayList<>(DEAD_WALL_SIZE);
        int remainingIndex = 0;
        for (int i = 0; i < DEAD_WALL_SIZE; i++) {
            if (mappedDeadWall[i] != null) {
                result.add(mappedDeadWall[i]);
            } else {
                result.add(remainingTiles.get(remainingIndex++));
            }
        }

        if (remainingIndex > 0) {
            remainingTiles.subList(0, remainingIndex).clear();
        }
        return result;
    }

    /**
     * 判断当前牌墙是否已经为空。
     *
     * @return 若牌墙已空则返回 true
     */
    public boolean isEmpty() {
        return liveWallTiles.isEmpty();
    }

    /**
     * 从牌墙顶部摸一张牌。
     *
     * @return 摸到的牌值
     * @throws IllegalStateException 当牌墙为空时抛出
     */
    public int draw() {
        if (liveWallTiles.isEmpty()) {
            throw new IllegalStateException("牌墙已空，无法继续摸牌");
        }
        return liveWallTiles.remove(0);
    }

    /**
     * 从王牌山的岭上牌中摸一张牌。
     *
     * @return 岭上摸到的牌
     * @throws IllegalStateException 当岭上牌已摸完时抛出
     */
    public int drawRinshanTile() {
        if (rinshanDrawCount >= rinshanTiles.size()) {
            throw new IllegalStateException("岭上牌已空，无法继续补牌");
        }
        int tile = rinshanTiles.get(rinshanDrawCount++);
        if (!liveWallTiles.isEmpty()) {
            deadWallSupplementTiles.add(0, liveWallTiles.remove(liveWallTiles.size() - 1));
        }
        return tile;
    }

    /**
     * 开出下一张杠宝牌指示牌。
     *
     * @throws IllegalStateException 当可见宝牌指示牌已达到上限时抛出
     */
    public void revealKanDora() {
        if (revealedDoraCount >= MAX_DORA_COUNT) {
            throw new IllegalStateException("宝牌指示牌已全部翻开，无法继续开杠宝牌");
        }
        revealedDoraCount++;
    }

    /**
     * 获取牌墙剩余牌张数。
     *
     * @return 当前牌墙中的剩余总牌数
     */
    public int getRemainingCount() {
        return liveWallTiles.size();
    }

    public List<Integer> getInitialLiveWallTiles() {
        return new ArrayList<>(initialLiveWallTiles);
    }

    public int getNormalDrawCount() {
        return Math.max(0, initialLiveWallTiles.size() - liveWallTiles.size());
    }

    /**
     * 获取王牌山张数。
     *
     * @return 王牌山总张数
     */
    public int getDeadWallCount() {
        return deadWallTiles.size();
    }

    /**
     * 获取当前未摸出的岭上牌数量。
     *
     * @return 剩余岭上牌数量
     */
    public int getRemainingRinshanCount() {
        return rinshanTiles.size() - rinshanDrawCount;
    }

    public int getRinshanDrawCount() {
        return rinshanDrawCount;
    }

    public List<Integer> getRinshanTiles() {
        return new ArrayList<>(rinshanTiles);
    }

    public List<Integer> getDeadWallTiles() {
        return new ArrayList<>(deadWallTiles);
    }

    public List<Integer> getDeadWallTilesInDebugOrder() {
        int[] mapping = {13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0};
        List<Integer> baseOrdered = new ArrayList<>(DEAD_WALL_SIZE);
        for (int index : mapping) {
            baseOrdered.add(deadWallTiles.get(index));
        }
        List<Integer> ordered = new ArrayList<>(DEAD_WALL_SIZE);
        ordered.addAll(deadWallSupplementTiles);
        ordered.addAll(baseOrdered.subList(0, 10));
        int remainingRinshanCount = Math.max(0, 4 - rinshanDrawCount);
        ordered.addAll(baseOrdered.subList(10, 10 + remainingRinshanCount));
        return ordered;
    }

    public int getRevealedDoraCount() {
        return revealedDoraCount;
    }

    /**
     * 获取当前可见的宝牌指示牌。
     *
     * @return 宝牌指示牌列表
     */
    public List<Integer> getVisibleDoraIndicators() {
        return new ArrayList<>(doraIndicators.subList(0, revealedDoraCount));
    }

    /**
     * 获取全部宝牌指示牌槽位。
     *
     * @return 按固定顺序排列的 5 个宝牌指示牌槽位
     */
    public List<Integer> getAllDoraIndicators() {
        return new ArrayList<>(doraIndicators);
    }

    /**
     * 获取当前可见的宝牌列表。
     *
     * @return 实际宝牌的基础牌值列表
     */
    public List<Integer> getVisibleDoraTiles() {
        List<Integer> result = new ArrayList<>();
        for (int indicator : getVisibleDoraIndicators()) {
            result.add(TileCatalog.getDoraFromIndicator(indicator));
        }
        return result;
    }

    /**
     * 获取当前可见的里宝牌指示牌。
     *
     * @return 与已翻开宝牌指示牌对应的里宝牌指示牌列表
     */
    public List<Integer> getVisibleUraIndicators() {
        return new ArrayList<>(uraIndicators.subList(0, revealedDoraCount));
    }

    /**
     * 获取全部里宝牌指示牌槽位。
     *
     * @return 按固定顺序排列的 5 个里宝牌指示牌槽位
     */
    public List<Integer> getAllUraIndicators() {
        return new ArrayList<>(uraIndicators);
    }

    /**
     * 获取当前可见的里宝牌列表。
     *
     * @return 实际里宝牌的基础牌值列表
     */
    public List<Integer> getVisibleUraDoraTiles() {
        List<Integer> result = new ArrayList<>();
        for (int indicator : getVisibleUraIndicators()) {
            result.add(TileCatalog.getDoraFromIndicator(indicator));
        }
        return result;
    }

    /**
     * 统计指定牌在牌墙中的剩余张数。
     *
     * @param tile 要统计的牌值
     * @return 该牌在牌墙中的剩余数量
     */
    public int getRemainingOfTile(int tile) {
        int count = 0;
        int target = TileCatalog.normalizeForRiichi(tile);
        for (int t : liveWallTiles) {
            if (TileCatalog.normalizeForRiichi(t) == target) {
                count++;
            }
        }
        return count;
    }

    /**
     * 从牌池中移除一组指定牌。
     *
     * @param source 牌池
     * @param toRemove 要移除的牌
     */
    private void removeTiles(List<Integer> source, List<Integer> toRemove) {
        for (int tile : toRemove) {
            if (!source.remove((Integer) tile)) {
                throw new IllegalArgumentException("牌张数量不足，无法放入调试配置: " + TilePrinter.toString(tile));
            }
        }
    }
}
