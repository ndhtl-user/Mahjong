import config.*;
import model.*;
import tile.*;
import win.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SinglePlayer {
    private static final int ACTION_SKIP = 0;
    private static final int ACTION_CHI = 1;
    private static final int ACTION_PON = 2;
    private static final int ACTION_GANG = 3;
    private static final int ACTION_RIICHI = 4;
    private static final int ACTION_RON = 5;
    private static final int ACTION_TSUMO = 6;
    private static final int ACTION_ABORTIVE_DRAW = 7;

    private final RuleConfig ruleConfig = RuleConfig.defaultRiichi();
    private final RiichiHuChecker checker = new RiichiHuChecker();
    private final TileOperator operater = new TileOperator();
    private final Wall wall = new Wall(ruleConfig);
    private final Scanner scanner = new Scanner(System.in);

    private final List<Integer> hand = new ArrayList<>();
    private final List<OpenMeld> openMelds = new ArrayList<>();
    private final List<Integer> river = new ArrayList<>();

    private Integer drawnTile = null;
    private boolean gameOver = false;
    private int turnCount = 0;
    private boolean riichiDeclared = false;
    private boolean hasOpenCall = false;
    private boolean sameTurnFuriten = false;
    private boolean riichiFuriten = false;

    /**
     * 启动单人麻将对局。
     */
    public void startGame() {
        operater.dealInitialHand(hand, wall);

        System.out.println("=== 单人麻将开始 ===");
        System.out.println(TilePrinter.printDoraInfo(wall));
        System.out.println("手牌：" + TilePrinter.printTiles(hand, wall.getVisibleDoraIndicators()));
        System.out.println("--------------------------------");

        while (!gameOver) {
            if (wall.isEmpty()) {
                System.out.println("荒牌流局！");
                gameOver = true;
                break;
            }

            playTurn();
        }
    }

    /**
     * 计算当前闭手部分应有的牌数。
     *
     * @return 根据固定面子数推导出的闭手张数
     */
    private int expectedClosedHandSize() {
        return 13 - 3 * openMelds.size();
    }

    /**
     * 获取当前已经固定的面子数量。
     *
     * @return 当前副露区中的面子数量
     */
    private int fixedMeldCount() {
        return openMelds.size();
    }

    /**
     * 在摸牌前校验当前状态是否合法。
     *
     * @throws IllegalStateException 当闭手牌数或摸牌状态异常时抛出
     */
    private void validateStateBeforeDraw() {
        if (hand.size() != expectedClosedHandSize()) {
            throw new IllegalStateException(
                    "牌数不对：摸牌前 hand.size() = " + hand.size()
                            + "，预期 = " + expectedClosedHandSize()
            );
        }

        if (drawnTile != null) {
            throw new IllegalStateException("牌数不对：摸牌前 drawnTile 应为 null");
        }
    }

    /**
     * 在打牌后校验当前状态是否合法。
     *
     * @throws IllegalStateException 当闭手牌数或摸牌状态异常时抛出
     */
    private void validateStateAfterDiscard() {
        if (hand.size() != expectedClosedHandSize()) {
            throw new IllegalStateException(
                    "牌数不对：打牌后 hand.size() = " + hand.size()
                            + "，预期 = " + expectedClosedHandSize()
            );
        }

        if (drawnTile != null) {
            throw new IllegalStateException("牌数不对：打牌后 drawnTile 应为 null");
        }
    }

    /**
     * 执行一个完整回合，包括摸牌、特殊操作、打牌和回合结算。
     */
    private void playTurn() {
        validateStateBeforeDraw();
        sameTurnFuriten = false;

        System.out.println("按回车摸牌...");
        scanner.nextLine();

        drawnTile = operater.drawTile(wall);
        turnCount++;

        // 摸牌后只打印一次
        showCurrentState();

        // 可能连续发生：胡 / 杠 / 杠后补牌再胡 / 再杠
        while (true) {
            int[] fullHand = operater.toArrayForCheck(hand, drawnTile);
            boolean canTsumo = checker.checkHu(fullHand, fixedMeldCount()).isCanHu();
            boolean canGang = operater.canAnGang(hand, drawnTile);
            boolean canRiichi = canDeclareRiichi();

            if (!canTsumo && !canGang && !canRiichi) {
                break;
            }

            int action = askTurnAction(canTsumo, canGang, canRiichi);

            if (action == ACTION_TSUMO && canTsumo) {
                HuResult result = checker.checkHu(fullHand, fixedMeldCount());
                System.out.println("胡牌成功！牌型：" + result.getHuType());
                showCurrentState();
                if (riichiDeclared) {
                    System.out.println(TilePrinter.printUraDoraInfo(wall));
                }
                gameOver = true;
                return;
            }

            if (action == ACTION_GANG && canGang) {
                handleGang();
                if (gameOver) {
                    return;
                }
                // 杠后补牌后，重新显示一次当前状态
                showCurrentState();
                continue;
            }

            if (action == ACTION_RIICHI && canRiichi) {
                if (handleRiichiDeclaration()) {
                    validateStateAfterDiscard();
                    afterDiscardInfo();
                    return;
                }
                continue;
            }

            if (action == ACTION_SKIP && canTsumo) {
                markSkippedWinningChance();
            }
            break; // 跳过
        }

        discardStep();
        validateStateAfterDiscard();
        afterDiscardInfo();
    }

    /**
     * 询问玩家本次是否执行特殊操作。
     *
     * @param canTsumo 当前是否可自摸
     * @param canGang 当前是否可杠
     * @param canRiichi 当前是否可立直
     * @return 当前选择的操作编号
     */
    private int askTurnAction(boolean canTsumo, boolean canGang, boolean canRiichi) {
        while (true) {
            System.out.print("请选择操作：");
            List<String> options = new ArrayList<>();
            options.add(ACTION_SKIP + "：跳过");
            if (canGang) options.add(ACTION_GANG + "：杠");
            if (canRiichi) options.add(ACTION_RIICHI + "：立直");
            if (canTsumo) options.add(ACTION_TSUMO + "：自摸");
            System.out.println(String.join("  ", options));

            String input = scanner.nextLine();

            if ("0".equals(input)) return ACTION_SKIP;
            if ("3".equals(input) && canGang) return ACTION_GANG;
            if ("4".equals(input) && canRiichi) return ACTION_RIICHI;
            if ("6".equals(input) && canTsumo) return ACTION_TSUMO;

            System.out.println("输入无效，请重新选择。");
        }
    }

    /**
     * 处理一次暗杠及杠后补牌。
     */
    private void handleGang() {
        List<Integer> candidates = operater.getAnGangCandidates(hand, drawnTile);

        int gangTile;
        if (candidates.size() == 1) {
            gangTile = candidates.get(0);
        } else {
            System.out.println("可杠的牌有：");
            for (int i = 0; i < candidates.size(); i++) {
                System.out.println(i + "：" + TilePrinter.toString(candidates.get(i)));
            }

            while (true) {
                System.out.print("请选择要杠的牌下标：");
                String input = scanner.nextLine();
                try {
                    int idx = Integer.parseInt(input);
                    if (idx < 0 || idx >= candidates.size()) {
                        System.out.println("下标非法。");
                        continue;
                    }
                    gangTile = candidates.get(idx);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("请输入整数。");
                }
            }
        }

        operater.performAnGang(hand, drawnTile, gangTile, openMelds);

        // 旧摸牌已经参与杠，清空
        drawnTile = null;

        if (wall.getRemainingRinshanCount() == 0) {
            System.out.println("杠后无岭上牌可补，荒牌流局！");
            gameOver = true;
            return;
        }

        wall.revealKanDora();
        drawnTile = wall.drawRinshanTile();
        System.out.println("你进行了暗杠，并补摸一张岭上牌。");
        System.out.println(TilePrinter.printDoraInfo(wall));
    }

    /**
     * 处理本回合的打牌输入与出牌。
     */
    private void discardStep() {
        while (true) {
            // 这里只打印一次，不重复 showCurrentState()
            System.out.println("请选择打出的牌");
            System.out.println(TilePrinter.printIndexedChoices(hand, drawnTile));
            if (riichiDeclared) {
                System.out.println("当前已立直，只能模切。请输入 m。");
            }

            String input = scanner.nextLine();

            if (riichiDeclared) {
                if ("m".equalsIgnoreCase(input)) {
                    int discarded = operater.tsumogiri(drawnTile);
                    System.out.println("你立直后模切了：" + TilePrinter.toString(discarded));
                    river.add(discarded);
                    drawnTile = null;
                    return;
                }
                System.out.println("立直后只能模切。");
                continue;
            }

            if ("m".equalsIgnoreCase(input)) {
                int discarded = operater.tsumogiri(drawnTile);
                System.out.println("你模切了：" + TilePrinter.toString(discarded));
                river.add(discarded);
                drawnTile = null;
                return;
            }

            try {
                int index = Integer.parseInt(input);
                int discarded = operater.discardFromHand(hand, index, drawnTile);
                System.out.println("你打出了：" + TilePrinter.toString(discarded));
                river.add(discarded);
                drawnTile = null;
                return;
            } catch (NumberFormatException e) {
                System.out.println("请输入手牌下标，或输入 m 表示模切。");
            } catch (IllegalArgumentException e) {
                System.out.println("下标非法，请重新输入。");
            }
        }
    }

    /**
     * 在打牌后输出当前听牌、有效枚数和剩余牌数信息。
     */
    private void afterDiscardInfo() {
        List<Integer> tingTiles = checker.getTingTiles(operater.toArrayForCheck(hand, null), fixedMeldCount());

        System.out.println("当前巡目：" + turnCount + "  剩余牌数：" + wall.getRemainingCount()
                + "  王牌山：" + wall.getDeadWallCount() + "  岭上剩余：" + wall.getRemainingRinshanCount());
        System.out.println(TilePrinter.printDoraInfo(wall));
        System.out.println("当前手牌：" + TilePrinter.printTiles(hand, wall.getVisibleDoraIndicators()));
        printStatusIfNeeded();
        System.out.println(TilePrinter.printRiver(river, wall.getVisibleDoraIndicators()));

        if (!tingTiles.isEmpty()) {
            System.out.println("当前已听牌，听：" + TilePrinter.printTiles(tingTiles, wall.getVisibleDoraIndicators()));
            System.out.println(TilePrinter.printTingDetails(tingTiles, wall, wall.getVisibleDoraIndicators()));
            System.out.println("有效枚数：" + operater.countUkeIre(tingTiles, wall));
        } else {
            System.out.println("当前未听牌");
        }

        System.out.println("--------------------------------");
    }

    /**
     * 输出当前巡目和剩余牌数。
     */
    private void showTurnSummary() {
        System.out.println("当前巡目：" + turnCount + "  剩余牌数：" + wall.getRemainingCount()
                + "  王牌山：" + wall.getDeadWallCount() + "  岭上剩余：" + wall.getRemainingRinshanCount());
    }

    /**
     * 判断当前是否可以宣告立直。
     *
     * @return 若当前满足门清且打出一张后听牌则返回 true
     */
    private boolean canDeclareRiichi() {
        if (riichiDeclared || hasOpenCall) {
            return false;
        }

        if (drawnTile == null) {
            return false;
        }

        return !getRiichiDiscardOptions().isEmpty();
    }

    /**
     * 获取当前可以宣告立直的所有打牌方式。
     *
     * @return 可以立直的输入列表
     */
    private List<String> getRiichiDiscardOptions() {
        List<String> options = new ArrayList<>();

        for (int i = 0; i < hand.size(); i++) {
            List<Integer> simulatedHand = new ArrayList<>(hand);
            simulatedHand.remove(i);
            simulatedHand.add(drawnTile);
            if (!checker.getTingTiles(operater.toArrayForCheck(simulatedHand, null), fixedMeldCount()).isEmpty()) {
                options.add("r" + i);
            }
        }

        if (!checker.getTingTiles(operater.toArrayForCheck(hand, null), fixedMeldCount()).isEmpty()) {
            options.add("rm");
        }

        return options;
    }

    /**
     * 处理立直宣告后的打牌选择。
     *
     * @return 若立直打牌成功执行则返回 true
     */
    private boolean handleRiichiDeclaration() {
        List<String> options = getRiichiDiscardOptions();
        System.out.println("请选择立直后的打牌方式：");
        System.out.println(TilePrinter.printIndexedChoices(hand, drawnTile));
        System.out.println("可立直打牌：" + String.join("  ", options));

        while (true) {
            String input = scanner.nextLine();

            if ("m".equalsIgnoreCase(input) || "rm".equalsIgnoreCase(input)) {
                if (!options.contains("rm")) {
                    System.out.println("当前不能以模切方式立直。");
                    continue;
                }

                int discarded = operater.tsumogiri(drawnTile);
                riichiDeclared = true;
                System.out.println("你宣告了立直，并模切：" + TilePrinter.toString(discarded));
                river.add(discarded);
                drawnTile = null;
                return true;
            }

            try {
                int index = Integer.parseInt(input);
                String option = "r" + index;
                if (!options.contains(option)) {
                    System.out.println("当前不能以该打牌方式立直。");
                    continue;
                }

                int discarded = operater.discardFromHand(hand, index, drawnTile);
                riichiDeclared = true;
                System.out.println("你宣告了立直，并打出：" + TilePrinter.toString(discarded));
                river.add(discarded);
                drawnTile = null;
                return true;
            } catch (NumberFormatException e) {
                System.out.println("请输入可立直的手牌下标，或输入 m 表示模切立直。");
            }
        }
    }

    /**
     * 在跳过当前可和机会后更新振听状态。
     */
    private void markSkippedWinningChance() {
        if (riichiDeclared) {
            riichiFuriten = true;
        } else {
            sameTurnFuriten = true;
        }
    }

    /**
     * 获取当前手牌状态。
     *
     * @return 门清、立直或副露状态
     */
    private HandStatus getHandStatus() {
        if (riichiDeclared) {
            return HandStatus.RIICHI;
        }
        if (hasOpenCall) {
            return HandStatus.OPEN;
        }
        return HandStatus.MENZEN;
    }

    /**
     * 获取当前振听状态。
     *
     * @return 当前最优先的振听状态
     */
    private FuritenStatus getFuritenStatus() {
        if (riichiFuriten) {
            return FuritenStatus.RIICHI;
        }
        if (sameTurnFuriten) {
            return FuritenStatus.SAME_TURN;
        }
        if (isDiscardFuriten()) {
            return FuritenStatus.DISCARD;
        }
        return FuritenStatus.NONE;
    }

    /**
     * 判断当前是否处于舍张振听。
     *
     * @return 若自身牌河中已打出任一听牌则返回 true
     */
    private boolean isDiscardFuriten() {
        List<Integer> tingTiles = checker.getTingTiles(operater.toArrayForCheck(hand, null), fixedMeldCount());
        for (int tingTile : tingTiles) {
            int normalizedTingTile = TileCatalog.normalizeForRiichi(tingTile);
            for (int discardedTile : river) {
                if (TileCatalog.normalizeForRiichi(discardedTile) == normalizedTingTile) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 输出当前手牌、摸牌和副露区。
     */
    private void showCurrentState() {
        showTurnSummary();
        System.out.println(TilePrinter.printDoraInfo(wall));
        System.out.println(TilePrinter.printHandWithDraw(hand, drawnTile, wall.getVisibleDoraIndicators()));
        printStatusIfNeeded();
        System.out.println(TilePrinter.printOpenMelds(openMelds, wall.getVisibleDoraIndicators()));
        System.out.println(TilePrinter.printRiver(river, wall.getVisibleDoraIndicators()));
    }

    /**
     * 仅在需要时输出状态提示。
     */
    private void printStatusIfNeeded() {
        String statusLine = TilePrinter.printStatusLine(getHandStatus(), getFuritenStatus());
        if (!statusLine.isEmpty()) {
            System.out.println(statusLine);
        }
    }
}
