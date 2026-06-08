package comp1721.cwk2;

import java.util.Collections;

// Implement Deck class here
public class Deck extends CardCollection{
    //default constructor that creates deck
    Deck(){
        for (int i = 0;i < Card.Suit.values().length;i++){
            for (int j = 0;j < Card.Rank.values().length;j++){
                cards.add(new Card(Card.Rank.values()[j],Card.Suit.values()[i]));
            }
        }
    }
    //size method that returns the number of cards in the deck
    public int size(){return super.size();}
    //check if the deck is empty or not
    public boolean isEmpty(){return super.isEmpty();}
    //check if the deck contains a certain card
    public boolean contains(Card check) throws CardException{
        return super.contains(check);
    }
    //clean the deck
    public void discard(){
        if (!this.isEmpty()){
            super.discard();
        }
        else {
            throw new CardException("Illegal to discard an empty Deck!");
        }
    }
    //remove the first card in deck and returns it
    public Card deal(){
        if (!this.isEmpty()){
            Card delete = cards.get(0);
            cards.remove(0);
            return delete;
        }
        else {
            throw new CardException("Deck is empty! Can't deal a card!");
        }
    }
    //rearrange the cards in the deck randomly
    public void shuffle(){Collections.shuffle(cards);}
}
