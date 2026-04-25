package tile;

import config.*;
import debug.*;
import gui.*;
import model.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

public class TileOperator {

    /**
     * 从牌墙摸取起手牌并整理排序。
     *
     * @param hand 手牌列表，会被直接写入
     * @param wall 牌墙
     */
    public void dealInitialHand(List<Integer> hand, Wall wall) {
        for (int i = 0; i < 13; i++) {
            hand.add(wall.draw());
        }
        hand.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
    }

    /**
     * 从牌墙摸一张牌。
     *
     * @param wall 牌墙
     * @return 摸到的牌值
     */
    public int drawTile(Wall wall) {
        return wall.draw();
    }

    /**
     * 将闭手牌和可选摸牌拼成判定用数组。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入牌；若为空则只转换闭手部分
     * @return 已排序的整型牌组数组
     */
    public int[] toArrayForCheck(List<Integer> hand, Integer drawnTile) {
        List<Integer> temp = new ArrayList<>(hand);
        if (drawnTile != null) {
            temp.add(drawnTile);
        }
        temp.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        int[] arr = new int[temp.size()];
        for (int i = 0; i < temp.size(); i++) {
            arr[i] = temp.get(i);
        }
        return arr;
    }

    /**
     * 打出手牌中指定位置的一张，并将当前摸牌并入手牌。
     *
     * @param hand 当前闭手中的牌，会被直接修改
     * @param index 要打出的手牌下标
     * @param drawnTile 当前摸入牌
     * @return 被打出的牌值
     * @throws IllegalArgumentException 当下标越界时抛出
     */
    public int discardFromHand(List<Integer> hand, int index, int drawnTile) {
        hand.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        if (index < 0 || index >= hand.size()) {
            throw new IllegalArgumentException("下标非法");
        }

        int discarded = hand.remove(index);
        hand.add(drawnTile);
        hand.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        return discarded;
    }

    /**
     * 执行模切操作。
     *
     * @param drawnTile 当前摸入牌
     * @return 被直接打出的摸牌
     */
    public int tsumogiri(int drawnTile) {
        return drawnTile;
    }

    /**
     * 判断当前牌组是否可以暗杠。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入牌
     * @return 若存在四张相同的牌则返回 true
     */
    public boolean canAnGang(List<Integer> hand, Integer drawnTile) {
        int[] counts = new int[38];
        for (int t : hand) counts[TileCatalog.normalizeForRiichi(t)]++;
        if (drawnTile != null) counts[TileCatalog.normalizeForRiichi(drawnTile)]++;

        for (int i = 0; i < counts.length; i++) {
            if (counts[i] == 4) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取所有可以暗杠的候选牌。
     *
     * @param hand 当前闭手中的牌
     * @param drawnTile 当前摸入牌
     * @return 所有满足四张相同条件的牌值列表
     */
    public List<Integer> getAnGangCandidates(List<Integer> hand, Integer drawnTile) {
        int[] counts = new int[38];
        for (int t : hand) counts[TileCatalog.normalizeForRiichi(t)]++;
        if (drawnTile != null) counts[TileCatalog.normalizeForRiichi(drawnTile)]++;

        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] == 4) {
                result.add(i);
            }
        }
        return result;
    }

    /**
     * 执行暗杠，并把结果写入副露区。
     *
     * @param hand 当前闭手中的牌，会被直接修改
     * @param drawnTile 当前摸入牌
     * @param gangTile 要暗杠的牌值
     * @param openMelds 副露展示列表，会被追加暗杠信息
     */
    public void performAnGang(List<Integer> hand, Integer drawnTile, int gangTile, List<OpenMeld> openMelds) {
        List<Integer> full = new ArrayList<>(hand);
        if (drawnTile != null) {
            full.add(drawnTile);
        }

        int normalizedGangTile = TileCatalog.normalizeForRiichi(gangTile);
        int removed = 0;
        List<Integer> removedTiles = new ArrayList<>();
        for (int i = full.size() - 1; i >= 0; i--) {
            if (TileCatalog.normalizeForRiichi(full.get(i)) == normalizedGangTile) {
                removedTiles.add(full.remove(i));
                removed++;
                if (removed == 4) break;
            }
        }

        if (removed != 4) {
            throw new IllegalStateException("暗杠失败，未找到4张相同牌: " + gangTile);
        }

        hand.clear();
        hand.addAll(full);
        hand.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        openMelds.add(new OpenMeld(removedTiles, "（暗）-> 暗杠"));
    }

    /**
     * 统计当前听牌的总有效枚数。
     *
     * @param tingTiles 当前听牌列表
     * @param wall 当前牌墙
     * @return 所有听牌在牌墙中的剩余总数
     */
    public int countUkeIre(List<Integer> tingTiles, Wall wall) {
        int total = 0;
        for (int tile : tingTiles) {
            total += wall.getRemainingOfTile(tile);
        }
        return total;
    }
}
