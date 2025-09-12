package zoo.core;

public class Cart {

    private int numberOfLions;
    private int numberOfTigers;

    public int getNumberOfLions() {
        return numberOfLions;
    }

    public int getNumberOfTigers() {
        return numberOfTigers;
    }

    public void addLion() {
        numberOfLions += 1;
    }

    public void addTiger() {
        numberOfTigers += 1;
    }
    public void resetCart() {
        numberOfLions = 0;
        numberOfTigers = 0;
    }

    public String getTotal() {
        return String.valueOf(numberOfLions * 500 + numberOfTigers * 600);
    }
}
