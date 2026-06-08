import java.util.EnumMap;
import java.util.Map;

/**
 * Theoretical five-card poker probabilities based on combinatorics.
 */
public final class PokerTheory {

  private static final int TOTAL_HANDS = 2_598_960;

  private static final Map<PokerHand.HandRank, Integer> THEORETICAL_COUNTS =
      new EnumMap<PokerHand.HandRank, Integer>(PokerHand.HandRank.class);

  static {
    THEORETICAL_COUNTS.put(PokerHand.HandRank.ROYAL_FLUSH, 4);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.STRAIGHT_FLUSH, 36);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.FOUR_OF_A_KIND, 624);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.FULL_HOUSE, 3744);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.FLUSH, 5108);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.STRAIGHT, 10200);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.THREE_OF_A_KIND, 54912);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.TWO_PAIRS, 123552);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.PAIR, 1_098_240);
    THEORETICAL_COUNTS.put(PokerHand.HandRank.HIGH_CARD, 1_302_540);
  }

  private PokerTheory() {
  }

  public static int totalHands() {
    return TOTAL_HANDS;
  }

  public static int theoreticalCount(PokerHand.HandRank rank) {
    return THEORETICAL_COUNTS.get(rank);
  }

  public static double theoreticalProbabilityPercent(PokerHand.HandRank rank) {
    return 100.0 * theoreticalCount(rank) / TOTAL_HANDS;
  }
}
