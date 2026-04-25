package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示一次胡牌判定的结果。
 */
public class HuResult {
    private boolean canHu;
    private String huType;
    private List<Integer> tingTiles;
    private List<Yaku> yakus;

    /**
     * 创建一个默认的胡牌结果对象。
     */
    public HuResult() {
        this.canHu = false;
        this.huType = "未胡";
        this.tingTiles = new ArrayList<>();
        this.yakus = new ArrayList<>();
    }

    /**
     * 获取当前是否可以和牌。
     *
     * @return 若当前牌组可和则返回 true
     */
    public boolean isCanHu() {
        return canHu;
    }

    /**
     * 设置当前是否可以和牌。
     *
     * @param canHu 是否可以和牌
     */
    public void setCanHu(boolean canHu) {
        this.canHu = canHu;
    }

    /**
     * 获取当前和牌类型。
     *
     * @return 和牌类型文本
     */
    public String getHuType() {
        return huType;
    }

    /**
     * 设置当前和牌类型。
     *
     * @param huType 和牌类型文本
     */
    public void setHuType(String huType) {
        this.huType = huType;
    }

    /**
     * 获取当前听牌列表。
     *
     * @return 听牌列表
     */
    public List<Integer> getTingTiles() {
        return tingTiles;
    }

    /**
     * 设置当前听牌列表。
     *
     * @param tingTiles 听牌列表
     */
    public void setTingTiles(List<Integer> tingTiles) {
        this.tingTiles = tingTiles;
    }

    /**
     * 获取当前命中的役种列表。
     *
     * @return 役种列表
     */
    public List<Yaku> getYakus() {
        return yakus;
    }

    /**
     * 设置当前命中的役种列表。
     *
     * @param yakus 役种列表
     */
    public void setYakus(List<Yaku> yakus) {
        this.yakus = yakus;
    }
}
