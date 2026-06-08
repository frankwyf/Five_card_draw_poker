import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Small interactive game mode to make the project demo-friendly.
 */
public class PokerChallenge {

  private static final int ROUNDS = 5;
  private static final int MAX_REPLACEMENTS = 3;

  private final Scanner scanner;

  public PokerChallenge() {
    scanner = new Scanner(System.in);
  }

  public void run() {
    Card.useFancySymbols(true);
    int totalScore = 0;

    System.out.println("=== Five-Card Draw Challenge ===");
    System.out.println("You have one draw phase per round (replace up to 3 cards).");
    System.out.println();

    for (int round = 1; round <= ROUNDS; ++round) {
      totalScore += playRound(round);
    }

    System.out.printf("\nFinal score: %d\n", totalScore);
    System.out.println(buildPerformanceMessage(totalScore));
  }

  private int playRound(int roundNumber) {
    Deck deck = new Deck();
    deck.shuffle();

    PokerHand hand = new PokerHand();
    for (int i = 0; i < 5; ++i) {
      hand.add(deck.deal());
    }

    System.out.printf("\nRound %d/%d\n", roundNumber, ROUNDS);
    printIndexedHand(hand);

    List<Integer> toReplace = askReplacementPositions();
    if (!toReplace.isEmpty()) {
      hand.replaceCards(deck, toReplace);
      System.out.println("After draw:");
      printIndexedHand(hand);
    }

    PokerHand.HandRank rank = hand.rank();
    int earned = rank.getScore() + 1;
    System.out.printf("Result: %s (+%d)\n", rank.getLabel(), earned);
    return earned;
  }

  private void printIndexedHand(PokerHand hand) {
    String[] cards = hand.toString().split(" ");
    for (int i = 0; i < cards.length; ++i) {
      System.out.printf("[%d]%s ", i + 1, cards[i]);
    }
    System.out.println();
  }

  private List<Integer> askReplacementPositions() {
    while (true) {
      System.out.print("Enter positions to replace (e.g. 1 3 5), or press Enter to keep all: ");
      String line = scanner.nextLine().trim();
      if (line.isEmpty()) {
        return Collections.emptyList();
      }

      try {
        List<Integer> positions = parsePositions(line);
        if (positions.size() > MAX_REPLACEMENTS) {
          System.out.printf("You can replace at most %d cards.\n", MAX_REPLACEMENTS);
          continue;
        }
        return positions;
      }
      catch (IllegalArgumentException error) {
        System.out.printf("Invalid input: %s\n", error.getMessage());
      }
    }
  }

  private List<Integer> parsePositions(String input) {
    String[] tokens = input.split("\\s+");
    List<Integer> result = new ArrayList<>();

    for (String token : tokens) {
      int value = Integer.parseInt(token);
      if (value < 1 || value > 5) {
        throw new IllegalArgumentException("positions must be in range 1..5");
      }
      if (!result.contains(value)) {
        result.add(value);
      }
    }

    return result;
  }

  private String buildPerformanceMessage(int score) {
    if (score >= 30) {
      return "Legendary run. Great risk management and hand selection.";
    }
    if (score >= 20) {
      return "Strong round set. You are reading the board well.";
    }
    if (score >= 12) {
      return "Solid fundamentals. Keep tuning your draw decisions.";
    }
    return "Rough variance today. Try another run and compare outcomes.";
  }

  public static void main(String[] args) {
    new PokerChallenge().run();
  }
}
