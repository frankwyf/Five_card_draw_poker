import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Representation of a five-card draw poker hand.
 */
public class PokerHand extends CardCollection {

    private static final int MAX_HAND_SIZE = 5;

    private enum HandType {
        HIGH_CARD,
        PAIR,
        TWO_PAIRS,
        THREE_OF_A_KIND,
        FOUR_OF_A_KIND,
        FULL_HOUSE
    }

    public enum HandRank {
        HIGH_CARD("High Card", 0),
        PAIR("Pair", 1),
        TWO_PAIRS("Two Pairs", 2),
        THREE_OF_A_KIND("Three of a Kind", 3),
        STRAIGHT("Straight", 4),
        FLUSH("Flush", 5),
        FULL_HOUSE("Full House", 6),
        FOUR_OF_A_KIND("Four of a Kind", 7),
        STRAIGHT_FLUSH("Straight Flush", 8),
        ROYAL_FLUSH("Royal Flush", 9);

        private final String label;
        private final int score;

        HandRank(String label, int score) {
            this.label = label;
            this.score = score;
        }

        public String getLabel() {
            return label;
        }

        public int getScore() {
            return score;
        }
    }

    /**
     * Creates an empty hand.
     */
    public PokerHand() {
        cards = new LinkedList<>();
    }

    /**
     * Creates a hand by parsing cards separated by spaces.
     *
     * @param cardCodes Card codes, for example "AC 3D 5H"
     * @throws CardException if too many or duplicate cards are supplied
     */
    public PokerHand(String cardCodes) {
        this();
        if (cardCodes == null || cardCodes.trim().isEmpty()) {
            return;
        }

        String[] everyCard = cardCodes.trim().split("\\s+");
        if (everyCard.length > MAX_HAND_SIZE) {
            throw new CardException("Too many cards for a poker hand.");
        }

        for (String cardCode : everyCard) {
            add(new Card(cardCode));
        }
    }

    /**
     * Returns cards as a space-separated string.
     *
     * @return Hand string representation
     */
    @Override
    public String toString() {
        return cards.stream().map(Card::toString).collect(Collectors.joining(" "));
    }

    /**
     * Discards all cards from this hand.
     *
     * @throws CardException if hand is already empty
     */
    @Override
    public void discard() {
        if (isEmpty()) {
            throw new CardException("Illegal to discard an empty poker hand.");
        }
        super.discard();
    }

    /**
     * Returns all cards in this hand to a deck.
     *
     * @param deck Deck receiving discarded cards
     * @throws CardException if hand is empty
     */
    public void discardTo(Deck deck) {
        if (isEmpty()) {
            throw new CardException("Illegal to discard an empty poker hand.");
        }

        deck.cards.addAll(cards);
        cards.clear();
        deck.sort();
    }

    /**
     * Adds one card to the hand.
     *
     * @param card Card to add
     * @throws CardException if hand already has five cards or card is duplicate
     */
    @Override
    public void add(Card card) {
        if (size() == MAX_HAND_SIZE) {
            throw new CardException("Hand is full, cannot add more cards.");
        }
        if (contains(card)) {
            throw new CardException("Adding a duplicate card to a hand.");
        }
        super.add(card);
    }

    public boolean isPair() {
        return hasFiveCards() && classifyByRank() == HandType.PAIR;
    }

    public boolean isTwoPairs() {
        return hasFiveCards() && classifyByRank() == HandType.TWO_PAIRS;
    }

    public boolean isThreeOfAKind() {
        return hasFiveCards() && classifyByRank() == HandType.THREE_OF_A_KIND;
    }

    public boolean isFourOfAKind() {
        return hasFiveCards() && classifyByRank() == HandType.FOUR_OF_A_KIND;
    }

    public boolean isFullHouse() {
        return hasFiveCards() && classifyByRank() == HandType.FULL_HOUSE;
    }

    public boolean isStraightFlush() {
        return hasFiveCards() && isStraight() && isFlush();
    }

    public boolean isRoyalFlush() {
        return isStraightFlush() && cards.stream()
                .map(Card::getRank)
                .anyMatch(rank -> rank == Card.Rank.ACE) && cards.stream()
                .map(Card::getRank)
                .anyMatch(rank -> rank == Card.Rank.KING);
    }

    public HandRank rank() {
        if (!hasFiveCards()) {
            return HandRank.HIGH_CARD;
        }
        if (isRoyalFlush()) {
            return HandRank.ROYAL_FLUSH;
        }
        if (isStraightFlush()) {
            return HandRank.STRAIGHT_FLUSH;
        }
        if (isFourOfAKind()) {
            return HandRank.FOUR_OF_A_KIND;
        }
        if (isFullHouse()) {
            return HandRank.FULL_HOUSE;
        }
        if (isFlush()) {
            return HandRank.FLUSH;
        }
        if (isStraight()) {
            return HandRank.STRAIGHT;
        }
        if (isThreeOfAKind()) {
            return HandRank.THREE_OF_A_KIND;
        }
        if (isTwoPairs()) {
            return HandRank.TWO_PAIRS;
        }
        if (isPair()) {
            return HandRank.PAIR;
        }
        return HandRank.HIGH_CARD;
    }

    public int replaceCards(Deck deck, List<Integer> oneBasedPositions) {
        if (!hasFiveCards()) {
            throw new CardException("Can only replace cards for a complete five-card hand.");
        }

        Set<Integer> uniquePositions = new TreeSet<>(oneBasedPositions);
        for (Integer position : uniquePositions) {
            if (position == null || position < 1 || position > MAX_HAND_SIZE) {
                throw new CardException("Card positions must be between 1 and 5.");
            }
        }

        for (Integer oneBasedPosition : uniquePositions) {
            cards.set(oneBasedPosition - 1, deck.deal());
        }
        return uniquePositions.size();
    }

    /**
     * Tests whether all five cards share the same suit.
     *
     * @return true if this hand is a flush
     */
    public boolean isFlush() {
        return hasFiveCards() &&
                cards.stream().map(Card::getSuit).distinct().count() == 1;
    }

    /**
     * Tests whether all five cards form a consecutive rank sequence.
     *
     * @return true if this hand is a straight (including A-2-3-4-5 and T-J-Q-K-A)
     */
    public boolean isStraight() {
        if (!hasFiveCards()) {
            return false;
        }

        List<Integer> rankOrdinals = cards.stream()
                .map(card -> card.getRank().ordinal())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        if (rankOrdinals.size() != MAX_HAND_SIZE) {
            return false;
        }

        if (isConsecutive(rankOrdinals)) {
            return true;
        }

        if (!rankOrdinals.contains(Card.Rank.ACE.ordinal())) {
            return false;
        }

        List<Integer> aceHighOrdinals = rankOrdinals.stream()
                .map(value -> value == Card.Rank.ACE.ordinal() ? Card.Rank.values().length : value)
                .sorted()
                .collect(Collectors.toList());
        return isConsecutive(aceHighOrdinals);
    }

    private boolean hasFiveCards() {
        return size() == MAX_HAND_SIZE;
    }

    private HandType classifyByRank() {
        Map<Card.Rank, Long> frequencies = cards.stream()
                .collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));

        long maxCount = frequencies.values().stream().mapToLong(Long::longValue).max().orElse(0);
        long pairCount = countMatchingFrequencies(frequencies, count -> count == 2L);

        if (maxCount == 4) {
            return HandType.FOUR_OF_A_KIND;
        }
        if (maxCount == 3 && pairCount == 1) {
            return HandType.FULL_HOUSE;
        }
        if (maxCount == 3) {
            return HandType.THREE_OF_A_KIND;
        }
        if (pairCount == 2) {
            return HandType.TWO_PAIRS;
        }
        if (pairCount == 1) {
            return HandType.PAIR;
        }
        return HandType.HIGH_CARD;
    }

    private long countMatchingFrequencies(
            Map<Card.Rank, Long> frequencies,
            Predicate<Long> matcher
    ) {
        return frequencies.values().stream().filter(matcher).count();
    }

    private boolean isConsecutive(List<Integer> values) {
        for (int i = 1; i < values.size(); ++i) {
            if (values.get(i) - values.get(i - 1) != 1) {
                return false;
            }
        }
        return true;
    }
}
