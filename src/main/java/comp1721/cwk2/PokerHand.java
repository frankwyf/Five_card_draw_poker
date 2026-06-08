package comp1721.cwk2;



import java.util.Comparator;
import java.util.LinkedList;


// Implement PokerHand class here
public class PokerHand extends CardCollection{
    private String hand="";
    //default constructor
    PokerHand(){}
    //constructor that specifies the cards
    PokerHand(String card) throws CardException{
        hand=card;
        cards=new LinkedList<>();
        String[] everycard = card.split(" ");
        if (everycard.length > 5){
            throw new CardException("Too many cards!");
        }
        else {
            //check whether there is any repeated cards
            for (String sub: everycard) {
                Card add = new Card(sub);
                cards.add(add);
            }
        }
    }
    //return cards representation
    @Override
    public String toString(){
        StringBuilder out= new StringBuilder();
        if (!cards.isEmpty()) {
            for (Card c : cards) {
                out.append(c.toString()).append(" ");
            }
            out = new StringBuilder(out.substring(0, out.length() - 1));
        }
        return out.toString();

    }
    //size and discard methods
    public int size(){return super.size();}
    public void discard(){
        if (!this.isEmpty()){
            super.discard();
        }
        else {
            throw new CardException("Illegal to discard an empty Poker hand!");
        }
    }
    //empty a specific deck of cards and return each of them
    public void discardTo(Deck giveback){
        if (!this.isEmpty()) {
            giveback.cards.addAll(cards);
            cards.clear();
            giveback.sort();
        }
        else {
            throw new CardException("Illegal to discard an empty Poker hand!");
        }
    }
    //override the add method to deal with special situation
    @Override
    public void add(Card card) {
        if (cards.size() == 5){
            throw new CardException("Full hand! Can't be add any more.");
        }
        //check for duplicate cards
        if (hand.contains(card.toString())){
            throw new CardException("Adding a duplicate card to a hand");
        }
        cards.add(card);
    }

    //prepare poker hand to be checked
    public boolean checkLength(){
        return cards.size() == 5;
    }
    public int [] prepare(){
        int pair=0;
        int i;
        int x=0;
        int y=0;
        int z=0;
        int three=0;
        for (Card candidate:cards){
            i=0;
            for (Card compare:cards){
                if (candidate.getRank()==compare.getRank()){
                    i+=1;
                }
            }
            //a same card will be found match twice
            if (i == 2 || i == 4){pair+=1;}
            if (i == 3){three+=1;}
            //or we should check whether the remaining three card are from three different ranks
            else {
                if(x==0){x+=1;}
                else if(y==0){y+=1;}
                else if(z==0){z+=1;}
            }
        }
        return new int[]{pair,x,y,z,three};
    }

    /* predication methods to check that whether a hand is one of the specific type as it is named.
       Count through the whole poker hand first, then decided the type of the hand*/

    public boolean isPair(){
        if (checkLength()){
            return prepare()[0] == 2 && prepare()[1] == 1 && prepare()[2] == 1 && prepare()[3] == 1;
        }
        else {return false;}
    }

    public boolean isTwoPairs(){
        if (checkLength()){
            return prepare()[0] == 4 && prepare()[1] == 1;
        }
        else {return false;}
    }

    public boolean isFourOfAKind(){
        if (checkLength()){
            return prepare()[0] == 4 && prepare()[1] == 1;
        }
        else {return false;}
    }

    public boolean isThreeOfAKind(){
        if (checkLength()){
            return prepare()[1] == 1 && prepare()[2] == 1 && prepare()[4] == 3 && !isFullHouse();
        }
        else {return false;}
    }

    public boolean isFullHouse(){
        if (checkLength()){
            int i;
            int sameRank=0;
            for (Card every:cards){
                i=0;
                for (Card compare:cards){
                    if (every.getRank()==compare.getRank()){
                        i+=1;
                    }
                    if (i==2 || i==3){
                        sameRank+=1;
                    }
                }
            }
            return sameRank == 14;
        }
        else {return false;}
    }

    //check if all the five cards are in the same suit
    public boolean isFlush(){
        if (checkLength()){
            for (Card every:cards){
                for (Card compare:cards){
                    if (every.getSuit() != compare.getSuit()){
                        return false;
                    }
                }
            }
            return true;
        }
        else{return false;}
    }


    public boolean isStraight(){
        if (checkLength()){
            //first, we need to re-arrange the order of the hand
            cards.sort(new Comparator<Card>() {
                @Override
                public int compare(Card o1, Card o2) {
                    Card.Rank rank1=o1.getRank();
                    Card.Rank rank2=o2.getRank();
                    return rank1.compareTo(rank2);
                }
            });
            //a sorted sequence should have every element increase by one
            for (int i = 4; i > 0 ; i--){
                if (cards.get(i).getRank().ordinal() - cards.get(i-1).getRank().ordinal() != 1){
                    //however, for Ace-High, a recursive should be considered
                    if (cards.get(4).getRank() == Card.Rank.KING){
                        //compare the smallest to the end of one rank round
                        return cards.get(0).getRank() == Card.Rank.ACE;
                    }
                    //otherwise, this can't be a straight
                    else {return false;}
                }
            }
            return true;
        }
        else {return false;}
    }
}