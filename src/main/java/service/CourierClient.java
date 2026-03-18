package service;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;

import static io.restassured.RestAssured.given;

public class CourierClient {
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_ENDPOINT = "/api/v1/courier";
    private static final String LOGIN_ENDPOINT = "/api/v1/courier/login";
    private static final String DELETE_ENDPOINT = "/api/v1/courier/";

    @Step("Создание курьера с логином {0.login}")
    public Response create(Courier courier){
        return given().header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(courier)
                .when()
                .post(CREATE_ENDPOINT);
    }

    @Step("Логин курьера с логином {0.login}")
    public Response login(CourierCredentials courierCredentials){
        return given().header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(courierCredentials)
                .when()
                .post(LOGIN_ENDPOINT);

    }

    @Step("Удаление курьера с id{0}")
    public Response delete(int courierId){
        return given()
                .baseUri(BASE_URL)
                .when()
                .delete(DELETE_ENDPOINT + courierId);
    }
}
