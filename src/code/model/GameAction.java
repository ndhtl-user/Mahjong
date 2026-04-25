package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

/**
 * 表示 GUI 中可显示的操作按钮。
 */
public enum GameAction {
    SKIP("跳过"),
    CHI("吃"),
    PON("碰"),
    GANG("杠"),
    RIICHI("立直"),
    CANCEL_RIICHI("取消"),
    RON("和"),
    TSUMO("自摸"),
    ABORTIVE_DRAW("流局");

    private final String label;

    /**
     * 创建一个操作定义。
     *
     * @param label 按钮文本
     */
    GameAction(String label) {
        this.label = label;
    }

    /**
     * 获取按钮文本。
     *
     * @return 按钮文本
     */
    public String getLabel() {
        return label;
    }
}
