import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.EnumMap;
import java.util.Map;

import static java.lang.System.out;

/**
 * Program to estimate probabilities of different five-card poker hands.
 *
 *
 * @author Nick Efford
 */
public class PokerStats {

  private static final int DEFAULT_TRIALS = 1000;
  private static final int HANDS_PER_TRIAL = 10;

  private final String logFilename;
  private final int numTrials;

  private final Map<PokerHand.HandRank, Integer> rankCounts;

  public PokerStats(String filename) {
    this(filename, DEFAULT_TRIALS);
  }

  public PokerStats(String filename, int trials) {
    logFilename = filename;
    if (trials <= 0) {
      throw new IllegalArgumentException("Number of trials must be positive.");
    }
    numTrials = trials;
    rankCounts = new EnumMap<>(PokerHand.HandRank.class);
    resetCounters();
  }

  public void runTrials() throws FileNotFoundException {
    try (PrintWriter log = new PrintWriter(new File(logFilename))) {
      resetCounters();
      for (int i = 0; i < numTrials; ++i) {
        Deck deck = new Deck();
        deck.shuffle();
        for (int j = 0; j < HANDS_PER_TRIAL; ++j) {
          PokerHand hand = createHand(deck);
          checkForScoringHand(hand, log);
        }
      }
    }
  }

  private void resetCounters() {
    rankCounts.clear();
    for (PokerHand.HandRank rank : PokerHand.HandRank.values()) {
      rankCounts.put(rank, 0);
    }
  }

  private PokerHand createHand(Deck deck) {
    PokerHand hand = new PokerHand();
    for (int k = 0; k < 5; ++k) {
      hand.add(deck.deal());
    }
    return hand;
  }

  private void checkForScoringHand(PokerHand hand, PrintWriter log) {
    PokerHand.HandRank rank = hand.rank();
    log.print(hand);
    log.printf("   %s\n", rank.getLabel());
    rankCounts.put(rank, rankCounts.get(rank) + 1);
  }

  public void showResults() {
    int hands = HANDS_PER_TRIAL * numTrials;
    out.printf("\n%,d hands dealt\n\n", hands);
    out.println("Rank              Empirical%  Theory%     AbsError%   CI95%     Count");

    for (PokerHand.HandRank rank : PokerHand.HandRank.values()) {
      int count = rankCounts.get(rank);
      double empirical = 100.0 * count / hands;
      double theory = PokerTheory.theoreticalProbabilityPercent(rank);
      double absError = Math.abs(empirical - theory);
      double ci95 = confidenceIntervalHalfWidthPercent(count, hands);
      out.printf("%-17s %10.4f %10.4f %11.4f %8.4f %7d\n",
          rank.getLabel(), empirical, theory, absError, ci95, count);
    }
  }

  public void writeCsv(String filename) throws FileNotFoundException {
    int hands = HANDS_PER_TRIAL * numTrials;
    try (PrintWriter writer = new PrintWriter(new File(filename))) {
      writer.println(
        "hand_rank,count,empirical_probability_percent,"
          + "theoretical_probability_percent,absolute_error_percent,ci95_half_width_percent"
      );
      for (PokerHand.HandRank rank : PokerHand.HandRank.values()) {
        int count = rankCounts.get(rank);
        double empirical = 100.0 * count / hands;
        double theory = PokerTheory.theoreticalProbabilityPercent(rank);
        double absError = Math.abs(empirical - theory);
        double ci95 = confidenceIntervalHalfWidthPercent(count, hands);
        writer.printf("%s,%d,%.6f,%.6f,%.6f,%.6f\n",
            rank.name(), count, empirical, theory, absError, ci95);
      }
    }
  }

  private double confidenceIntervalHalfWidthPercent(int count, int hands) {
    double proportion = (double) count / hands;
    double standardError = Math.sqrt(proportion * (1.0 - proportion) / hands);
    return 100.0 * 1.96 * standardError;
  }

  public static void main(String[] args) {

    PokerStats stats = null;

    if (args.length < 1 || args.length > 3) {
      System.err.println("Error: invalid command line arguments");
      System.err.println(
          "Filename required, optionally followed by number of trials and CSV output path"
      );
      System.exit(1);
    }

    try {
      if (args.length == 1) {
        stats = new PokerStats(args[0]);
      }
      else if (args.length >= 2) {
        int trials = Integer.parseInt(args[1]);
        stats = new PokerStats(args[0], trials);
      }
    }
    catch (IllegalArgumentException error) {
      System.err.printf("Error: %s\n", error.getMessage());
      System.exit(1);
    }

    try {
      Card.useFancySymbols(true);
      stats.runTrials();
      stats.showResults();
      if (args.length == 3) {
        stats.writeCsv(args[2]);
      }
    }
    catch (FileNotFoundException error) {
      System.err.printf("Error: %s\n", error.getMessage());
      System.exit(2);
    }
  }
}

