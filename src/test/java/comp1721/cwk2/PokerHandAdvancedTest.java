package comp1721.cwk2;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PokerHandAdvancedTest {

  @BeforeAll
  public static void setup() {
    Card.useFancySymbols(false);
  }

  @Test
  @DisplayName("Duplicate cards in constructor are rejected")
  public void duplicateCardsRejected() {
    assertThrows(CardException.class, () -> new PokerHand("AC AC 3D"));
  }

  @Test
  @DisplayName("Four of a kind is not misclassified as two pairs")
  public void fourKindNotTwoPairs() {
    PokerHand hand = new PokerHand("AC AD AH AS 9D");
    assertThat(hand.isFourOfAKind(), is(true));
    assertThat(hand.isTwoPairs(), is(false));
    assertThat(hand.isPair(), is(false));
  }

  @Test
  @DisplayName("Two pairs is not misclassified as four of a kind")
  public void twoPairsNotFourKind() {
    PokerHand hand = new PokerHand("AC AD 7H 7S 9D");
    assertThat(hand.isTwoPairs(), is(true));
    assertThat(hand.isFourOfAKind(), is(false));
  }

  @Test
  @DisplayName("Straight detects broadway sequence")
  public void broadwayStraight() {
    PokerHand hand = new PokerHand("TC JD QH KS AC");
    assertThat(hand.isStraight(), is(true));
  }

  @Test
  @DisplayName("Straight rejects duplicate ranks")
  public void straightRejectsDuplicateRanks() {
    PokerHand hand = new PokerHand("2C 3D 4H 5S 5C");
    assertThat(hand.isStraight(), is(false));
  }
}
