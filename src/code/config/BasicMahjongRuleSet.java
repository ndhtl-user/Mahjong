package config;

import debug.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

/**
 * 基础规则集实现。
 */
public class BasicMahjongRuleSet implements MahjongRuleSet {
    private final MahjongVariant variant;
    private final RuleConfig ruleConfig;
    private final MultiPlayerTableState previewTableState;

    /**
     * 创建基础规则集。
     *
     * @param variant 玩法类型
     * @param ruleConfig 规则配置
     * @param previewTableState 预览桌面状态
     */
    public BasicMahjongRuleSet(MahjongVariant variant, RuleConfig ruleConfig, MultiPlayerTableState previewTableState) {
        this.variant = variant;
        this.ruleConfig = ruleConfig;
        this.previewTableState = previewTableState;
    }

    @Override
    public MahjongVariant getVariant() {
        return variant;
    }

    @Override
    public String getDisplayName() {
        return variant.getDisplayName();
    }

    @Override
    public RuleConfig createRuleConfig() {
        return ruleConfig;
    }

    @Override
    public MultiPlayerTableState createPreviewTableState() {
        return previewTableState;
    }
}
