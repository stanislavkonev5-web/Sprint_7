package tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Order;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import service.OrderClient;
import service.OrderGenerator;

import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderParamTests {

    private OrderClient orderClient;
    private final List<String> color;

    public CreateOrderParamTests(List<String> color) {
        this.color = color;
    }

    @Parameterized.Parameters(name = "Тест с цветом: {0}")
    public static Object[][] data() {
        return new Object[][]{
                {List.of("BLACK")},
                {List.of("GREY")},
                {List.of("BLACK", "GREY")},
                {List.of()}
        };
    }

    @Before
    public void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    @Description("Можно указать BLACK, GREY, оба цвета или не указать вовсе. Ответ содержит track")
    public void createOrderWithDifferentColorsTest() {
        Order order = OrderGenerator.randomOrder(color);
        Response response = orderClient.create(order);

        response.then().assertThat()
                .statusCode(SC_CREATED)
                .and().body("track", notNullValue());
    }
}
