package config;

import debug.*;
import gui.*;
import model.*;
import tile.*;
import win.*;

import java.util.List;

/**
 * 提供内置玩法规则集。
 */
public final class MahjongRuleSets {
    private static final MahjongRuleSet RIICHI = new BasicMahjongRuleSet(
            MahjongVariant.RIICHI,
            RuleConfig.defaultRiichi(),
            new MultiPlayerTableState(
                    MahjongVariant.RIICHI,
                    "四人 - 东南",
                    "东1局",
                    0,
                    4,
                    0,
                    true,
                    false,
                    "荒牌流局",
                    null,
                    List.of(26),
                    List.of(
                            new PlayerSeatState(
                                    TableSide.TOP, "电脑A", "稳健型", 25000, Wind.WEST, 13,
                                    List.of(),
                                    List.of(31, 15, 26, 9, 14, 22),
                                    0,
                                    false
                            ),
                            new PlayerSeatState(
                                    TableSide.RIGHT, "电脑B", "副露派", 25000, Wind.SOUTH, 13,
                                    List.of(),
                                    List.of(27, 11, 24, 33, 7, 19),
                                    0,
                                    false
                            ),
                            new PlayerSeatState(
                                    TableSide.BOTTOM,
                                    "ndhtl",
                                    "当前玩家",
                                    25000,
                                    Wind.EAST,
                                    14,
                                    List.of(1, 2, 9, 11, 14, 18, 19, 22, 23, 25, 26, 33, 36, 37),
                                    List.of(21, 5, 32, 18, 29, 35),
                                    0,
                                    true
                            ),
                            new PlayerSeatState(
                                    TableSide.LEFT, "电脑C", "进攻型", 24000, Wind.NORTH, 13,
                                    List.of(),
                                    List.of(13, 17, 28, 34, 6, 23),
                                    0,
                                    false
                            )
                    ),
                    List.of()
            )
    );

    private static final MahjongRuleSet GUOBIAO = new BasicMahjongRuleSet(
            MahjongVariant.GUOBIAO,
            RuleConfig.defaultGuobiao(),
            new MultiPlayerTableState(
                    MahjongVariant.GUOBIAO,
                    "四人 - 全庄",
                    "第1圈",
                    0,
                    0,
                    60,
                    false,
                    false,
                    "",
                    null,
                    List.of(),
                    List.of(
                            new PlayerSeatState(TableSide.TOP, "电脑A", "国标测试位", 1000, Wind.WEST, 13, List.of(), List.of(), -1, false),
                            new PlayerSeatState(TableSide.RIGHT, "电脑B", "国标测试位", 1000, Wind.SOUTH, 13, List.of(), List.of(), -1, false),
                            new PlayerSeatState(
                                    TableSide.BOTTOM,
                                    "ndhtl",
                                    "当前玩家",
                                    1000,
                                    Wind.EAST,
                                    14,
                                    List.of(1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 31, 33, 35, 37),
                                    List.of(),
                                    -1,
                                    true
                            ),
                            new PlayerSeatState(TableSide.LEFT, "电脑C", "国标测试位", 1000, Wind.NORTH, 13, List.of(), List.of(), -1, false)
                    ),
                    List.of()
            )
    );

    private static final MahjongRuleSet SICHUAN = new BasicMahjongRuleSet(
            MahjongVariant.SICHUAN,
            RuleConfig.defaultSichuan(),
            new MultiPlayerTableState(
                    MahjongVariant.SICHUAN,
                    "四人 - 东风",
                    "第1局",
                    0,
                    0,
                    55,
                    false,
                    false,
                    "",
                    null,
                    List.of(),
                    List.of(
                            new PlayerSeatState(TableSide.TOP, "电脑A", "川麻测试位", 0, Wind.WEST, 13, List.of(), List.of(), -1, false),
                            new PlayerSeatState(TableSide.RIGHT, "电脑B", "川麻测试位", 0, Wind.SOUTH, 13, List.of(), List.of(), -1, false),
                            new PlayerSeatState(
                                    TableSide.BOTTOM,
                                    "ndhtl",
                                    "当前玩家",
                                    0,
                                    Wind.EAST,
                                    14,
                                    List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 11, 12, 13, 14, 15),
                                    List.of(),
                                    -1,
                                    true
                            ),
                            new PlayerSeatState(TableSide.LEFT, "电脑C", "川麻测试位", 0, Wind.NORTH, 13, List.of(), List.of(), -1, false)
                    ),
                    List.of()
            )
    );

    private MahjongRuleSets() {
    }

    public static MahjongRuleSet riichi() {
        return RIICHI;
    }

    public static MahjongRuleSet guobiao() {
        return GUOBIAO;
    }

    public static MahjongRuleSet sichuan() {
        return SICHUAN;
    }
}
