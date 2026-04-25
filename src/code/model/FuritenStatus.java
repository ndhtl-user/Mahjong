package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

/**
 * 表示立直麻将中的振听状态。
 */
public enum FuritenStatus {
    NONE("无振听"),
    DISCARD("舍张振听"),
    SAME_TURN("同巡振听"),
    RIICHI("立直振听");

    private final String displayName;

    /**
     * 创建一个振听状态。
     *
     * @param displayName 状态显示名
     */
    FuritenStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取振听状态显示名。
     *
     * @return 中文显示名
     */
    public String getDisplayName() {
        return displayName;
    }
}
