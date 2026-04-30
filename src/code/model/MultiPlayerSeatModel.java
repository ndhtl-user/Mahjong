package model;

import config.*;
import debug.*;
import gui.*;
import tile.*;
import win.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
/**
 * 表示多人对局中的单个座位运行时状态。
 */
public class MultiPlayerSeatModel {
    private static final int DEFAULT_STARTING_SCORE = 25000;

    private final TableSide side;
    private final String name;
    private final String baseTitle;
    private int score;
    private Wind seatWind;
    private final boolean localPlayer;
    private final List<Integer> concealedTiles = new ArrayList<>();
    private final List<Integer> initialHandTiles = new ArrayList<>();
    private final List<Integer> riverTiles = new ArrayList<>();
    private final List<Integer> discardedTiles = new ArrayList<>();
    private final List<OpenMeld> openMelds = new ArrayList<>();
    private final Map<RiichiYaku, TableSide> liabilitySides = new EnumMap<>(RiichiYaku.class);
    private Integer drawnTile;
    private boolean pendingDiscardAfterCall;
    private boolean riichiDeclared;
    private boolean riichiStickVisible;
    private boolean pendingRiichiStickReveal;
    private boolean pseudoRiichiArmed;
    private boolean doubleRiichiDeclared;
    private boolean ippatsuEligible;
    private int riichiTileIndex = -1;
    private int plannedRiichiTurn = -1;
    private final Set<Integer> restrictedDiscardTilesAfterCall = new HashSet<>();

    /**
     * 创建一个座位运行时模型。
     *
     * @param side 相对方位
     * @param name 名称
     * @param baseTitle 基础称号
     * @param score 初始分数
     * @param seatWind 门风
     * @param localPlayer 是否为自家
     */
    public MultiPlayerSeatModel(TableSide side, String name, String baseTitle, int score, Wind seatWind, boolean localPlayer) {
        this.side = side;
        this.name = name;
        this.baseTitle = baseTitle;
        this.score = score;
        this.seatWind = seatWind;
        this.localPlayer = localPlayer;
    }

    public TableSide getSide() {
        return side;
    }

    public String getName() {
        return name;
    }

    public String getBaseTitle() {
        return baseTitle;
    }

    public int getScore() {
        return score;
    }

    /**
     * 重置到起始分数。
     */
    public void resetScore() {
        this.score = DEFAULT_STARTING_SCORE;
    }

    /**
     * 直接设置当前分数。
     *
     * @param score 新分数
     */
    public void setScore(int score) {
        this.score = score;
    }

    /**
     * 对当前分数应用增减。
     *
     * @param delta 增减值
     */
    public void addScore(int delta) {
        this.score += delta;
    }

    public Wind getSeatWind() {
        return seatWind;
    }

    /**
     * 更新当前座位门风。
     *
     * @param seatWind 新门风
     */
    public void setSeatWind(Wind seatWind) {
        this.seatWind = seatWind == null ? Wind.EAST : seatWind;
    }

    public boolean isLocalPlayer() {
        return localPlayer;
    }

    public List<Integer> getConcealedTiles() {
        return new ArrayList<>(concealedTiles);
    }

    public List<Integer> getInitialHandTiles() {
        return new ArrayList<>(initialHandTiles);
    }

    public List<Integer> getRiverTiles() {
        return new ArrayList<>(riverTiles);
    }

    /**
     * 获取该家本局完整出牌历史。
     * 与牌河不同，这里不会因为牌被吃碰杠而移除。
     *
     * @return 完整出牌记录
     */
    public List<Integer> getDiscardedTiles() {
        return new ArrayList<>(discardedTiles);
    }

    /**
     * 从牌河尾部移除最近一张被鸣走的牌。
     *
     * @return 被移走的牌；若牌河为空则返回 null
     */
    public Integer claimLatestRiverTile() {
        if (riverTiles.isEmpty()) {
            return null;
        }
        int removedIndex = riverTiles.size() - 1;
        Integer removed = riverTiles.remove(removedIndex);
        if (riichiTileIndex == removedIndex) {
            riichiTileIndex = -1;
        } else if (riichiTileIndex > removedIndex) {
            riichiTileIndex--;
        }
        return removed;
    }

    public List<OpenMeld> getOpenMelds() {
        return new ArrayList<>(openMelds);
    }

    public TableSide getLiabilitySide(RiichiYaku yaku) {
        return yaku == null ? null : liabilitySides.get(yaku);
    }

    public void setLiabilitySide(RiichiYaku yaku, TableSide side) {
        if (yaku == null || side == null) {
            return;
        }
        liabilitySides.putIfAbsent(yaku, side);
    }

    public Integer getDrawnTile() {
        return drawnTile;
    }

    public boolean isPendingDiscardAfterCall() {
        return pendingDiscardAfterCall;
    }

    /**
     * 调试：直接让该家进入立直显示状态。
     *
     * @param tile 若当前牌河为空，则补上的宣言牌
     */
    public void debugDeclareRiichi(int tile) {
        if (riverTiles.isEmpty()) {
            riverTiles.add(tile);
        }
        riichiDeclared = true;
        riichiStickVisible = true;
        pendingRiichiStickReveal = false;
        pseudoRiichiArmed = false;
        doubleRiichiDeclared = false;
        riichiTileIndex = riverTiles.size() - 1;
    }

    /**
     * 调试：直接添加一个副露面子。
     *
     * @param meld 面子
     */
    public void debugAddOpenMeld(OpenMeld meld) {
        if (meld == null || !canDebugAddOpenMeld(meld.getTiles().size())) {
            return;
        }
        addOpenMeld(meld);
        consumeTilesForOpenMeld(meld.getTiles().size());
    }

    /**
     * 判断当前是否已经立直。
     *
     * @return 若已立直则返回 true
     */
    public boolean isRiichiDeclared() {
        return riichiDeclared;
    }

    public boolean isDoubleRiichiDeclared() {
        return doubleRiichiDeclared;
    }

    public void setDoubleRiichiDeclared(boolean doubleRiichiDeclared) {
        this.doubleRiichiDeclared = doubleRiichiDeclared;
    }

    public boolean isIppatsuEligible() {
        return ippatsuEligible;
    }

    public void setIppatsuEligible(boolean ippatsuEligible) {
        this.ippatsuEligible = ippatsuEligible;
    }

    /**
     * 判断当前是否已进入待立直状态。
     *
     * @return 若已经按下立直按钮待出牌则返回 true
     */
    public boolean isPseudoRiichiArmed() {
        return pseudoRiichiArmed;
    }

    /**
     * 判断立直棒当前是否应显示在桌面上。
     *
     * @return 若应显示立直棒则返回 true
     */
    public boolean isRiichiStickVisible() {
        return riichiStickVisible;
    }

    /**
     * 获取立直横置牌下标。
     *
     * @return 横置牌下标；若未立直则返回 -1
     */
    public int getRiichiTileIndex() {
        return riichiTileIndex;
    }

    /**
     * 为新一局清空运行时牌张。
     */
    public void resetForRound() {
        concealedTiles.clear();
        initialHandTiles.clear();
        riverTiles.clear();
        discardedTiles.clear();
        openMelds.clear();
        liabilitySides.clear();
        drawnTile = null;
        pendingDiscardAfterCall = false;
        riichiDeclared = false;
        riichiStickVisible = false;
        pendingRiichiStickReveal = false;
        pseudoRiichiArmed = false;
        doubleRiichiDeclared = false;
        ippatsuEligible = false;
        riichiTileIndex = -1;
        plannedRiichiTurn = -1;
        restrictedDiscardTilesAfterCall.clear();
    }

    /**
     * 载入调试手牌。
     *
     * @param debugTiles 13 张起手，或 14 张含当前摸牌
     */
    public void loadDebugHand(List<Integer> debugTiles) {
        concealedTiles.clear();
        initialHandTiles.clear();
        drawnTile = null;
        pendingDiscardAfterCall = false;

        if (debugTiles == null) {
            return;
        }

        List<Integer> handTiles = new ArrayList<>(debugTiles);
        if (handTiles.size() == 14) {
            drawnTile = handTiles.remove(handTiles.size() - 1);
        }
        concealedTiles.addAll(handTiles);
        concealedTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        initialHandTiles.addAll(concealedTiles);
    }

    /**
     * 将当前摸牌并入闭手，方便继续进行加杠或暗杠计算。
     */
    public void absorbDrawnTileIntoConcealed() {
        if (drawnTile == null) {
            return;
        }
        concealedTiles.add(drawnTile);
        drawnTile = null;
        concealedTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
    }

    /**
     * 进入调试用伪立直待出牌状态。
     */
    public void armPseudoRiichi() {
        if (!riichiDeclared) {
            pseudoRiichiArmed = true;
        }
    }

    public void cancelPseudoRiichi() {
        pseudoRiichiArmed = false;
    }

    /**
     * 发起手 13 张。
     *
     * @param operator 牌操作器
     * @param wall 牌墙
     */
    public void dealInitialHand(TileOperator operator, Wall wall) {
        concealedTiles.clear();
        initialHandTiles.clear();
        operator.dealInitialHand(concealedTiles, wall);
        initialHandTiles.addAll(concealedTiles);
        drawnTile = null;
        restrictedDiscardTilesAfterCall.clear();
    }

    /**
     * 执行摸牌。
     *
     * @param operator 牌操作器
     * @param wall 牌墙
     */
    public void draw(TileOperator operator, Wall wall) {
        drawnTile = operator.drawTile(wall);
        pendingDiscardAfterCall = false;
        restrictedDiscardTilesAfterCall.clear();
    }

    /**
     * 执行杠后的岭上补牌。
     *
     * @param wall 牌墙
     */
    public void drawRinshan(Wall wall) {
        drawnTile = wall.drawRinshanTile();
        pendingDiscardAfterCall = false;
        restrictedDiscardTilesAfterCall.clear();
    }

    /**
     * 在有人摸牌后刷新立直棒可见性。
     */
    public void revealPendingRiichiStick() {
        if (pendingRiichiStickReveal) {
            riichiStickVisible = true;
            pendingRiichiStickReveal = false;
        }
    }

    /**
     * 打出闭手中的某一张牌。
     *
     * @param index 闭手下标
     * @param operator 牌操作器
     * @return 被打出的牌
     */
    public int discardFromHand(int index, TileOperator operator) {
        if (drawnTile == null) {
            throw new IllegalStateException("当前没有摸牌，不能从手里打牌");
        }
        int discarded = operator.discardFromHand(concealedTiles, index, drawnTile);
        appendRiverTile(discarded);
        drawnTile = null;
        pendingDiscardAfterCall = false;
        restrictedDiscardTilesAfterCall.clear();
        return discarded;
    }

    /**
     * 模切当前摸牌。
     *
     * @param operator 牌操作器
     * @return 被打出的牌
     */
    public int discardDrawnTile(TileOperator operator) {
        if (drawnTile == null) {
            throw new IllegalStateException("当前没有摸牌，不能模切");
        }
        int discarded = operator.tsumogiri(drawnTile);
        appendRiverTile(discarded);
        drawnTile = null;
        pendingDiscardAfterCall = false;
        restrictedDiscardTilesAfterCall.clear();
        return discarded;
    }

    /**
     * 在吃碰后，从闭手中打出一张牌。
     *
     * @param index 闭手牌下标
     * @return 打出的牌
     */
    public int discardAfterOpenCall(int index) {
        if (!pendingDiscardAfterCall) {
            throw new IllegalStateException("当前不处于鸣牌后的弃牌阶段");
        }
        if (index < 0 || index >= concealedTiles.size()) {
            throw new IllegalArgumentException("弃牌下标越界: " + index);
        }
        int discarded = concealedTiles.remove(index);
        appendRiverTile(discarded);
        pendingDiscardAfterCall = false;
        restrictedDiscardTilesAfterCall.clear();
        return discarded;
    }

    /**
     * 生成给本家展示的手牌列表。
     *
     * @return 闭手加摸牌
     */
    public List<Integer> createVisibleTiles() {
        List<Integer> result = new ArrayList<>(concealedTiles);
        if (drawnTile != null) {
            result.add(drawnTile);
        }
        return result;
    }

    /**
     * 获取当前暗手显示张数。
     *
     * @return 暗手张数
     */
    public int getConcealedTileDisplayCount() {
        return concealedTiles.size() + (drawnTile == null ? 0 : 1);
    }

    /**
     * 获取当前固定面子数。
     *
     * @return 副露面子数量
     */
    public int getFixedMeldCount() {
        return openMelds.size();
    }

    /**
     * 判断当前是否已有副露。
     *
     * @return 若已有吃碰杠则返回 true
     */
    public boolean hasOpenMelds() {
        return !openMelds.isEmpty();
    }

    /**
     * 判断当前是否已有会破坏门清状态的明副露。
     * 暗杠仍视为门清，不应阻止后续立直判断。
     *
     * @return 若存在吃、碰、明杠或加杠则返回 true
     */
    public boolean hasOpenCalls() {
        for (OpenMeld meld : openMelds) {
            if (!meld.isConcealedKan()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取当前可加杠的归一化牌值列表。
     *
     * @return 可加杠牌值
     */
    public List<Integer> getAddedKanCandidateTiles() {
        List<Integer> candidates = new ArrayList<>();
        for (OpenMeld meld : openMelds) {
            if (!"碰".equals(meld.getDisplaySuffix()) || meld.getTiles().size() != 3) {
                continue;
            }
            int normalized = TileCatalog.normalizeForRiichi(meld.getTiles().get(0));
            boolean allSame = true;
            for (int tile : meld.getTiles()) {
                if (TileCatalog.normalizeForRiichi(tile) != normalized) {
                    allSame = false;
                    break;
                }
            }
            if (!allSame || candidates.contains(normalized)) {
                continue;
            }
            if (countMatchingTile(normalized) > 0) {
                candidates.add(normalized);
            }
        }
        return candidates;
    }

    /**
     * 添加一个副露面子。
     *
     * @param meld 面子
     */
    public void addOpenMeld(OpenMeld meld) {
        if (meld != null) {
            openMelds.add(meld);
        }
    }

    /**
     * 执行加杠，保留原碰牌来源方向。
     *
     * @param normalizedTile 归一化牌值
     * @return 若成功执行加杠则返回 true
     */
    public boolean performAddedKan(int normalizedTile) {
        absorbDrawnTileIntoConcealed();

        int meldIndex = -1;
        OpenMeld targetMeld = null;
        for (int i = 0; i < openMelds.size(); i++) {
            OpenMeld meld = openMelds.get(i);
            if (!"碰".equals(meld.getDisplaySuffix()) || meld.getTiles().size() != 3) {
                continue;
            }
            boolean allSame = true;
            for (int tile : meld.getTiles()) {
                if (TileCatalog.normalizeForRiichi(tile) != normalizedTile) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) {
                meldIndex = i;
                targetMeld = meld;
                break;
            }
        }

        if (meldIndex < 0 || targetMeld == null) {
            return false;
        }

        Integer addedTile = removeOneMatchingConcealedTile(normalizedTile);
        if (addedTile == null) {
            return false;
        }

        List<Integer> meldTiles = new ArrayList<>(targetMeld.getTiles());
        meldTiles.add(addedTile);
        meldTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));

        TableSide sourceSide = targetMeld.getSourceSide();
        String suffix = sourceSide == null ? "加杠" : "加杠@" + sourceSide.name();
        openMelds.set(meldIndex, new OpenMeld(meldTiles, suffix));
        pendingDiscardAfterCall = false;
        return true;
    }

    /**
     * 执行暗杠。
     *
     * @param normalizedTile 归一化牌值
     * @param operator 牌操作器
     * @return 若成功执行则返回 true
     */
    public boolean performConcealedKan(int normalizedTile, TileOperator operator) {
        absorbDrawnTileIntoConcealed();
        if (countMatchingTileInConcealed(normalizedTile) < 4) {
            return false;
        }
        operator.performAnGang(concealedTiles, null, normalizedTile, openMelds);
        pendingDiscardAfterCall = false;
        return true;
    }

    /**
     * 从闭手中移除指定归一化牌值集合，用于吃碰杠。
     *
     * @param normalizedTiles 需要移除的归一化牌值
     * @return 实际移除的原始牌值
     */
    public List<Integer> extractMatchingTiles(List<Integer> normalizedTiles) {
        List<Integer> extracted = new ArrayList<>();
        if (normalizedTiles == null) {
            return extracted;
        }

        for (int normalizedTile : normalizedTiles) {
            int matchIndex = -1;
            for (int i = 0; i < concealedTiles.size(); i++) {
                if (TileCatalog.normalizeForRiichi(concealedTiles.get(i)) == normalizedTile) {
                    matchIndex = i;
                    break;
                }
            }
            if (matchIndex < 0) {
                for (int tile : extracted) {
                    concealedTiles.add(tile);
                }
                concealedTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
                return List.of();
            }
            extracted.add(concealedTiles.remove(matchIndex));
        }
        concealedTiles.sort((a, b) -> Integer.compare(TileCatalog.getSortKey(a), TileCatalog.getSortKey(b)));
        return extracted;
    }

    /**
     * 将当前座位设为鸣牌后待弃牌状态。
     */
    public void beginDiscardAfterCall() {
        pendingDiscardAfterCall = true;
        drawnTile = null;
    }

    public void setRestrictedDiscardTilesAfterCall(List<Integer> normalizedTiles) {
        restrictedDiscardTilesAfterCall.clear();
        if (normalizedTiles == null) {
            return;
        }
        for (Integer normalizedTile : normalizedTiles) {
            if (normalizedTile != null) {
                restrictedDiscardTilesAfterCall.add(normalizedTile);
            }
        }
    }

    public boolean isRestrictedDiscardTileAfterCall(int tile) {
        return restrictedDiscardTilesAfterCall.contains(TileCatalog.normalizeForRiichi(tile));
    }

    public boolean canDebugAddOpenMeld(int tileCount) {
        if (openMelds.size() >= 4) {
            return false;
        }
        return getConcealedTileDisplayCount() >= Math.max(0, tileCount);
    }

    private void consumeTilesForOpenMeld(int tileCount) {
        int remaining = Math.max(0, tileCount);
        while (remaining > 0 && !concealedTiles.isEmpty()) {
            concealedTiles.remove(concealedTiles.size() - 1);
            remaining--;
        }
        if (remaining > 0 && drawnTile != null) {
            drawnTile = null;
        }
    }

    /**
     * 判断刚刚这次出牌是否触发伪立直。
     *
     * @return 若本次出牌触发立直则返回 true
     */
    public boolean didJustDeclareRiichi() {
        return riichiDeclared && riichiTileIndex == riverTiles.size() - 1;
    }

    /**
     * 向牌河追加一张牌，并在计划巡目触发伪立直。
     *
     * @param tile 牌值
     */
    private void appendRiverTile(int tile) {
        riverTiles.add(tile);
        discardedTiles.add(tile);
        if (!riichiDeclared && pseudoRiichiArmed) {
            riichiDeclared = true;
            riichiTileIndex = riverTiles.size() - 1;
            pendingRiichiStickReveal = true;
        }
        pseudoRiichiArmed = false;
    }

    private int countMatchingTile(int normalizedTile) {
        int count = countMatchingTileInConcealed(normalizedTile);
        if (drawnTile != null && TileCatalog.normalizeForRiichi(drawnTile) == normalizedTile) {
            count++;
        }
        return count;
    }

    private int countMatchingTileInConcealed(int normalizedTile) {
        int count = 0;
        for (int tile : concealedTiles) {
            if (TileCatalog.normalizeForRiichi(tile) == normalizedTile) {
                count++;
            }
        }
        return count;
    }

    private Integer removeOneMatchingConcealedTile(int normalizedTile) {
        for (int i = 0; i < concealedTiles.size(); i++) {
            if (TileCatalog.normalizeForRiichi(concealedTiles.get(i)) == normalizedTile) {
                return concealedTiles.remove(i);
            }
        }
        return null;
    }
}
