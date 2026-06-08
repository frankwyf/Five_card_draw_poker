package comp1721.cwk2;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class PokerStatsValidationTest {

  @Test
  @DisplayName("Stats constructor rejects non-positive trial counts")
  public void invalidTrialCountRejected() {
    assertThrows(IllegalArgumentException.class, () ->
        new PokerStats("build/log.txt", 0));
    assertThrows(IllegalArgumentException.class, () ->
        new PokerStats("build/log.txt", -5));
  }
}
