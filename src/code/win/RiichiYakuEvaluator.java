package win;

import config.*;
import debug.*;
import gui.*;
import model.*;
import tile.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 负责当前单人立直流程下的基础役种与宝牌结算判定。
 */
public class RiichiYakuEvaluator {
    private static final int[] ALL_TILES = TileCatalog.getBaseHuTiles();
    private static final int[] GREEN_TILES = {22, 23, 24, 26, 28, 36};
    private static final int[] DRAGON_TILES = {35, 36, 37};
    private static final int[] WIND_TILES = {31, 32, 33, 34};
    private static final int YAKUMAN_HAN = 13;
    private static final int DOUBLE_YAKUMAN_HAN = 26;
    private static final int[] RED_TILES = {21, 25, 27, 29, 37};

    /**
     * 对当前和牌牌组进行基础结算。
     *
     * @param hand 闭手牌
     * @param winningTile 和张
     * @param openMelds 副露列表
     * @param wall 当前牌墙
     * @param riichiDeclared 是否已立直
     * @param doubleRiichi 是否为双立直
     * @param ippatsu 是否满足一发
     * @param tsumo 是否为自摸
     * @param uraDoraVisible 是否显示里宝牌
     * @param rinshanWin 是否为岭上开花
     * @param haiteiWin 是否为海底摸月
     * @return 结算结果
     */
    public RiichiSettlementResult evaluate(
            List<Integer> hand,
            Integer winningTile,
            List<OpenMeld> openMelds,
            Wall wall,
            boolean riichiDeclared,
            boolean doubleRiichi,
            boolean ippatsu,
            boolean tsumo,
            boolean uraDoraVisible,
            boolean rinshanWin,
            boolean haiteiWin,
            boolean dealer,
            boolean firstTurnSelfDrawWin,
            Wind seatWind,
            Wind prevailingWind
    ) {
        RiichiSettlementResult result = new RiichiSettlementResult();
        if (winningTile == null) {
            return result;
        }

        List<Integer> closedTiles = new ArrayList<>(hand);
        closedTiles.add(winningTile);
        List<Integer> totalTiles = collectAllTiles(hand, winningTile, openMelds);
        boolean menzen = isMenzen(openMelds);
        int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);

        PatternEvaluation evaluation = evaluateBestPattern(
                hand,
                closedTiles,
                totalTiles,
                openMelds,
                menzen,
                normalizedWinningTile,
                riichiDeclared,
                doubleRiichi,
                ippatsu,
                tsumo,
                rinshanWin,
                haiteiWin,
                dealer,
                firstTurnSelfDrawWin,
                seatWind,
                prevailingWind
        );
        Set<RiichiYaku> detectedYakus = evaluation.detectedYakus;
        Set<RiichiYaku> doubleYakumanYakus = evaluation.doubleYakumanYakus;

        List<ScoringItem> items = new ArrayList<>();
        int totalHan = 0;
        boolean hasYakuman = detectedYakus.stream().anyMatch(RiichiYaku::isYakuman);

        for (RiichiYaku yaku : RiichiYaku.values()) {
            if (!detectedYakus.contains(yaku)) {
                continue;
            }
            if (hasYakuman && !yaku.isYakuman()) {
                continue;
            }
            int han = yaku.isYakuman()
                    ? (doubleYakumanYakus.contains(yaku) ? DOUBLE_YAKUMAN_HAN : YAKUMAN_HAN)
                    : (menzen ? yaku.getClosedHan() : yaku.getOpenHan());
            if (han <= 0 && !yaku.isYakuman()) {
                continue;
            }
            String displayName = resolveDisplayName(yaku, doubleYakumanYakus);
            items.add(new ScoringItem(displayName, han, yaku.isYakuman()));
            totalHan += han;
        }

        ensureFirstTurnBlessingItem(items, dealer, firstTurnSelfDrawWin);
        totalHan = recalculateTotalHan(items);

        if (!hasYakuman) {
            int doraCount = countBonusTiles(totalTiles, wall.getVisibleDoraIndicators());
            int uraDoraCount = uraDoraVisible ? countBonusTiles(totalTiles, wall.getVisibleUraIndicators()) : 0;
            int akaDoraCount = countRedFives(totalTiles);

            if (doraCount > 0) {
                items.add(new ScoringItem("宝牌", doraCount, false));
                totalHan += doraCount;
            }
            if (akaDoraCount > 0) {
                items.add(new ScoringItem("赤宝牌", akaDoraCount, false));
                totalHan += akaDoraCount;
            }
            if (uraDoraCount > 0) {
                items.add(new ScoringItem("里宝牌", uraDoraCount, false));
                totalHan += uraDoraCount;
            }
        }

        result.setScoringItems(items);
        result.setHan(totalHan);
        result.setFu(evaluation.totalFu);
        PointResult pointResult = calculatePoints(totalHan, evaluation.totalFu, items, dealer, tsumo);
        result.setPoints(pointResult.totalPoints);
        result.setPointDisplay(pointResult.displayText);
        return result;
    }

    /**
     * 按高点法在所有可行拆解中选择收益最高的一种。
     *
     * @return 最优拆解的役种判定结果
     */
    private PatternEvaluation evaluateBestPattern(
            List<Integer> hand,
            List<Integer> closedTiles,
            List<Integer> totalTiles,
            List<OpenMeld> openMelds,
            boolean menzen,
            int normalizedWinningTile,
            boolean riichiDeclared,
            boolean doubleRiichi,
            boolean ippatsu,
            boolean tsumo,
            boolean rinshanWin,
            boolean haiteiWin,
            boolean dealer,
            boolean firstTurnSelfDrawWin,
            Wind seatWind,
            Wind prevailingWind
    ) {
        int[] counts = buildCounts(closedTiles);
        PatternEvaluation baseEvaluation = createBaseEvaluation(
                totalTiles, menzen, hand, normalizedWinningTile, closedTiles,
                riichiDeclared, doubleRiichi, ippatsu, tsumo, rinshanWin, haiteiWin, dealer, firstTurnSelfDrawWin
        );

        if (isKokushi(counts)) {
            baseEvaluation.detectedYakus.add(RiichiYaku.KOKUSHI_MUSOU);
            baseEvaluation.suppressedYakus.add(RiichiYaku.HONROUTOU);
            if (isKokushiThirteenWait(hand, normalizedWinningTile) || firstTurnSelfDrawWin) {
                baseEvaluation.doubleYakumanYakus.add(RiichiYaku.KOKUSHI_MUSOU);
            }
            baseEvaluation.pattern = HandPattern.kokushi();
            finalizeEvaluation(baseEvaluation, menzen, tsumo, normalizedWinningTile, seatWind, prevailingWind);
            return baseEvaluation;
        }

        PatternEvaluation best = null;
        if (isChiitoitsu(counts)) {
            PatternEvaluation chiitoitsuEvaluation = createBaseEvaluation(
                    totalTiles, menzen, hand, normalizedWinningTile, closedTiles,
                    riichiDeclared, doubleRiichi, ippatsu, tsumo, rinshanWin, haiteiWin, dealer, firstTurnSelfDrawWin
            );
            chiitoitsuEvaluation.pattern = HandPattern.chiitoitsu();
            chiitoitsuEvaluation.detectedYakus.add(RiichiYaku.CHIITOITSU);
            finalizeEvaluation(chiitoitsuEvaluation, menzen, tsumo, normalizedWinningTile, seatWind, prevailingWind);
            best = chiitoitsuEvaluation;
        }

        List<HandPattern> patterns = findAllStandardPatterns(counts, openMelds);
        if (patterns.isEmpty()) {
            if (best != null) {
                return best;
            }
            finalizeEvaluation(baseEvaluation, menzen, tsumo, normalizedWinningTile, seatWind, prevailingWind);
            return baseEvaluation;
        }

        for (HandPattern pattern : patterns) {
            PatternEvaluation current = createBaseEvaluation(
                    totalTiles, menzen, hand, normalizedWinningTile, closedTiles,
                    riichiDeclared, doubleRiichi, ippatsu, tsumo, rinshanWin, haiteiWin, dealer, firstTurnSelfDrawWin
            );
            applyPatternYakus(current, pattern, menzen, normalizedWinningTile, tsumo, seatWind, prevailingWind);
            finalizeEvaluation(current, menzen, tsumo, normalizedWinningTile, seatWind, prevailingWind);
            if (best == null || current.totalHan > best.totalHan
                    || (current.totalHan == best.totalHan && current.totalFu > best.totalFu)
                    || (current.totalHan == best.totalHan && current.totalFu == best.totalFu
                    && current.detectedYakus.size() > best.detectedYakus.size())) {
                best = current;
            }
        }
        return best;
    }

    /**
     * 创建与拆解无关的基础役种状态。
     */
    private PatternEvaluation createBaseEvaluation(
            List<Integer> totalTiles,
            boolean menzen,
            List<Integer> hand,
            int normalizedWinningTile,
            List<Integer> closedTiles,
            boolean riichiDeclared,
            boolean doubleRiichi,
            boolean ippatsu,
            boolean tsumo,
            boolean rinshanWin,
            boolean haiteiWin,
            boolean dealer,
            boolean firstTurnSelfDrawWin
    ) {
        PatternEvaluation evaluation = new PatternEvaluation();
        if (doubleRiichi) {
            evaluation.detectedYakus.add(RiichiYaku.DOUBLE_RIICHI);
        } else if (riichiDeclared) {
            evaluation.detectedYakus.add(RiichiYaku.RIICHI);
        }
        if (ippatsu) {
            evaluation.detectedYakus.add(RiichiYaku.IPPATSU);
        }
        if (tsumo && menzen && !firstTurnSelfDrawWin) {
            evaluation.detectedYakus.add(RiichiYaku.MENZEN_TSUMO);
        }
        if (rinshanWin) {
            evaluation.detectedYakus.add(RiichiYaku.RINSHAN_KAIHOU);
        }
        if (haiteiWin) {
            evaluation.detectedYakus.add(RiichiYaku.HAITEI);
        }
        if (firstTurnSelfDrawWin) {
            evaluation.detectedYakus.add(dealer ? RiichiYaku.TENHOU : RiichiYaku.CHIIHOU);
        }
        if (isTanyao(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.TANYAO);
        }
        if (isHonitsu(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.HONITSU);
        }
        if (isChinitsu(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.CHINITSU);
            evaluation.suppressedYakus.add(RiichiYaku.HONITSU);
        }
        if (isTsuuiisou(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.TSUUIISOU);
            evaluation.suppressedYakus.add(RiichiYaku.HONROUTOU);
        }
        if (isRyuuiisou(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.RYUUIISOU);
        }
        if (isChinroutou(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.CHINROUTOU);
            evaluation.suppressedYakus.add(RiichiYaku.HONROUTOU);
        }
        if (isHonroutou(totalTiles) && !isKokushiLike(totalTiles)) {
            evaluation.detectedYakus.add(RiichiYaku.HONROUTOU);
        }
        if (isChuurenPoutou(closedTiles, menzen)) {
            evaluation.detectedYakus.add(RiichiYaku.CHUUREN_POUTOU);
            if (isJunseiChuurenWait(hand, normalizedWinningTile, menzen) || firstTurnSelfDrawWin) {
                evaluation.doubleYakumanYakus.add(RiichiYaku.CHUUREN_POUTOU);
            }
        }
        return evaluation;
    }

    /**
     * 应用某一种普通形拆解对应的役种。
     */
    private void applyPatternYakus(
            PatternEvaluation evaluation,
            HandPattern pattern,
            boolean menzen,
            int normalizedWinningTile,
            boolean tsumo,
            Wind seatWind,
            Wind prevailingWind
    ) {
        evaluation.pattern = pattern;
        if (isPinfu(pattern, menzen, normalizedWinningTile)) {
            evaluation.detectedYakus.add(RiichiYaku.PINFU);
        }
        int identicalSequenceGroups = pattern.getIdenticalSequenceGroupCount();
        if (menzen && identicalSequenceGroups >= 1) {
            evaluation.detectedYakus.add(RiichiYaku.IIPEIKOU);
        }
        if (menzen && identicalSequenceGroups >= 2) {
            evaluation.detectedYakus.add(RiichiYaku.RYANPEIKOU);
            evaluation.suppressedYakus.add(RiichiYaku.IIPEIKOU);
        }
        if (hasSanshokuDoujun(pattern)) {
            evaluation.detectedYakus.add(RiichiYaku.SANSHOKU_DOUJUN);
        }
        if (hasIttsuu(pattern)) {
            evaluation.detectedYakus.add(RiichiYaku.ITTSUU);
        }
        if (hasSanshokuDoukou(pattern)) {
            evaluation.detectedYakus.add(RiichiYaku.SANSHOKU_DOUKOU);
        }
        if (isJunchan(pattern)) {
            evaluation.detectedYakus.add(RiichiYaku.JUNCHAN);
            evaluation.suppressedYakus.add(RiichiYaku.CHANTA);
        } else if (isChanta(pattern)) {
            evaluation.detectedYakus.add(RiichiYaku.CHANTA);
        }
        if (pattern.isAllTriplets()) {
            evaluation.detectedYakus.add(RiichiYaku.TOITOI);
        }
        int concealedTripletCount = pattern.getConcealedTripletCount(normalizedWinningTile, tsumo);
        if (concealedTripletCount >= 3) {
            evaluation.detectedYakus.add(RiichiYaku.SANANKOU);
        }
        if (concealedTripletCount >= 4) {
            evaluation.detectedYakus.add(RiichiYaku.SUUANKOU);
            if (pattern.getPairTile() == normalizedWinningTile
                    || evaluation.detectedYakus.contains(RiichiYaku.TENHOU)
                    || evaluation.detectedYakus.contains(RiichiYaku.CHIIHOU)) {
                evaluation.doubleYakumanYakus.add(RiichiYaku.SUUANKOU);
            }
        }
        if (pattern.getKanCount() >= 3) {
            evaluation.detectedYakus.add(RiichiYaku.SANKANTSU);
        }
        if (pattern.getKanCount() >= 4) {
            evaluation.detectedYakus.add(RiichiYaku.SUUKANTSU);
        }

        int dragonTripletCount = pattern.countTripletsOf(DRAGON_TILES);
        int windTripletCount = pattern.countTripletsOf(WIND_TILES);
        if (pattern.hasTripletOf(35)) {
            evaluation.detectedYakus.add(RiichiYaku.YAKUHAI_HAKU);
        }
        if (pattern.hasTripletOf(36)) {
            evaluation.detectedYakus.add(RiichiYaku.YAKUHAI_HATSU);
        }
        if (pattern.hasTripletOf(37)) {
            evaluation.detectedYakus.add(RiichiYaku.YAKUHAI_CHUN);
        }
        if (pattern.hasTripletOf(seatWind.getTile())) {
            evaluation.detectedYakus.add(RiichiYaku.YAKUHAI_SEAT_WIND);
        }
        if (pattern.hasTripletOf(prevailingWind.getTile())) {
            evaluation.detectedYakus.add(RiichiYaku.YAKUHAI_PREVAILING_WIND);
        }
        if (dragonTripletCount == 2 && isDragonTile(pattern.getPairTile())) {
            evaluation.detectedYakus.add(RiichiYaku.SHOUSANGEN);
        }
        if (dragonTripletCount == 3) {
            evaluation.detectedYakus.add(RiichiYaku.DAISANGEN);
            evaluation.suppressedYakus.add(RiichiYaku.SHOUSANGEN);
        }
        if (windTripletCount == 3 && isWindTile(pattern.getPairTile())) {
            evaluation.detectedYakus.add(RiichiYaku.SHOUSUUSHII);
        }
        if (windTripletCount == 4) {
            evaluation.detectedYakus.add(RiichiYaku.DAISUUSHII);
            evaluation.suppressedYakus.add(RiichiYaku.SHOUSUUSHII);
            evaluation.doubleYakumanYakus.add(RiichiYaku.DAISUUSHII);
        }

    }

    /**
     * 收尾处理压制关系并计算总番。
     */
    private void finalizeEvaluation(
            PatternEvaluation evaluation,
            boolean menzen,
            boolean tsumo,
            int winningTile,
            Wind seatWind,
            Wind prevailingWind
    ) {
        suppressFirstTurnYakumanWhenHigherExists(evaluation);
        evaluation.detectedYakus.removeAll(evaluation.suppressedYakus);
        int totalHan = 0;
        boolean hasYakuman = evaluation.detectedYakus.stream().anyMatch(RiichiYaku::isYakuman);
        for (RiichiYaku yaku : evaluation.detectedYakus) {
            if (hasYakuman && !yaku.isYakuman()) {
                continue;
            }
            totalHan += yaku.isYakuman()
                    ? (evaluation.doubleYakumanYakus.contains(yaku) ? DOUBLE_YAKUMAN_HAN : YAKUMAN_HAN)
                    : (menzen ? yaku.getClosedHan() : yaku.getOpenHan());
        }
        evaluation.totalHan = totalHan;
        evaluation.totalFu = calculateFu(evaluation, menzen, tsumo, winningTile, seatWind, prevailingWind);
    }

    /**
     * 第一巡自摸与其他役满复合时，仅在被同系更高解释覆盖时隐藏天和/地和。
     *
     * @param evaluation 待处理的役种结果
     */
    private void suppressFirstTurnYakumanWhenHigherExists(PatternEvaluation evaluation) {
        boolean hasTenhou = evaluation.detectedYakus.contains(RiichiYaku.TENHOU);
        boolean hasChiihou = evaluation.detectedYakus.contains(RiichiYaku.CHIIHOU);
        if (!hasTenhou && !hasChiihou) {
            return;
        }

        boolean upgradedYakumanOverridesFirstTurn = evaluation.doubleYakumanYakus.contains(RiichiYaku.KOKUSHI_MUSOU)
                || evaluation.doubleYakumanYakus.contains(RiichiYaku.SUUANKOU)
                || evaluation.doubleYakumanYakus.contains(RiichiYaku.CHUUREN_POUTOU);

        if (upgradedYakumanOverridesFirstTurn) {
            evaluation.suppressedYakus.add(RiichiYaku.TENHOU);
            evaluation.suppressedYakus.add(RiichiYaku.CHIIHOU);
        }
    }

    /**
     * 计算当前解释方法下的符数。
     *
     * @param evaluation 拆解判定结果
     * @param menzen 是否门清
     * @param tsumo 是否自摸
     * @param winningTile 和张
     * @return 计算后的符数
     */
    private int calculateFu(
            PatternEvaluation evaluation,
            boolean menzen,
            boolean tsumo,
            int winningTile,
            Wind seatWind,
            Wind prevailingWind
    ) {
        boolean hasYakuman = evaluation.detectedYakus.stream().anyMatch(RiichiYaku::isYakuman);
        if (hasYakuman) {
            return 0;
        }
        if (evaluation.detectedYakus.contains(RiichiYaku.CHIITOITSU)) {
            return 25;
        }
        HandPattern pattern = evaluation.pattern;
        if (pattern == null || !pattern.isStandard()) {
            return 0;
        }

        boolean pinfu = evaluation.detectedYakus.contains(RiichiYaku.PINFU);
        if (pinfu && tsumo) {
            return 20;
        }

        int fu = 20;
        if (menzen && !tsumo) {
            fu += 10;
        }
        if (tsumo && !pinfu) {
            fu += 2;
        }
        if (isDragonTile(pattern.getPairTile())) {
            fu += 2;
        }
        if (pattern.getPairTile() == seatWind.getTile()) {
            fu += 2;
        }
        if (pattern.getPairTile() == prevailingWind.getTile()) {
            fu += 2;
        }

        fu += getWaitFu(pattern, winningTile);
        for (MeldGroup meld : pattern.getMelds()) {
            fu += getMeldFu(meld, pattern.getPairTile(), winningTile, tsumo);
        }

        if (fu == 20 && !tsumo) {
            fu = 30;
        }
        return roundUpToTen(fu);
    }

    /**
     * 获取等待形的符数。
     *
     * @param pattern 拆解结果
     * @param winningTile 和张
     * @return 等待形提供的符数
     */
    private int getWaitFu(HandPattern pattern, int winningTile) {
        if (pattern.getPairTile() == winningTile) {
            return 2;
        }
        int maxFu = 0;
        for (MeldGroup meld : pattern.getMelds()) {
            if (meld.kind != MeldKind.SEQUENCE) {
                continue;
            }
            maxFu = Math.max(maxFu, getSequenceWaitFu(meld.baseTile, winningTile));
        }
        return maxFu;
    }

    /**
     * 获取和张补入某一顺子时的等待符数。
     *
     * @param startTile 顺子起点
     * @param winningTile 和张
     * @return 若为边张或坎张则返回 2，否则返回 0
     */
    private int getSequenceWaitFu(int startTile, int winningTile) {
        if (winningTile == startTile + 1) {
            return 2;
        }
        if (winningTile == startTile) {
            return startTile % 10 == 7 ? 2 : 0;
        }
        if (winningTile == startTile + 2) {
            return startTile % 10 == 1 ? 2 : 0;
        }
        return 0;
    }

    /**
     * 获取单个面子的符数。
     *
     * @param meld 面子
     * @return 面子符数
     */
    private int getMeldFu(MeldGroup meld, int pairTile, int winningTile, boolean tsumo) {
        if (meld.kind == MeldKind.SEQUENCE) {
            return 0;
        }

        boolean terminalOrHonor = TileCatalog.isTerminalOrHonor(meld.baseTile);
        boolean effectivelyConcealed = meld.isEffectivelyConcealed(pairTile, winningTile, tsumo);
        if (meld.kind == MeldKind.KAN) {
            if (effectivelyConcealed) {
                return terminalOrHonor ? 32 : 16;
            }
            return terminalOrHonor ? 16 : 8;
        }
        if (effectivelyConcealed) {
            return terminalOrHonor ? 8 : 4;
        }
        return terminalOrHonor ? 4 : 2;
    }

    /**
     * 将符数向上进位到 10 的倍数。
     *
     * @param fu 原始符数
     * @return 进位后的符数
     */
    private int roundUpToTen(int fu) {
        return ((fu + 9) / 10) * 10;
    }

    /**
     * 获取役种在特殊双倍役满情况下的显示名称。
     *
     * @param yaku 役种
     * @param doubleYakumanYakus 双倍役满集合
     * @return 显示名称
     */
    private String resolveDisplayName(RiichiYaku yaku, Set<RiichiYaku> doubleYakumanYakus) {
        if (!doubleYakumanYakus.contains(yaku)) {
            return yaku.getDisplayName();
        }
        return switch (yaku) {
            case KOKUSHI_MUSOU -> "国士无双十三面";
            case SUUANKOU -> "四暗刻单骑";
            case CHUUREN_POUTOU -> "纯正九莲宝灯";
            case DAISUUSHII -> "大四喜";
            default -> yaku.getDisplayName();
        };
    }

    /**
     * 计算当前结算结果的得点。
     *
     * <p>当前仅计算满贯及以上牌型，未满贯手牌暂时返回 0。</p>
     *
     * @param totalHan 总番数
     * @param items 结算项
     * @param dealer 是否为庄家
     * @return 对应得点
     */
    private PointResult calculatePoints(int totalHan, int fu, List<ScoringItem> items, boolean dealer, boolean tsumo) {
        int yakumanMultiplier = 0;
        for (ScoringItem item : items) {
            if (item.isYakuman()) {
                yakumanMultiplier += Math.max(1, item.getYakumanMultiplier());
            }
        }

        if (yakumanMultiplier > 0) {
            return buildLimitPointResult(
                    yakumanMultiplier == 1 ? "役满" : yakumanMultiplier + "倍役满",
                    yakumanMultiplier,
                    dealer,
                    tsumo
            );
        }
        if (totalHan >= 13) {
            return buildLimitPointResult("累计役满", 1, dealer, tsumo);
        }
        if (totalHan >= 11) {
            return buildFixedPointResult(dealer ? 36000 : 24000, dealer, tsumo);
        }
        if (totalHan >= 8) {
            return buildFixedPointResult(dealer ? 24000 : 16000, dealer, tsumo);
        }
        if (totalHan >= 6) {
            return buildFixedPointResult(dealer ? 18000 : 12000, dealer, tsumo);
        }
        if (totalHan >= 5) {
            return buildFixedPointResult(dealer ? 12000 : 8000, dealer, tsumo);
        }
        return calculateBelowManganPoints(totalHan, fu, dealer, tsumo);
    }

    /**
     * 计算满贯以下手牌的得点。
     *
     * @param han 番数
     * @param fu 符数
     * @param dealer 是否为庄家
     * @param tsumo 是否为自摸
     * @return 得点结果
     */
    private PointResult calculateBelowManganPoints(int han, int fu, boolean dealer, boolean tsumo) {
        if (han <= 0 || fu <= 0) {
            return new PointResult(0, "0");
        }

        int basePoints = fu * (1 << (han + 2));
        int cappedRon = dealer ? roundUpToHundred(basePoints * 6) : roundUpToHundred(basePoints * 4);
        int manganRon = dealer ? 12000 : 8000;
        if (cappedRon >= manganRon) {
            return buildFixedPointResult(manganRon, dealer, tsumo);
        }

        if (!tsumo) {
            return new PointResult(cappedRon, String.valueOf(cappedRon));
        }

        if (dealer) {
            int payment = roundUpToHundred(basePoints * 2);
            return new PointResult(payment * 3, payment + " all");
        }

        int childPayment = roundUpToHundred(basePoints);
        int dealerPayment = roundUpToHundred(basePoints * 2);
        return new PointResult(childPayment * 2 + dealerPayment, childPayment + " / " + dealerPayment);
    }

    /**
     * 构造固定上限点数的结果。
     *
     * @param ronPoints 荣和点数
     * @param dealer 是否为庄家
     * @param tsumo 是否为自摸
     * @return 得点结果
     */
    private PointResult buildFixedPointResult(int ronPoints, boolean dealer, boolean tsumo) {
        if (!tsumo) {
            return new PointResult(ronPoints, String.valueOf(ronPoints));
        }

        if (dealer) {
            int payment = ronPoints / 3;
            return new PointResult(ronPoints, payment + " all");
        }

        int childPayment = ronPoints / 4;
        int dealerPayment = ronPoints / 2;
        return new PointResult(ronPoints, childPayment + " / " + dealerPayment);
    }

    /**
     * 构造役满级别的得点结果。
     *
     * @param limitText 上限说明
     * @param yakumanMultiplier 役满倍数
     * @param dealer 是否为庄家
     * @param tsumo 是否为自摸
     * @return 得点结果
     */
    private PointResult buildLimitPointResult(String limitText, int yakumanMultiplier, boolean dealer, boolean tsumo) {
        int ronPoints = (dealer ? 48000 : 32000) * yakumanMultiplier;
        return buildFixedPointResult(ronPoints, dealer, tsumo);
    }

    /**
     * 将点数向上进位到 100 的倍数。
     *
     * @param points 原始点数
     * @return 进位后的点数
     */
    private int roundUpToHundred(int points) {
        return ((points + 99) / 100) * 100;
    }

    /**
     * 确保第一巡自摸和牌时，结算项中包含天和或地和。
     *
     * @param items 当前结算项
     * @param dealer 是否为庄家
     * @param firstTurnSelfDrawWin 是否为第一巡自摸和牌
     */
    private void ensureFirstTurnBlessingItem(List<ScoringItem> items, boolean dealer, boolean firstTurnSelfDrawWin) {
        if (!firstTurnSelfDrawWin) {
            return;
        }

        if (containsScoringItem(items, "天和") || containsScoringItem(items, "地和")) {
            return;
        }

        items.add(new ScoringItem(dealer ? "天和" : "地和", YAKUMAN_HAN, true, 1));
    }

    /**
     * 重新统计结算项的总番数。
     *
     * @param items 结算项列表
     * @return 重新统计后的总番
     */
    private int recalculateTotalHan(List<ScoringItem> items) {
        int totalHan = 0;
        for (ScoringItem item : items) {
            totalHan += item.getHan();
        }
        return totalHan;
    }

    /**
     * 判断结算项中是否已存在指定名称。
     *
     * @param items 结算项列表
     * @param displayName 目标名称
     * @return 若存在则返回 true
     */
    private boolean containsScoringItem(List<ScoringItem> items, String displayName) {
        for (ScoringItem item : items) {
            if (displayName.equals(item.getDisplayName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 分析当前闭手形态。
     *
     * @param closedTiles 闭手加和张
     * @param openMelds 副露列表
     * @return 手牌分析结果
     */
    private HandPattern analyzeHand(List<Integer> closedTiles, List<OpenMeld> openMelds) {
        int[] counts = buildCounts(closedTiles);
        if (isKokushi(counts)) {
            return HandPattern.kokushi();
        }
        if (isChiitoitsu(counts)) {
            return HandPattern.chiitoitsu();
        }
        HandPattern standard = findStandardPattern(counts, openMelds);
        return standard != null ? standard : HandPattern.empty();
    }

    /**
     * 枚举所有普通形拆解。
     *
     * @param counts 闭手计数
     * @param openMelds 副露列表
     * @return 全部普通形拆解结果
     */
    private List<HandPattern> findAllStandardPatterns(int[] counts, List<OpenMeld> openMelds) {
        List<HandPattern> patterns = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (int tile : ALL_TILES) {
            if (counts[tile] < 2) {
                continue;
            }

            counts[tile] -= 2;
            List<MeldGroup> closedMelds = new ArrayList<>();
            collectClosedMeldPatterns(counts, closedMelds, tile, openMelds, patterns, seen);
            counts[tile] += 2;
        }

        return patterns;
    }

    /**
     * 查找一种普通形拆解。
     *
     * @param counts 牌计数
     * @param openMelds 副露列表
     * @return 若存在则返回拆解结果
     */
    private HandPattern findStandardPattern(int[] counts, List<OpenMeld> openMelds) {
        for (int tile : ALL_TILES) {
            if (counts[tile] < 2) {
                continue;
            }

            counts[tile] -= 2;
            List<MeldGroup> closedMelds = new ArrayList<>();
            if (formClosedMelds(counts, closedMelds)) {
                counts[tile] += 2;
                List<MeldGroup> allMelds = new ArrayList<>(closedMelds);
                allMelds.addAll(convertOpenMelds(openMelds));
                return HandPattern.standard(tile, allMelds);
            }
            counts[tile] += 2;
        }
        return null;
    }

    /**
     * 递归收集所有普通形面子拆解。
     */
    private void collectClosedMeldPatterns(
            int[] counts,
            List<MeldGroup> melds,
            int pairTile,
            List<OpenMeld> openMelds,
            List<HandPattern> patterns,
            Set<String> seen
    ) {
        int first = findFirstNonZero(counts);
        if (first == -1) {
            List<MeldGroup> allMelds = new ArrayList<>(melds);
            allMelds.addAll(convertOpenMelds(openMelds));
            HandPattern pattern = HandPattern.standard(pairTile, allMelds);
            String signature = pattern.getSignature();
            if (seen.add(signature)) {
                patterns.add(pattern);
            }
            return;
        }

        if (counts[first] >= 3) {
            counts[first] -= 3;
            melds.add(new MeldGroup(MeldKind.TRIPLET, first, true));
            collectClosedMeldPatterns(counts, melds, pairTile, openMelds, patterns, seen);
            melds.remove(melds.size() - 1);
            counts[first] += 3;
        }

        if (canStartSequence(first, counts)) {
            counts[first]--;
            counts[first + 1]--;
            counts[first + 2]--;
            melds.add(new MeldGroup(MeldKind.SEQUENCE, first, true));
            collectClosedMeldPatterns(counts, melds, pairTile, openMelds, patterns, seen);
            melds.remove(melds.size() - 1);
            counts[first]++;
            counts[first + 1]++;
            counts[first + 2]++;
        }
    }

    /**
     * 递归拆解闭手面子。
     *
     * @param counts 牌计数
     * @param melds 当前已拆解面子
     * @return 若可完全拆解则返回 true
     */
    private boolean formClosedMelds(int[] counts, List<MeldGroup> melds) {
        int first = findFirstNonZero(counts);
        if (first == -1) {
            return true;
        }

        if (counts[first] >= 3) {
            counts[first] -= 3;
            melds.add(new MeldGroup(MeldKind.TRIPLET, first, true));
            if (formClosedMelds(counts, melds)) {
                return true;
            }
            melds.remove(melds.size() - 1);
            counts[first] += 3;
        }

        if (canStartSequence(first, counts)) {
            counts[first]--;
            counts[first + 1]--;
            counts[first + 2]--;
            melds.add(new MeldGroup(MeldKind.SEQUENCE, first, true));
            if (formClosedMelds(counts, melds)) {
                return true;
            }
            melds.remove(melds.size() - 1);
            counts[first]++;
            counts[first + 1]++;
            counts[first + 2]++;
        }

        return false;
    }

    /**
     * 将副露转换为统一面子结构。
     *
     * @param openMelds 副露列表
     * @return 转换后的面子列表
     */
    private List<MeldGroup> convertOpenMelds(List<OpenMeld> openMelds) {
        List<MeldGroup> result = new ArrayList<>();
        for (OpenMeld meld : openMelds) {
            List<Integer> normalized = new ArrayList<>();
            for (int tile : meld.getTiles()) {
                normalized.add(TileCatalog.normalizeForRiichi(tile));
            }
            normalized.sort(Integer::compareTo);

            MeldKind kind;
            if (normalized.size() == 4) {
                kind = MeldKind.KAN;
            } else if (normalized.size() == 3
                    && TileCatalog.isSuitTile(normalized.get(0))
                    && normalized.get(0) + 1 == normalized.get(1)
                    && normalized.get(1) + 1 == normalized.get(2)) {
                kind = MeldKind.SEQUENCE;
            } else {
                kind = MeldKind.TRIPLET;
            }
            result.add(new MeldGroup(kind, normalized.get(0), meld.isConcealedKan()));
        }
        return result;
    }

    /**
     * 统计总牌列表。
     *
     * @param hand 闭手
     * @param winningTile 和张
     * @param openMelds 副露列表
     * @return 包含全部牌的列表
     */
    private List<Integer> collectAllTiles(List<Integer> hand, Integer winningTile, List<OpenMeld> openMelds) {
        List<Integer> total = new ArrayList<>(hand);
        total.add(winningTile);
        for (OpenMeld meld : openMelds) {
            total.addAll(meld.getTiles());
        }
        return total;
    }

    /**
     * 判断是否为门清。
     *
     * @param openMelds 副露列表
     * @return 若仍视为门清则返回 true
     */
    private boolean isMenzen(List<OpenMeld> openMelds) {
        for (OpenMeld meld : openMelds) {
            if (!meld.isConcealedKan()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为断幺九。
     *
     * @param tiles 总牌列表
     * @return 若为断幺九则返回 true
     */
    private boolean isTanyao(List<Integer> tiles) {
        for (int tile : tiles) {
            if (TileCatalog.isTerminalOrHonor(tile)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为混一色。
     *
     * @param tiles 总牌列表
     * @return 若为混一色则返回 true
     */
    private boolean isHonitsu(List<Integer> tiles) {
        Set<Integer> suits = new HashSet<>();
        boolean hasHonor = false;
        for (int tile : tiles) {
            int normalized = TileCatalog.normalizeForRiichi(tile);
            if (normalized >= 31) {
                hasHonor = true;
            } else {
                suits.add(normalized / 10);
            }
        }
        return suits.size() == 1 && hasHonor;
    }

    /**
     * 判断是否为清一色。
     *
     * @param tiles 总牌列表
     * @return 若为清一色则返回 true
     */
    private boolean isChinitsu(List<Integer> tiles) {
        Set<Integer> suits = new HashSet<>();
        for (int tile : tiles) {
            int normalized = TileCatalog.normalizeForRiichi(tile);
            if (normalized >= 31) {
                return false;
            }
            suits.add(normalized / 10);
        }
        return suits.size() == 1;
    }

    /**
     * 判断是否为字一色。
     *
     * @param tiles 总牌列表
     * @return 若为字一色则返回 true
     */
    private boolean isTsuuiisou(List<Integer> tiles) {
        for (int tile : tiles) {
            if (TileCatalog.normalizeForRiichi(tile) < 31) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为绿一色。
     *
     * @param tiles 总牌列表
     * @return 若为绿一色则返回 true
     */
    private boolean isRyuuiisou(List<Integer> tiles) {
        for (int tile : tiles) {
            if (!contains(GREEN_TILES, TileCatalog.normalizeForRiichi(tile))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为清老头。
     *
     * @param tiles 总牌列表
     * @return 若为清老头则返回 true
     */
    private boolean isChinroutou(List<Integer> tiles) {
        for (int tile : tiles) {
            int normalized = TileCatalog.normalizeForRiichi(tile);
            if (normalized >= 31) {
                return false;
            }
            int rank = normalized % 10;
            if (rank != 1 && rank != 9) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为混老头。
     *
     * @param tiles 总牌列表
     * @return 若为混老头则返回 true
     */
    private boolean isHonroutou(List<Integer> tiles) {
        for (int tile : tiles) {
            if (!TileCatalog.isTerminalOrHonor(tile)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为国士类牌型，用于避免叠加混老头。
     *
     * @param tiles 总牌列表
     * @return 若牌组由 13 种幺九相关牌构成则返回 true
     */
    private boolean isKokushiLike(List<Integer> tiles) {
        Set<Integer> distinct = new HashSet<>();
        for (int tile : tiles) {
            int normalized = TileCatalog.normalizeForRiichi(tile);
            if (!TileCatalog.isTerminalOrHonor(normalized)) {
                return false;
            }
            distinct.add(normalized);
        }
        return distinct.size() >= 13;
    }

    /**
     * 判断是否为平和。
     *
     * @param pattern 拆解结果
     * @param menzen 是否门清
     * @param winningTile 和张
     * @return 若为平和则返回 true
     */
    private boolean isPinfu(HandPattern pattern, boolean menzen, int winningTile) {
        if (!menzen || !pattern.isAllSequences()) {
            return false;
        }
        if (!TileCatalog.isSuitTile(pattern.getPairTile())) {
            return false;
        }
        return pattern.hasRyanmenWaitFor(winningTile);
    }

    /**
     * 判断是否为三色同顺。
     *
     * @param pattern 拆解结果
     * @return 若为三色同顺则返回 true
     */
    private boolean hasSanshokuDoujun(HandPattern pattern) {
        for (int rank = 1; rank <= 7; rank++) {
            if (pattern.hasSequenceStart(rank) && pattern.hasSequenceStart(10 + rank) && pattern.hasSequenceStart(20 + rank)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为一气通贯。
     *
     * @param pattern 拆解结果
     * @return 若为一气通贯则返回 true
     */
    private boolean hasIttsuu(HandPattern pattern) {
        int[] bases = {0, 10, 20};
        for (int base : bases) {
            if (pattern.hasSequenceStart(base + 1) && pattern.hasSequenceStart(base + 4) && pattern.hasSequenceStart(base + 7)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为三色同刻。
     *
     * @param pattern 拆解结果
     * @return 若为三色同刻则返回 true
     */
    private boolean hasSanshokuDoukou(HandPattern pattern) {
        for (int rank = 1; rank <= 9; rank++) {
            if (pattern.hasTripletOf(rank) && pattern.hasTripletOf(10 + rank) && pattern.hasTripletOf(20 + rank)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为混全带幺九。
     *
     * @param pattern 拆解结果
     * @return 若为混全带幺九则返回 true
     */
    private boolean isChanta(HandPattern pattern) {
        if (!pattern.isStandard()) {
            return false;
        }
        if (!containsTerminalOrHonor(pattern.getPairTile())) {
            return false;
        }
        for (MeldGroup meld : pattern.getMelds()) {
            if (!meldContainsTerminalOrHonor(meld)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为纯全带幺九。
     *
     * @param pattern 拆解结果
     * @return 若为纯全带幺九则返回 true
     */
    private boolean isJunchan(HandPattern pattern) {
        if (!pattern.isStandard() || !TileCatalog.isSuitTile(pattern.getPairTile()) || !isTerminal(pattern.getPairTile())) {
            return false;
        }
        for (MeldGroup meld : pattern.getMelds()) {
            if (!meldContainsPureTerminal(meld)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为九莲宝灯。
     *
     * @param closedTiles 闭手牌
     * @param menzen 是否门清
     * @return 若为九莲宝灯则返回 true
     */
    private boolean isChuurenPoutou(List<Integer> closedTiles, boolean menzen) {
        return menzen && isChuurenShape(buildCounts(closedTiles));
    }

    /**
     * 判断是否为纯正九莲宝灯。
     *
     * @param closedTiles 闭手牌
     * @param winningTile 和张
     * @return 若为纯正九莲宝灯则返回 true
     */
    private boolean isJunseiChuuren(List<Integer> closedTiles, int winningTile) {
        int[] counts = buildCounts(closedTiles);
        int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);
        counts[normalizedWinningTile]--;
        return isChuurenShape(counts);
    }

    /**
     * 判断和牌前的 13 张闭手是否为纯正九莲宝灯的基础形。
     *
     * @param hand 和牌前闭手 13 张
     * @param winningTile 和张
     * @param menzen 是否门清
     * @return 若为纯正九莲宝灯则返回 true
     */
    private boolean isJunseiChuurenWait(List<Integer> hand, int winningTile, boolean menzen) {
        if (!menzen || hand.size() != 13) {
            return false;
        }

        int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);
        if (!TileCatalog.isSuitTile(normalizedWinningTile)) {
            return false;
        }

        int[] counts = buildCounts(hand);
        int suitBase = (normalizedWinningTile / 10) * 10;
        int[] required = {0, 3, 1, 1, 1, 1, 1, 1, 1, 3};

        for (int tile : ALL_TILES) {
            if (counts[tile] == 0) {
                continue;
            }
            if (!TileCatalog.isSuitTile(tile) || (tile / 10) * 10 != suitBase) {
                return false;
            }
        }

        for (int rank = 1; rank <= 9; rank++) {
            int tile = suitBase + rank;
            if (counts[tile] != required[rank]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断计数是否满足九莲基础形。
     *
     * @param counts 计数数组
     * @return 若满足则返回 true
     */
    private boolean isChuurenShape(int[] counts) {
        int suitBase = -1;
        for (int tile : ALL_TILES) {
            if (counts[tile] == 0) {
                continue;
            }
            if (!TileCatalog.isSuitTile(tile)) {
                return false;
            }
            int currentSuitBase = (tile / 10) * 10;
            if (suitBase == -1) {
                suitBase = currentSuitBase;
            } else if (suitBase != currentSuitBase) {
                return false;
            }
        }
        if (suitBase == -1) {
            return false;
        }

        int[] required = {0, 3, 1, 1, 1, 1, 1, 1, 1, 3};
        boolean extraUsed = false;
        for (int rank = 1; rank <= 9; rank++) {
            int tile = suitBase + rank;
            int needed = required[rank];
            if (counts[tile] < needed) {
                return false;
            }
            int extra = counts[tile] - needed;
            if (extra > 1) {
                return false;
            }
            if (extra == 1) {
                if (extraUsed) {
                    return false;
                }
                extraUsed = true;
            }
        }
        return extraUsed;
    }

    /**
     * 判断是否为国士十三面。
     *
     * @param hand 闭手 13 张
     * @param winningTile 和张
     * @return 若为十三面待则返回 true
     */
    private boolean isKokushiThirteenWait(List<Integer> hand, int winningTile) {
        int[] counts = buildCounts(hand);
        int normalizedWinningTile = TileCatalog.normalizeForRiichi(winningTile);
        int[] kokushiTiles = {1, 9, 11, 19, 21, 29, 31, 32, 33, 34, 35, 36, 37};
        if (!contains(kokushiTiles, normalizedWinningTile)) {
            return false;
        }
        for (int tile : kokushiTiles) {
            if (counts[tile] != 1) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断某张牌是否含幺九或字牌性质。
     *
     * @param tile 牌值
     * @return 若满足则返回 true
     */
    private boolean containsTerminalOrHonor(int tile) {
        return TileCatalog.isTerminalOrHonor(tile);
    }

    /**
     * 判断某张牌是否为数牌幺九。
     *
     * @param tile 牌值
     * @return 若为数牌幺九则返回 true
     */
    private boolean isTerminal(int tile) {
        int rank = tile % 10;
        return TileCatalog.isSuitTile(tile) && (rank == 1 || rank == 9);
    }

    /**
     * 判断一个面子是否包含幺九或字牌。
     *
     * @param meld 面子
     * @return 若满足则返回 true
     */
    private boolean meldContainsTerminalOrHonor(MeldGroup meld) {
        if (meld.kind == MeldKind.SEQUENCE) {
            int rank = meld.baseTile % 10;
            return rank == 1 || rank == 7;
        }
        return containsTerminalOrHonor(meld.baseTile);
    }

    /**
     * 判断一个面子是否只通过数牌幺九满足纯全条件。
     *
     * @param meld 面子
     * @return 若满足则返回 true
     */
    private boolean meldContainsPureTerminal(MeldGroup meld) {
        if (meld.kind == MeldKind.SEQUENCE) {
            int rank = meld.baseTile % 10;
            return rank == 1 || rank == 7;
        }
        return isTerminal(meld.baseTile);
    }

    /**
     * 统计宝牌番数。
     *
     * @param tiles 总牌列表
     * @param indicators 指示牌列表
     * @return 命中的宝牌张数
     */
    private int countBonusTiles(List<Integer> tiles, List<Integer> indicators) {
        int count = 0;
        for (int tile : tiles) {
            int normalizedTile = TileCatalog.normalizeForRiichi(tile);
            for (int indicator : indicators) {
                if (TileCatalog.getDoraFromIndicator(indicator) == normalizedTile) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * 统计赤宝牌数量。
     *
     * @param tiles 总牌列表
     * @return 赤宝牌张数
     */
    private int countRedFives(List<Integer> tiles) {
        int count = 0;
        for (int tile : tiles) {
            if (TileCatalog.isRedFive(tile)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 判断计数是否满足七对子。
     *
     * @param counts 牌计数
     * @return 若满足则返回 true
     */
    private boolean isChiitoitsu(int[] counts) {
        int pairCount = 0;
        for (int tile : ALL_TILES) {
            if (counts[tile] == 2) {
                pairCount++;
            } else if (counts[tile] != 0) {
                return false;
            }
        }
        return pairCount == 7;
    }

    /**
     * 判断计数是否满足国士无双。
     *
     * @param counts 牌计数
     * @return 若满足则返回 true
     */
    private boolean isKokushi(int[] counts) {
        int[] kokushiTiles = {1, 9, 11, 19, 21, 29, 31, 32, 33, 34, 35, 36, 37};
        int pairCount = 0;
        for (int tile : kokushiTiles) {
            if (counts[tile] == 0) {
                return false;
            }
            if (counts[tile] == 2) {
                pairCount++;
            } else if (counts[tile] > 2) {
                return false;
            }
        }
        for (int tile : ALL_TILES) {
            if (!contains(kokushiTiles, tile) && counts[tile] > 0) {
                return false;
            }
        }
        return pairCount == 1;
    }

    /**
     * 构造归一化计数数组。
     *
     * @param tiles 牌列表
     * @return 计数数组
     */
    private int[] buildCounts(List<Integer> tiles) {
        int[] counts = new int[38];
        for (int tile : tiles) {
            counts[TileCatalog.normalizeForRiichi(tile)]++;
        }
        return counts;
    }

    /**
     * 找到第一张仍有剩余的牌。
     *
     * @param counts 牌计数
     * @return 第一张牌值；若无则返回 -1
     */
    private int findFirstNonZero(int[] counts) {
        for (int tile : ALL_TILES) {
            if (counts[tile] > 0) {
                return tile;
            }
        }
        return -1;
    }

    /**
     * 判断某张牌能否作为顺子起点。
     *
     * @param tile 待判断牌值
     * @param counts 牌计数
     * @return 若可作为顺子起点则返回 true
     */
    private boolean canStartSequence(int tile, int[] counts) {
        if (!TileCatalog.isSuitTile(tile)) {
            return false;
        }
        int rank = tile % 10;
        return rank <= 7 && counts[tile + 1] > 0 && counts[tile + 2] > 0;
    }

    /**
     * 判断是否包含某个元素。
     *
     * @param values 数组
     * @param target 目标值
     * @return 若包含则返回 true
     */
    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为三元牌。
     *
     * @param tile 牌值
     * @return 若为三元牌则返回 true
     */
    private boolean isDragonTile(int tile) {
        return tile >= 35 && tile <= 37;
    }

    /**
     * 判断是否为风牌。
     *
     * @param tile 牌值
     * @return 若为风牌则返回 true
     */
    private boolean isWindTile(int tile) {
        return tile >= 31 && tile <= 34;
    }

    /**
     * 面子类型。
     */
    private enum MeldKind {
        SEQUENCE,
        TRIPLET,
        KAN
    }

    /**
     * 表示一个面子。
     */
    private static class MeldGroup {
        private final MeldKind kind;
        private final int baseTile;
        private final boolean concealed;

        MeldGroup(MeldKind kind, int baseTile, boolean concealed) {
            this.kind = kind;
            this.baseTile = baseTile;
            this.concealed = concealed;
        }

        String getSignaturePart() {
            return kind + ":" + baseTile + ":" + concealed;
        }

        boolean isEffectivelyConcealed(int pairTile, int winningTile, boolean tsumo) {
            if (!concealed) {
                return false;
            }
            if (tsumo) {
                return true;
            }
            if (kind == MeldKind.KAN) {
                return true;
            }
            if (kind == MeldKind.TRIPLET && pairTile != winningTile && baseTile == winningTile) {
                return false;
            }
            return true;
        }
    }

    /**
     * 表示一次拆解对应的役种判定结果。
     */
    private static class PatternEvaluation {
        private final Set<RiichiYaku> detectedYakus = new LinkedHashSet<>();
        private final Set<RiichiYaku> suppressedYakus = new HashSet<>();
        private final Set<RiichiYaku> doubleYakumanYakus = new HashSet<>();
        private int totalHan;
        private int totalFu;
        private HandPattern pattern;
    }

    /**
     * 表示一次点数计算的结果。
     */
    private static class PointResult {
        private final int totalPoints;
        private final String displayText;

        PointResult(int totalPoints, String displayText) {
            this.totalPoints = totalPoints;
            this.displayText = displayText;
        }
    }

    /**
     * 表示和牌形分析结果。
     */
    private static class HandPattern {
        private final boolean kokushi;
        private final boolean chiitoitsu;
        private final boolean standard;
        private final int pairTile;
        private final List<MeldGroup> melds;

        private HandPattern(boolean kokushi, boolean chiitoitsu, boolean standard, int pairTile, List<MeldGroup> melds) {
            this.kokushi = kokushi;
            this.chiitoitsu = chiitoitsu;
            this.standard = standard;
            this.pairTile = pairTile;
            this.melds = melds;
        }

        static HandPattern kokushi() {
            return new HandPattern(true, false, false, -1, List.of());
        }

        static HandPattern chiitoitsu() {
            return new HandPattern(false, true, false, -1, List.of());
        }

        static HandPattern standard(int pairTile, List<MeldGroup> melds) {
            return new HandPattern(false, false, true, pairTile, new ArrayList<>(melds));
        }

        static HandPattern empty() {
            return new HandPattern(false, false, false, -1, List.of());
        }

        boolean isKokushi() {
            return kokushi;
        }

        boolean isChiitoitsu() {
            return chiitoitsu;
        }

        boolean isStandard() {
            return standard;
        }

        int getPairTile() {
            return pairTile;
        }

        List<MeldGroup> getMelds() {
            return new ArrayList<>(melds);
        }

        boolean isAllTriplets() {
            if (!standard) {
                return false;
            }
            for (MeldGroup meld : melds) {
                if (meld.kind == MeldKind.SEQUENCE) {
                    return false;
                }
            }
            return true;
        }

        boolean isAllSequences() {
            if (!standard) {
                return false;
            }
            for (MeldGroup meld : melds) {
                if (meld.kind != MeldKind.SEQUENCE) {
                    return false;
                }
            }
            return true;
        }

        int getConcealedTripletCount(int winningTile, boolean tsumo) {
            int count = 0;
            for (MeldGroup meld : melds) {
                if ((meld.kind == MeldKind.TRIPLET || meld.kind == MeldKind.KAN)
                        && meld.isEffectivelyConcealed(pairTile, winningTile, tsumo)) {
                    count++;
                }
            }
            return count;
        }

        int getKanCount() {
            int count = 0;
            for (MeldGroup meld : melds) {
                if (meld.kind == MeldKind.KAN) {
                    count++;
                }
            }
            return count;
        }

        boolean hasTripletOf(int tile) {
            for (MeldGroup meld : melds) {
                if ((meld.kind == MeldKind.TRIPLET || meld.kind == MeldKind.KAN) && meld.baseTile == tile) {
                    return true;
                }
            }
            return false;
        }

        int countTripletsOf(int[] targets) {
            int count = 0;
            for (int target : targets) {
                if (hasTripletOf(target)) {
                    count++;
                }
            }
            return count;
        }

        int getIdenticalSequenceGroupCount() {
            int groups = 0;
            Set<Integer> countedStarts = new HashSet<>();
            for (MeldGroup meld : melds) {
                if (meld.kind != MeldKind.SEQUENCE || countedStarts.contains(meld.baseTile)) {
                    continue;
                }
                int sameCount = 0;
                for (MeldGroup other : melds) {
                    if (other.kind == MeldKind.SEQUENCE && other.baseTile == meld.baseTile) {
                        sameCount++;
                    }
                }
                if (sameCount >= 2) {
                    groups++;
                    countedStarts.add(meld.baseTile);
                }
            }
            return groups;
        }

        boolean hasSequenceStart(int startTile) {
            for (MeldGroup meld : melds) {
                if (meld.kind == MeldKind.SEQUENCE && meld.baseTile == startTile) {
                    return true;
                }
            }
            return false;
        }

        boolean hasRyanmenWaitFor(int winningTile) {
            for (MeldGroup meld : melds) {
                if (meld.kind != MeldKind.SEQUENCE) {
                    continue;
                }
                int start = meld.baseTile;
                int rank = start % 10;
                if (winningTile == start && rank != 7) {
                    return true;
                }
                if (winningTile == start + 2 && rank != 1) {
                    return true;
                }
            }
            return false;
        }

        String getSignature() {
            List<String> parts = new ArrayList<>();
            parts.add("P:" + pairTile);
            for (MeldGroup meld : melds) {
                parts.add(meld.getSignaturePart());
            }
            parts.sort(String::compareTo);
            return String.join("|", parts);
        }
    }
}
