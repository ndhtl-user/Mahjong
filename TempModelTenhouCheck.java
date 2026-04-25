public class TempModelTenhouCheck {
    public static void main(String[] args) {
        SinglePlayerGameModel model = new SinglePlayerGameModel();
        java.util.List<Integer> debugHand = java.util.f());
        model.performAction(GameAction.TSUMO);
        for (ScoringItem item : model.getSettlementResult().getScoringItems()) {
            System.out.println(item.getDisplayName() +List.of(1,1,1,2,3,4,11,12,13,21,22,23,35,35);
        model.startDebugGame(debugHand, java.util.List.o " " + item.getHan() + " yakuman=" + item.isYakuman());
        }
        System.out.println("winOccurred=" + model.isWinOccurred());
        System.out.println("han=" + model.getSettlementResult().getHan() + ", fu=" + model.getSettlementResult().getFu());
    }
}
