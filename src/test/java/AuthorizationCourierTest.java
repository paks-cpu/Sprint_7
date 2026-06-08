import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import myhome.pojo.*;
import myhome.steps.CourierSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

public class AuthorizationCourierTest {

    private static String login;
    private static String password;
    private static String firstName;
    private Integer createdCourierId;
    private CourierSteps courierSteps;

    @Before
    public void setUp(){
        courierSteps = new CourierSteps();
        login = "courier_" + UUID.randomUUID().toString().substring(0, 8);
        password = "password123";
        firstName = "First Name " + UUID.randomUUID().toString().substring(0, 4);

        CourierCreateRequest courierCreateRequest = new CourierCreateRequest(login, password, firstName);
        Response createLoginResponse = courierSteps.courierCreate(courierCreateRequest)
                .statusCode(201)
                .body("ok", equalTo(true))
                .extract().response();

        CourierLoginRequest loginCourierRequest = new CourierLoginRequest(login, password);
        Response loginCourierResponse = courierSteps.courierLogin(loginCourierRequest)
                .statusCode(200)
                .extract().response();


        createdCourierId = loginCourierResponse.jsonPath().getInt("id");

    }

    @After
    public void tearDown(){
        CourierSteps courierSteps = new CourierSteps();
        if (createdCourierId != null) {
            courierSteps.courierDelete(createdCourierId);
        }
    }

    @Test
    @DisplayName("Авторизация курьера со всеми полями")
    @Description("Проверка удачной авторизации курьера со всеми валидными данными")
    public void authorizationCourierTest(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest(login, password);
        Response response = courierSteps.courierLogin(courierLoginRequest)
                .statusCode(200)
                .extract().response();

        CourierLoginResponse courierLoginResponse = response.as(CourierLoginResponse.class);
        Integer loginId = courierLoginResponse.getId();

        assertThat(loginId, equalTo(createdCourierId));
    }

    @Test
    @DisplayName("Авторизация курьера без логина и пароля")
    @Description("Проверка получения ошибки при попытке авторизации курьера без логина и пароля")
    public void authorizationCourierTestNotAllField(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest(null, null);
        courierSteps.courierLogin(courierLoginRequest)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"))
                .body("code", equalTo(400));
    }

    @Test
    @DisplayName("Авторизация курьера без пароля")
    @Description("Проверка получения ошибки при попытке авторизации курьера без обязательного поля пароль")
    public void authorizationCourierTestNotFieldPassword(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest(login, null);
        courierSteps.courierLogin(courierLoginRequest)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"))
                .body("code", equalTo(400));
    }

    @Test
    @DisplayName("Авторизация курьера без логина")
    @Description("Проверка получения ошибки при попытке авторизации курьера без обязательного поля логин")
    public void authorizationCourierTestNotFieldLogin(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest(null, password);
        courierSteps.courierLogin(courierLoginRequest)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"))
                .body("code", equalTo(400));
    }

    @Test
    @DisplayName("Авторизация курьера с незарегистрированным логином")
    @Description("Проверка получения ошибки при попытке авторизации курьера при вводе незарегистрированного логина")
    public void authorizationCourierTestNotRegisteredLogin(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest("notRegisteredCourier", password);
        courierSteps.courierLogin(courierLoginRequest)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"))
                .body("code", equalTo(404));
    }

    @Test
    @DisplayName("Авторизация курьера с неправильным паролем")
    @Description("Проверка получения ошибки при попытке авторизации курьера при вводе неправильного пароля")
    public void authorizationCourierTestUncorrectedPassword(){
        CourierLoginRequest courierLoginRequest = new CourierLoginRequest(login, "uncorrectedPassword");
        courierSteps.courierLogin(courierLoginRequest)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"))
                .body("code", equalTo(404));
    }
}
