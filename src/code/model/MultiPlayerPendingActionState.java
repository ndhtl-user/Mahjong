package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 表示一次打牌后，等待本家决定是否鸣牌/和牌的动作窗口。
 */
public class MultiPlayerPendingActionState {
    private TableSide discardedSide;
    private Integer discardedTile;
    private final Map<GameAction, Boolean> actionAvailability = new EnumMap<>(GameAction.class);
    private final List<List<Integer>> chiPatterns = new ArrayList<>();

    /**
     * 创建一个空的待动作状态。
     */
    public MultiPlayerPendingActionState() {
        clear();
    }

    /**
     * 打开一次待动作窗口。
     *
     * @param discardedSide 出牌方位
     * @param discardedTile 被打出的牌
     * @param actionAvailability 当前可执行动作
     */
    public void open(
            TableSide discardedSide,
            int discardedTile,
            Map<GameAction, Boolean> actionAvailability,
            List<List<Integer>> chiPatterns
    ) {
        this.discardedSide = discardedSide;
        this.discardedTile = discardedTile;
        this.actionAvailability.clear();
        this.chiPatterns.clear();
        for (GameAction action : GameAction.values()) {
            boolean available = actionAvailability != null && Boolean.TRUE.equals(actionAvailability.get(action));
            this.actionAvailability.put(action, available);
        }
        if (chiPatterns != null) {
            for (List<Integer> chiPattern : chiPatterns) {
                if (chiPattern == null || chiPattern.isEmpty()) {
                    continue;
                }
                this.chiPatterns.add(List.copyOf(chiPattern));
            }
        }
    }

    /**
     * 清空待动作状态。
     */
    public void clear() {
        discardedSide = null;
        discardedTile = null;
        actionAvailability.clear();
        chiPatterns.clear();
        for (GameAction action : GameAction.values()) {
            actionAvailability.put(action, false);
        }
    }

    /**
     * 判断动作窗口当前是否开启。
     *
     * @return 若窗口开启则返回 true
     */
    public boolean isOpen() {
        return discardedSide != null && discardedTile != null;
    }

    /**
     * 判断某个动作当前是否可执行。
     *
     * @param action 动作
     * @return 若可执行则返回 true
     */
    public boolean isActionAvailable(GameAction action) {
        return action != null && Boolean.TRUE.equals(actionAvailability.get(action));
    }

    public TableSide getDiscardedSide() {
        return discardedSide;
    }

    public Integer getDiscardedTile() {
        return discardedTile;
    }

    public List<List<Integer>> getChiPatterns() {
        return List.copyOf(chiPatterns);
    }
}
