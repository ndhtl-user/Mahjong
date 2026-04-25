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
    RIICHI("立直", 1, 0, false, "门清听牌后宣告立直。"),
    DOUBLE_RIICHI("双立直", 2, 0, false, "第一巡内门清立直。"),
    IPPATSU("一发", 1, 0, false, "立直后在一巡内和牌且期间无人鸣牌。"),
    CHANKAN("抢杠", 1, 1, false, "抢他人加杠牌荣和。"),
    RINSHAN_KAIHOU("岭上开花", 1, 1, false, "杠后补牌自摸和牌。"),
    HAITEI("海底摸月", 1, 1, false, "以海底最后一张自摸和牌。"),
    HOUTEI("河底捞鱼", 1, 1, false, "以河底最后一张荣和。"),
    MENZEN_TSUMO("门前清自摸和", 1, 0, false, "门清状态下自摸和牌。"),
    PINFU("平和", 1, 0, false, "四组顺子加无符雀头与两面听。"),
    IIPEIKOU("一杯口", 1, 0, false, "门清下存在一组同花色同数字顺子两次。"),
    RYANPEIKOU("二杯口", 3, 0, false, "门清下存在两组一杯口。"),
    CHIITOITSU("七对子", 2, 0, false, "由七个对子组成。"),
    YAKUHAI_HAKU("役牌 白", 1, 1, false, "白板刻子或杠子。"),
    YAKUHAI_HATSU("役牌 发", 1, 1, false, "发财刻子或杠子。"),
    YAKUHAI_CHUN("役牌 中", 1, 1, false, "红中刻子或杠子。"),
    YAKUHAI_SEAT_WIND("役牌 门风牌", 1, 1, false, "自风刻子或杠子。"),
    YAKUHAI_PREVAILING_WIND("役牌 场风牌", 1, 1, false, "场风刻子或杠子。"),
    TANYAO("断幺九", 1, 1, false, "牌组中不含幺九牌与字牌。"),
    CHANTA("混全带幺九", 2, 1, false, "每组面子和雀头都含幺九牌。"),
    ITTSUU("一气通贯", 2, 1, false, "同一花色集齐 123、456、789。"),
    SANSHOKU_DOUJUN("三色同顺", 2, 1, false, "三种花色拥有同数字顺子。"),
    SANSHOKU_DOUKOU("三色同刻", 2, 2, false, "三种花色拥有同数字刻子。"),
    SANKANTSU("三杠子", 2, 2, false, "和牌时拥有三组杠子。"),
    TOITOI("对对和", 2, 2, false, "由四组刻子或杠子组成。"),
    SANANKOU("三暗刻", 2, 2, false, "拥有三组暗刻或暗杠。"),
    SHOUSANGEN("小三元", 2, 2, false, "三元牌中两组刻子加一对雀头。"),
    HONROUTOU("混老头", 2, 2, false, "全由幺九牌与字牌组成。"),
    JUNCHAN("纯全带幺九", 3, 2, false, "每组面子和雀头都含幺九数牌且不含字牌。"),
    HONITSU("混一色", 3, 2, false, "仅由一种花色与字牌组成。"),
    CHINITSU("清一色", 6, 5, false, "仅由一种花色组成。"),
    NAGASHI_MANGAN("流局满贯", 0, 0, false, "流局时自己打出的全是幺九牌且未被鸣。"),
    TENHOU("天和", 0, 0, true, "庄家第一巡自摸和牌。"),
    CHIIHOU("地和", 0, 0, true, "闲家第一巡自摸和牌。"),
    DAISANGEN("大三元", 0, 0, true, "三元牌三组刻子或杠子。"),
    SUUANKOU("四暗刻", 0, 0, true, "四组暗刻或暗杠。"),
    TSUUIISOU("字一色", 0, 0, true, "全由字牌组成。"),
    RYUUIISOU("绿一色", 0, 0, true, "全由发与绿色数牌组成。"),
    CHINROUTOU("清老头", 0, 0, true, "全由幺九数牌组成。"),
    KOKUSHI_MUSOU("国士无双", 0, 0, true, "十三种幺九牌齐全且其中一种成对。"),
    SHOUSUUSHII("小四喜", 0, 0, true, "风牌中三组刻子加一对雀头。"),
    SUUKANTSU("四杠子", 0, 0, true, "和牌时拥有四组杠子。"),
    CHUUREN_POUTOU("九莲宝灯", 0, 0, true, "门清清一色下形成 1112345678999 加任意同色一张。"),
    DAISUUSHII("大四喜", 0, 0, true, "四风牌全部组成刻子或杠子。");

    private final String displayName;
    private final int closedHan;
    private final int openHan;
    private final boolean yakuman;
    private final String description;

    /**
     * 创建一个立直麻将役种定义。
     *
     * @param displayName 役种名
     * @param closedHan 门清番数
     * @param openHan 副露番数
     * @param yakuman 是否是役满
     * @param description 役种说明
     */
    RiichiYaku(String displayName, int closedHan, int openHan, boolean yakuman, String description) {
        this.displayName = displayName;
        this.closedHan = closedHan;
        this.openHan = openHan;
        this.yakuman = yakuman;
        this.description = description;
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
}
