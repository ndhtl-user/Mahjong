package config;

import debug.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

/**
 * 表示一套麻将规则对牌张配置的开关。
 */
public class RuleConfig {
    private final boolean useAkaDora;
    private final boolean useFlowerTiles;
    private final boolean useHonorTiles;

    /**
     * 创建一套规则配置。
     *
     * @param useAkaDora 是否启用赤宝牌
     * @param useFlowerTiles 是否启用花牌
     * @param useHonorTiles 是否启用字牌
     */
    public RuleConfig(boolean useAkaDora, boolean useFlowerTiles, boolean useHonorTiles) {
        this.useAkaDora = useAkaDora;
        this.useFlowerTiles = useFlowerTiles;
        this.useHonorTiles = useHonorTiles;
    }

    /**
     * 创建一套兼容旧调用方式的规则配置。
     *
     * @param useAkaDora 是否启用赤宝牌
     * @param useFlowerTiles 是否启用花牌
     */
    public RuleConfig(boolean useAkaDora, boolean useFlowerTiles) {
        this(useAkaDora, useFlowerTiles, true);
    }

    /**
     * 创建默认的立直麻将规则配置。
     *
     * @return 启用赤宝牌、不启用花牌的配置
     */
    public static RuleConfig defaultRiichi() {
        return new RuleConfig(true, false, true);
    }

    /**
     * 创建默认的国标麻将规则配置。
     *
     * @return 不启用赤宝牌、启用花牌和字牌的配置
     */
    public static RuleConfig defaultGuobiao() {
        return new RuleConfig(false, true, true);
    }

    /**
     * 创建默认的川麻规则配置。
     *
     * @return 不启用赤宝牌、不启用花牌和字牌的配置
     */
    public static RuleConfig defaultSichuan() {
        return new RuleConfig(false, false, false);
    }

    /**
     * 判断当前规则是否启用赤宝牌。
     *
     * @return 若启用赤宝牌则返回 true
     */
    public boolean isUseAkaDora() {
        return useAkaDora;
    }

    /**
     * 判断当前规则是否启用花牌。
     *
     * @return 若启用花牌则返回 true
     */
    public boolean isUseFlowerTiles() {
        return useFlowerTiles;
    }

    /**
     * 判断当前规则是否启用字牌。
     *
     * @return 若启用字牌则返回 true
     */
    public boolean isUseHonorTiles() {
        return useHonorTiles;
    }
}
