package comp1721.cwk2;

import java.util.Collections;

/**
 * Representation of a standard 52-card deck.
 */
public class Deck extends CardCollection {

    /**
     * Creates a deck in deterministic order: suit first, then rank.
     */
    public Deck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                add(new Card(rank, suit));
            }
        }
    }

    /**
     * Discards all cards from this deck.
     *
     * @throws CardException if the deck is already empty
     */
    @Override
    public void discard() {
        if (isEmpty()) {
            throw new CardException("Illegal to discard an empty deck.");
        }
        super.discard();
    }

    /**
     * Deals the top card from the deck.
     *
     * @return The dealt card
     * @throws CardException if the deck is empty
     */
    public Card deal() {
        if (isEmpty()) {
            throw new CardException("Deck is empty, cannot deal a card.");
        }
        return cards.remove(0);
    }

    /**
     * Shuffles the deck randomly.
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }
}
