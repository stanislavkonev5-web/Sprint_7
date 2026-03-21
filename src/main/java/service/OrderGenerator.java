package service;

import model.Order;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import static utils.RandomGenerator.randomNumeric;
import static utils.RandomGenerator.randomString;

public class OrderGenerator {

    public static Order randomOrder(List<String> color) {
        return new Order(
                randomString(8),
                randomString(10),
                randomString(15),
                randomNumeric(1),
                "+7" + randomNumeric(10),
                new Random().nextInt(30) + 1,
                LocalDate.now().plusDays(5).toString(),
                randomString(100),
                color
        );
    }
}
