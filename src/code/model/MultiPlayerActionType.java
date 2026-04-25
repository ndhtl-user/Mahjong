package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

/**
 * 表示多人回合中最近一次可视动作类型。
 */
public enum MultiPlayerActionType {
    NONE,
    DRAW,
    DISCARD,
    RIICHI,
    CHI,
    PON,
    GANG,
    RON,
    TSUMO
}
