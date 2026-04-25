package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 表示副露区中的一个固定面子。
 */
public class OpenMeld {
    private final List<Integer> tiles;
    private final String suffix;

    /**
     * 创建一个副露面子。
     *
     * @param tiles 面子中的牌
     * @param suffix 展示时附加的说明
     */
    public OpenMeld(List<Integer> tiles, String suffix) {
        this.tiles = new ArrayList<>(tiles);
        this.suffix = suffix;
    }

    /**
     * 获取面子中的牌。
     *
     * @return 面子牌列表
     */
    public List<Integer> getTiles() {
        return new ArrayList<>(tiles);
    }

    /**
     * 获取展示时附加的说明。
     *
     * @return 面子说明
     */
    public String getSuffix() {
        return suffix;
    }

    /**
     * 获取用于展示的说明文本，不包含来源方向信息。
     *
     * @return 展示说明
     */
    public String getDisplaySuffix() {
        if (suffix == null) {
            return "";
        }
        int markerIndex = suffix.indexOf('@');
        return markerIndex >= 0 ? suffix.substring(0, markerIndex) : suffix;
    }

    /**
     * 获取该副露的来源方位。
     *
     * @return 来源方位；若未记录则返回 null
     */
    public TableSide getSourceSide() {
        if (suffix == null) {
            return null;
        }
        int markerIndex = suffix.indexOf('@');
        if (markerIndex < 0 || markerIndex >= suffix.length() - 1) {
            return null;
        }
        try {
            return TableSide.valueOf(suffix.substring(markerIndex + 1));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    /**
     * 判断该副露是否按暗杠形态展示。
     *
     * @return 若需要用牌背展示两侧则返回 true
     */
    public boolean isConcealedKan() {
        return suffix != null && suffix.contains("暗");
    }
}
