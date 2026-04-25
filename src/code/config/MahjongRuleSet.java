package config;

import debug.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

/**
 * 玩法规则集接口。
 */
public interface MahjongRuleSet {

    /**
     * 获取玩法类型。
     *
     * @return 玩法枚举
     */
    MahjongVariant getVariant();

    /**
     * 获取玩法展示名。
     *
     * @return 展示名称
     */
    String getDisplayName();

    /**
     * 创建该玩法对应的牌张配置。
     *
     * @return 规则配置
     */
    RuleConfig createRuleConfig();

    /**
     * 创建当前玩法的多人桌面预览状态。
     *
     * @return 预览状态
     */
    MultiPlayerTableState createPreviewTableState();
}
