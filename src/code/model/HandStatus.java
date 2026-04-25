package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

/**
 * 表示当前手牌的大类状态。
 */
public enum HandStatus {
    MENZEN("门清"),
    RIICHI("立直"),
    OPEN("副露");

    private final String displayName;

    /**
     * 创建一个手牌状态。
     *
     * @param displayName 状态显示名
     */
    HandStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取手牌状态显示名。
     *
     * @return 中文显示名
     */
    public String getDisplayName() {
        return displayName;
    }
}
