import myhome.steps.CourierSteps;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import jdk.jfr.Description;
import myhome.pojo.CourierLoginRequest;
import myhome.pojo.CourierLoginResponse;

import static org.hamcrest.CoreMatchers.equalTo;
import myhome.pojo.CourierCreateRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

@DisplayName("Тесты создания курьера")
public class CreateCourierTest {

private CourierSteps courierSteps;
private Integer createdCourierId;

    @Before
    public void setUp(){
        courierSteps = new CourierSteps();
        createdCourierId = null;
    }

    @After
    public void tearDown() {
        if (createdCourierId != null) {
            courierSteps.courierDelete(createdCourierId);
        }
    }

@Test
@DisplayName("Создание нового курьера")
@Description("Проверка получения 201 при создании курьера с валидными данными")
public void createNewCourierTest(){
        String login = "courier_" + UUID.randomUUID().toString().substring(0, 8);
        String password = "password123";
        String firstName = "First name " + UUID.randomUUID().toString().substring(0, 4);

    CourierCreateRequest request = new CourierCreateRequest(login, password, firstName);

    Response response = courierSteps.courierCreate(request)
            .statusCode(201)
            .body("ok", equalTo(true))
            .extract().response();

    createdCourierId = response.path("id");

    CourierLoginRequest loginRequest = new CourierLoginRequest(login, password);
    ValidatableResponse loginResponse = courierSteps.courierLogin(loginRequest);
    int courierIdFromLogin = courierSteps.courierLogin(loginRequest)
            .extract()
            .as(CourierLoginResponse.class)
            .getId();
}

@Test
@DisplayName("Создание друх одинаковых курьеров")
@Description("Проверка получения ошибки 409 при попытке создать двух одинаковых курьеров")
public void createNewIdenticalCourier(){
        String login = "courier_" + UUID.randomUUID().toString().substring(0, 8);
        String password = "password123";
        String firstName = "First name " + UUID.randomUUID().toString().substring(0, 4);

        CourierCreateRequest request = new CourierCreateRequest(login, password, firstName);

        Response createResponse = courierSteps.courierCreate(request)
                .statusCode(201)
                .body("ok", equalTo(true))
                .extract().response();

        createdCourierId = createResponse.path("id");

        courierSteps.courierCreate(request)
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
}

@Test
@DisplayName("Создание курьера без обязательного поля login")
@Description("Проверка получения ошибки 400 на попытку создать курьера без указания login")
    public void createNewCourierNoRequiredFieldLogin() {
        String password = "password123";
        String firstName = "First name " + UUID.randomUUID().toString().substring(0, 4);

        CourierCreateRequest courierCreateRequest = new CourierCreateRequest(null, password, firstName);

    courierSteps.courierCreate(courierCreateRequest)
            .statusCode(400)
            .assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля password")
    @Description("Проверка получения ошибки 400 на попытку создать курьера без указания password")
    public void createNewCourierNoRequiredFieldPassword() {
        String login = "courier_" + UUID.randomUUID().toString().substring(0, 8);
        String firstName = "First name " + UUID.randomUUID().toString().substring(0, 4);

        CourierCreateRequest courierCreateRequest = new CourierCreateRequest(login, null, firstName);

        courierSteps.courierCreate(courierCreateRequest)
                .statusCode(400)
                .assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}

