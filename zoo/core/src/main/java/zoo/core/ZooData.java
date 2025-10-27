package zoo.core;

import java.util.List;

public class ZooData {

    private int totalSum;
    private List<Animal> animals;

    public ZooData(int totalSum, List<Animal> animals) {
        this.totalSum = totalSum;
        this.animals = animals;
    }

    public int getTotalSum() {
        return totalSum;
    }

    public List<Animal> getAnimals() {
        return animals;
    }

    @Override
    public String toString() {
        return "ZooData{" +
                "totalSum=" + totalSum +
                ", animals=" + animals +
                '}';
    }
}
