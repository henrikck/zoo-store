package zoo.core;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Filter {

    /**
     * Sorts the list of animals alphabetically from A to Z by species name.
     *
     * @param animals the list of animals to sort
     * @return a new list of animals sorted A–Z
     */
    public static List<Animal> sortAZ(List<Animal> animals) {
        return animals.stream()
                .sorted(Comparator.comparing(Animal::getSpecies))
                .collect(Collectors.toList());
    }

    /**
     * Sorts the list of animals alphabetically from Z to A by species name.
     *
     * @param animals the list of animals to sort
     * @return a new list of animals sorted Z–A
     */
    public static List<Animal> sortZA(List<Animal> animals) {
        return animals.stream()
                .sorted((Comparator.comparing(Animal::getSpecies)).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Sorts the list of animals by price in descending order (highest first).
     *
     * @param animals the list of animals to sort
     * @return a new list of animals sorted by price high–low
     */
    public static List<Animal> sortPriceHighLow(List<Animal> animals) {
        return animals.stream()
                .sorted((a1, a2) -> Integer.valueOf(a2.getPrice()) - Integer.valueOf(a1.getPrice()))
                .collect(Collectors.toList());
    }

    /**
     * Sorts the list of animals by price in ascending order (lowest first).
     *
     * @param animals the list of animals to sort
     * @return a new list of animals sorted by price low–high
     */
    public static List<Animal> sortPriceLowHigh(List<Animal> animals) {
        return animals.stream()
                .sorted((a1, a2) -> Integer.valueOf(a1.getPrice()) - Integer.valueOf(a2.getPrice()))
                .collect(Collectors.toList());
    }

}
