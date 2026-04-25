package config;

import debug.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

/**
 * 支持的麻将玩法类型。
 */
public enum MahjongVariant {
    RIICHI("立直麻将"),
    GUOBIAO("国标麻将"),
    SICHUAN("川麻");

    private final String displayName;

    MahjongVariant(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 获取玩法展示名。
     *
     * @return 玩法名称
     */
    public String getDisplayName() {
        return displayName;
    }
}
