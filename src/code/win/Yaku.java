package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

/**
 * 表示一个可被判定的役种定义。
 */
public interface Yaku {

    /**
     * 获取役种中文名。
     *
     * @return 役种名称
     */
    String getDisplayName();

    /**
     * 获取门清时的番数。
     *
     * @return 门清番数；役满类固定返回 0
     */
    int getClosedHan();

    /**
     * 获取副露时的番数。
     *
     * @return 副露番数；不可副露成立或役满类时返回 0
     */
    int getOpenHan();

    /**
     * 判断该役是否属于役满。
     *
     * @return 若是役满则返回 true
     */
    boolean isYakuman();

    /**
     * 获取役种说明。
     *
     * @return 役种的简要说明
     */
    String getDescription();

    /**
     * 判断是否是古役
     *
     * @return 若是古役则返回 true
     */
    boolean isLocalYaku();
}
