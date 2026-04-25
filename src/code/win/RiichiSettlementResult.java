package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示一次立直麻将结算结果。
 */
public class RiichiSettlementResult {
    private final List<ScoringItem> scoringItems = new ArrayList<>();
    private int han;
    private int fu;
    private int points;
    private String pointDisplay = "0";

    /**
     * 获取结算项列表。
     *
     * @return 结算项列表
     */
    public List<ScoringItem> getScoringItems() {
        return new ArrayList<>(scoringItems);
    }

    /**
     * 设置结算项列表。
     *
     * @param items 结算项列表
     */
    public void setScoringItems(List<ScoringItem> items) {
        scoringItems.clear();
        scoringItems.addAll(items);
    }

    /**
     * 获取总番数。
     *
     * @return 总番数
     */
    public int getHan() {
        return han;
    }

    /**
     * 设置总番数。
     *
     * @param han 总番数
     */
    public void setHan(int han) {
        this.han = han;
    }

    /**
     * 获取符数。
     *
     * @return 符数
     */
    public int getFu() {
        return fu;
    }

    /**
     * 设置符数。
     *
     * @param fu 符数
     */
    public void setFu(int fu) {
        this.fu = fu;
    }

    /**
     * 获取得点。
     *
     * @return 得点
     */
    public int getPoints() {
        return points;
    }

    /**
     * 设置得点。
     *
     * @param points 得点
     */
    public void setPoints(int points) {
        this.points = points;
    }

    /**
     * 获取结算界面使用的得点显示文本。
     *
     * @return 得点显示文本
     */
    public String getPointDisplay() {
        return pointDisplay;
    }

    /**
     * 设置结算界面使用的得点显示文本。
     *
     * @param pointDisplay 得点显示文本
     */
    public void setPointDisplay(String pointDisplay) {
        this.pointDisplay = pointDisplay;
    }
}
