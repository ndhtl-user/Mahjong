package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

/**
 * 表示麻将中的风位。
 */
public enum Wind {
    EAST(31, "东"),
    SOUTH(32, "南"),
    WEST(33, "西"),
    NORTH(34, "北");

    private final int tile;
    private final String displayName;

    /**
     * 创建一个风位定义。
     *
     * @param tile 对应牌值
     * @param displayName 显示名称
     */
    Wind(int tile, String displayName) {
        this.tile = tile;
        this.displayName = displayName;
    }

    /**
     * 获取对应风牌的牌值。
     *
     * @return 牌值
     */
    public int getTile() {
        return tile;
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
     * 获取当前风位顺时针方向的下一家风位。
     *
     * @return 顺时针下一家
     */
    public Wind nextClockwise() {
        return switch (this) {
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
            case NORTH -> EAST;
        };
    }
}
