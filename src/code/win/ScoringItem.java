package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

/**
 * 表示结算画面中的一个得分项。
 */
public class ScoringItem {
    private final String displayName;
    private final int han;
    private final boolean yakuman;
    private final int yakumanMultiplier;

    /**
     * 创建一个得分项。
     *
     * @param displayName 显示名称
     * @param han 番数
     * @param yakuman 是否为役满项
     */
    public ScoringItem(String displayName, int han, boolean yakuman) {
        this(displayName, han, yakuman, yakuman ? Math.max(1, han / 13) : 0);
    }

    /**
     * 创建一个得分项。
     *
     * @param displayName 显示名称
     * @param han 番数
     * @param yakuman 是否为役满项
     * @param yakumanMultiplier 役满倍数
     */
    public ScoringItem(String displayName, int han, boolean yakuman, int yakumanMultiplier) {
        this.displayName = displayName;
        this.han = han;
        this.yakuman = yakuman;
        this.yakumanMultiplier = yakumanMultiplier;
    }

    /**
     * 获取显示名称。
     *
     * @return 显示名称
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 获取番数。
     *
     * @return 番数
     */
    public int getHan() {
        return han;
    }

    /**
     * 判断是否为役满项。
     *
     * @return 若为役满项则返回 true
     */
    public boolean isYakuman() {
        return yakuman;
    }

    /**
     * 获取役满倍数。
     *
     * @return 役满倍数；非役满时返回 0
     */
    public int getYakumanMultiplier() {
        return yakumanMultiplier;
    }
}
