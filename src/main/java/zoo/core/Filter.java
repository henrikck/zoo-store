package zoo.core;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Filter {

    public static List<Animal> sortAZ(List<Animal> animals) {
        return animals.stream()
                .sorted(Comparator.comparing(Animal::getSpecies))
                .collect(Collectors.toList());
    }

    public static List<Animal> sortZA(List<Animal> animals) {
        return animals.stream()
                .sorted((Comparator.comparing(Animal::getSpecies)).reversed())
                .collect(Collectors.toList());
    }

    public static List<Animal> sortPriceHighLow(List<Animal> animals) {
        return animals.stream()
                .sorted((a1, a2) -> Integer.valueOf(a2.getPrice()) - Integer.valueOf(a1.getPrice()))
                .collect(Collectors.toList());
    }

    public static List<Animal> sortPriceLowHigh(List<Animal> animals) {
        return animals.stream()
                .sorted((a1, a2) -> Integer.valueOf(a1.getPrice()) - Integer.valueOf(a2.getPrice()))
                .collect(Collectors.toList());
    }

}
