public class TempTenhouCheck {
    public static void main(String[] args) {
        RiichiYakuEvaluator evaluator = new RiichiYakuEvaluator();
        java.util.List<Integer> hand = java.util.List.of(1,1,1,2,3,4,11,12,13,21,22,23,35);
        java.util.List<OpenMeld> openMelds = java.util.List.of();
        Wall wall = new Wall(RuleConfig.defaultRiichi());
        RiichiSettlementResult result = evaluator.evaluate(
            hand,
            35,
            openMelds,
            wall,
            false,
            false,
            false,
            true,
            false,
            false,
            false,
            true,
            true,
            Wind.EAST,
            Wind.EAST
        );
        for (ScoringItem item : result.getScoringItems()) {
            System.out.println(item.getDisplayName() + " " + item.getHan() + " yakuman=" + item.isYakuman());
        }
        System.out.println("han=" + result.getHan() + ", fu=" + result.getFu());
    }
}
