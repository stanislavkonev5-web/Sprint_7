package tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import service.CourierClient;
import service.CourierGenerator;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;

public class CreateCourierTests {

    private CourierClient courierClient;
    private int courierId;

    private static final String ERROR_MESSAGE_MISSING_DATA = "Недостаточно данных для создания учетной записи";
    private static final String ERROR_MESSAGE_DUPLICATE_LOGIN = "Этот логин уже используется";

    @Before
    public void setUp(){
        courierClient = new CourierClient();
    }

    @After
    public void tearDown(){
        if (courierId != 0){
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Курьера можно создать. Возвращается код 201 и {ok: true}")
    public void courierCanBeCreatedTest(){
        Courier courier = CourierGenerator.randomCourier();
        Response response = courierClient.create(courier);

        response.then().assertThat()
                .statusCode(SC_CREATED)
                .and().body("ok", is(true));

        courierId = courierClient.login(new CourierCredentials(courier.getLogin(), courier.getPassword()))
                .path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("При попытке создать курьера с существующим логином возвращается 409 Conflict")
    public void cannotCreateDuplicateCourierTest(){
        Courier courier = CourierGenerator.randomCourier();
        courierClient.create(courier);
        Response response = courierClient.create(courier);

        response.then().assertThat()
                .statusCode(SC_CONFLICT)
                .and().body("message", equalTo(ERROR_MESSAGE_DUPLICATE_LOGIN));

        courierId = courierClient.login(new CourierCredentials(courier.getLogin(), courier.getPassword()))
                .path("id");
    }
    @Test
    @DisplayName("Создание курьера с отсутствующим полем login")
    @Description("При попытке создать курьера без логина возвращается ошибка 400 Bad request")
    public void createCourierWithoutLoginTest() {
        Courier courier = CourierGenerator.randomCourier().withLogin(null);
        Response response = courierClient.create(courier);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_MISSING_DATA));
    }
    @Test
    @DisplayName("Создание курьера с отсутствующим полем password")
    @Description("При попытке создать курьера без пароля возвращается ошибка 400 Bad request")
    public void createCourierWithoutPasswordTest() {
        Courier courier = CourierGenerator.randomCourier().withPassword(null);
        Response response = courierClient.create(courier);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_MISSING_DATA));
    }

    @Test
    @DisplayName("Создание курьера без логина и пароля")
    @Description("При попытке создать курьера без обоих обязательных полей возвращается ошибка 400 Bad request")
    public void createCourierWithoutLoginAndPasswordTest() {
        Courier courier = CourierGenerator.randomCourier()
                .withLogin(null)
                .withPassword(null);
        Response response = courierClient.create(courier);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_MISSING_DATA));
    }

}

