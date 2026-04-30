package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

/**
 * 立直麻将役种列表。
 *
 * <p>当前仅提供役种定义与基础元数据，尚未接入自动判定逻辑。</p>
 */
public enum RiichiYaku implements Yaku {
    RIICHI("立直", 1, 0, false, "门清听牌后宣告立直。", false),
    DOUBLE_RIICHI("双立直", 2, 0, false, "第一巡内门清立直。", false),
    IPPATSU("一发", 1, 0, false, "立直后在一巡内和牌且期间无人鸣牌。", false),
    CHANKAN("抢杠", 1, 1, false, "抢他人加杠牌荣和。", false),
    RINSHAN_KAIHOU("岭上开花", 1, 1, false, "杠后补牌自摸和牌。", false),
    HAITEI("海底摸月", 1, 1, false, "以海底最后一张自摸和牌。", false),
    HOUTEI("河底捞鱼", 1, 1, false, "以河底最后一张荣和。", false),
    MENZEN_TSUMO("门前清自摸和", 1, 0, false, "门清状态下自摸和牌。", false),
    PINFU("平和", 1, 0, false, "四组顺子加无符雀头与两面听。", false),
    IIPEIKOU("一杯口", 1, 0, false, "门清下存在一组同花色同数字顺子两次。", false),
    RYANPEIKOU("二杯口", 3, 0, false, "门清下存在两组一杯口。", false),
    CHIITOITSU("七对子", 2, 0, false, "由七个对子组成。", false),
    YAKUHAI_HAKU("役牌 白", 1, 1, false, "白板刻子或杠子。", false),
    YAKUHAI_HATSU("役牌 发", 1, 1, false, "发财刻子或杠子。", false),
    YAKUHAI_CHUN("役牌 中", 1, 1, false, "红中刻子或杠子。", false),
    YAKUHAI_SEAT_WIND("役牌 门风牌", 1, 1, false, "自风刻子或杠子。", false),
    YAKUHAI_PREVAILING_WIND("役牌 场风牌", 1, 1, false, "场风刻子或杠子。", false),
    TANYAO("断幺九", 1, 1, false, "牌组中不含幺九牌与字牌。", false),
    CHANTA("混全带幺九", 2, 1, false, "每组面子和雀头都含幺九牌。", false),
    ITTSUU("一气通贯", 2, 1, false, "同一花色集齐 123、456、789。", false),
    SANSHOKU_DOUJUN("三色同顺", 2, 1, false, "三种花色拥有同数字顺子。", false),
    SANSHOKU_DOUKOU("三色同刻", 2, 2, false, "三种花色拥有同数字刻子。", false),
    SANKANTSU("三杠子", 2, 2, false, "和牌时拥有三组杠子。", false),
    TOITOI("对对和", 2, 2, false, "由四组刻子或杠子组成。", false),
    SANANKOU("三暗刻", 2, 2, false, "拥有三组暗刻或暗杠。", false),
    SHOUSANGEN("小三元", 2, 2, false, "三元牌中两组刻子加一对雀头。", false),
    HONROUTOU("混老头", 2, 2, false, "全由幺九牌与字牌组成。", false),
    JUNCHAN("纯全带幺九", 3, 2, false, "每组面子和雀头都含幺九数牌且不含字牌。", false),
    HONITSU("混一色", 3, 2, false, "仅由一种花色与字牌组成。", false),
    CHINITSU("清一色", 6, 5, false, "仅由一种花色组成。", false),
    NAGASHI_MANGAN("流局满贯", 0, 0, false, "流局时自己打出的全是幺九牌且未被鸣。", false),
    TENHOU("天和", 0, 0, true, "庄家第一巡自摸和牌。", false),
    CHIIHOU("地和", 0, 0, true, "闲家第一巡自摸和牌。", false),
    DAISANGEN("大三元", 0, 0, true, "三元牌三组刻子或杠子。", false),
    SUUANKOU("四暗刻", 0, 0, true, "四组暗刻或暗杠。", false),
    TSUUIISOU("字一色", 0, 0, true, "全由字牌组成。", false),
    RYUUIISOU("绿一色", 0, 0, true, "全由发与绿色数牌组成。", false),
    CHINROUTOU("清老头", 0, 0, true, "全由幺九数牌组成。", false),
    KOKUSHI_MUSOU("国士无双", 0, 0, true, "十三种幺九牌齐全且其中一种成对。", false),
    SHOUSUUSHII("小四喜", 0, 0, true, "风牌中三组刻子加一对雀头。", false),
    SUUKANTSU("四杠子", 0, 0, true, "和牌时拥有四组杠子。", false),
    CHUUREN_POUTOU("九莲宝灯", 0, 0, true, "门清清一色下形成 1112345678999 加任意同色一张。", false),
    DAISUUSHII("大四喜", 0, 0, true, "四风牌全部组成刻子或杠子。", false),
    DAICHIISHIN("大七星", 0, 0, true, "字一色的七对子", true),
    HONKONGQUE("红孔雀", 0, 0, true, "全由红中和非绿牌的索子构成", true),
    DAISHALIN("大车轮", 0, 0, true, "由筒子的2-8构成的连7对", true),
    DAISHULIN("大数邻", 0, 0, true, "由万子的2-8构成的连7对", true),
    DAICHIKULIN("大竹林", 0, 0, true, "由索子的2-8构成的连7对", true),
    IISOOSUUSHUN("一色四同顺", 0, 0, true, "由两个相同的一杯口组成", true),
    BAIMANGOKU("百万石" , 0, 0, true, "全由万子的数牌总计100以上成立", true),
    HEIIISOU("黑一色", 0, 0, true, "全由2，4，8饼和所有的风牌构成", true),
    ISHIINOUENIMOSANNEN("石上三年", 0, 0, true, "双立直+海底摸月/河底摸鱼", true),
    ISOUKISANJUN("一色三同顺", 3, 2, false, "三个相同的顺子", true),
    SANNRENNKOO("三连刻", 2, 2, false, "三个相同花色且相邻的刻子", true),
    WUMENSAI("五门齐", 2, 2, false, "同时拥有万/索/条/风/三元的胡牌型", true),
    JUUARURAOTAI("十二落抬", 1, 1, false, "4副露单骑", true),
    TSUBAMEGAESHI("燕返", 1, 1, false, "荣和他家的立直宣言牌（仅第一张）", true),
    KANGFURI("杠振", 1, 1, false, "杠上炮", true);

    private final String displayName;
    private final int closedHan;
    private final int openHan;
    private final boolean yakuman;
    private final String description;
    private final boolean isLocalYaku;

    /**
     * 创建一个立直麻将役种定义。
     *
     * @param displayName 役种名
     * @param closedHan 门清番数
     * @param openHan 副露番数
     * @param yakuman 是否是役满
     * @param description 役种说明
     */
    RiichiYaku(String displayName, int closedHan, int openHan, boolean yakuman, String description, boolean isLocalYaku) {
        this.displayName = displayName;
        this.closedHan = closedHan;
        this.openHan = openHan;
        this.yakuman = yakuman;
        this.description = description;
        this.isLocalYaku = isLocalYaku;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public int getClosedHan() {
        return closedHan;
    }

    @Override
    public int getOpenHan() {
        return openHan;
    }

    @Override
    public boolean isYakuman() {
        return yakuman;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean isLocalYaku() { return isLocalYaku; }
}
