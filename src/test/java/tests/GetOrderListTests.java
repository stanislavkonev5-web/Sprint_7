package tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import service.OrderClient;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.*;

public class GetOrderListTests {

    private  OrderClient orderClient;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Эндпоинт возвращает объект, содержащий список заказов. Код 200")
    public void getOrderListTest() {
        Response response = orderClient.getOrderList();

        response.then().assertThat()
                .statusCode(SC_OK)
                .and().body("orders", notNullValue())
                .and().body("orders", is(instanceOf(java.util.List.class)));
    }
}
