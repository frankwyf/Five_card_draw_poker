import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PokerHandRankingTest {

  @Test
  @DisplayName("Royal flush is ranked correctly")
  public void royalFlushRank() {
    PokerHand hand = new PokerHand("TC JC QC KC AC");
    assertThat(hand.isRoyalFlush(), is(true));
    assertThat(hand.rank(), is(PokerHand.HandRank.ROYAL_FLUSH));
  }

  @Test
  @DisplayName("Straight flush is ranked below royal flush")
  public void straightFlushRank() {
    PokerHand hand = new PokerHand("5H 6H 7H 8H 9H");
    assertThat(hand.isStraightFlush(), is(true));
    assertThat(hand.rank(), is(PokerHand.HandRank.STRAIGHT_FLUSH));
  }

  @Test
  @DisplayName("Can replace selected cards in draw phase")
  public void replaceCards() {
    Deck deck = new Deck();
    PokerHand hand = new PokerHand();
    for (int i = 0; i < 5; ++i) {
      hand.add(deck.deal());
    }

    int replaced = hand.replaceCards(deck, Arrays.asList(1, 3));

    assertThat(replaced, is(2));
    assertThat(hand.size(), is(5));
  }

  @Test
  @DisplayName("Reject invalid replacement positions")
  public void rejectInvalidReplacementPosition() {
    Deck deck = new Deck();
    PokerHand hand = new PokerHand("AC 2C 3C 4C 5C");

    assertThrows(CardException.class, () -> hand.replaceCards(deck, Arrays.asList(0)));
    assertThrows(CardException.class, () -> hand.replaceCards(deck, Arrays.asList(6)));
  }
}
