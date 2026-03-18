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
import static org.hamcrest.CoreMatchers.*;

public class LoginCourierTests {

    private CourierClient courierClient;
    private int courierId;
    private Courier courier;

    private static final String ERROR_MESSAGE_NOT_ENOUGH_DATA = "Недостаточно данных для входа";
    private static final String ERROR_MESSAGE_NOT_FOUND = "Учетная запись не найдена";

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        courier = CourierGenerator.randomCourier();
        courierClient.create(courier);
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Курьер может авторизоваться. Возвращается 200 OK и id")
    public void courierCanLoginTest() {
        CourierCredentials credentials = CourierCredentials.getCredentialsFromCourier(courier);
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_OK)
                .and().body("id", notNullValue());

        courierId = response.path("id");
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    @Description("Система вернет ошибку 404, если пароль неверный")
    public void loginWithWrongPasswordTest() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), "wrong_pass_789");
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_NOT_FOUND)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_FOUND));

    }

    @Test
    @DisplayName("Авторизация с неверным логином")
    @Description("Система вернет ошибку 404, если логин указан неверно")
    public void loginWithWrongLoginTest() {
        CourierCredentials credentials = new CourierCredentials("wrong_login_456", courier.getPassword());
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_NOT_FOUND)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_FOUND));
    }

    @Test
    @DisplayName("Авторизация без логина")
    @Description("Если поле login пустое, запрос возвращает ошибку 400")
    public void loginWithoutLoginTest() {
        CourierCredentials credentials = new CourierCredentials(null, courier.getPassword());
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_ENOUGH_DATA));
    }

    @Test
    @DisplayName("Авторизация без пароля")
    @Description("Если поле password пустое, запрос возвращает ошибку 400")
    public void loginWithoutPasswordTest() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), null);
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_ENOUGH_DATA));
    }

    @Test
    @DisplayName("Авторизация без логина и пароля")
    @Description("Если оба поля пустые, возвращается ошибка 400")
    public void loginWithoutLoginAndPasswordTest() {
        CourierCredentials credentials = new CourierCredentials(null, null);
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_ENOUGH_DATA));
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем")
    @Description("Запрос под случайными данными возвращает ошибку 404")
    public void loginWithNonExistentCourierTest() {
        CourierCredentials credentials = new CourierCredentials("random_user_ree", "random_pass_ffs");
        Response response = courierClient.login(credentials);

        response.then().assertThat()
                .statusCode(SC_NOT_FOUND)
                .and().body("message", equalTo(ERROR_MESSAGE_NOT_FOUND));
    }

}
