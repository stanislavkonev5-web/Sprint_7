package service;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Order;

import static io.restassured.RestAssured.given;

public class OrderClient {
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String ORDERS_ENDPOINT = "/api/v1/orders";

    @Step("Создание заказа с цветами: {0.color}")
    public Response create(Order order) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(order)
                .when()
                .post(ORDERS_ENDPOINT);
    }

    @Step("Получение списка заказов")
    public Response getOrderList() {
        return given()
                .baseUri(BASE_URL)
                .when()
                .get(ORDERS_ENDPOINT);
    }
}
