package myhome.steps;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import myhome.constants.ApiEndpoint;
import myhome.pojo.CourierCreateRequest;
import myhome.pojo.CourierLoginResponse;
import myhome.pojo.CourierLoginRequest;
import io.qameta.allure.Step;

import static io.restassured.RestAssured.given;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.ValidatableResponse;


public class CourierSteps {

public static RequestSpecification requestSpecification() {
    return given().log().all()
            .contentType(ContentType.JSON)
            .baseUri(ApiEndpoint.BASE_URL);
}

@Step("Создание нового курьера")
public ValidatableResponse courierCreate(CourierCreateRequest courierCreateRequest){
        return requestSpecification()
                .body(courierCreateRequest)
                .post(ApiEndpoint.COURIER_CREATE_POST)
                .then();

}

@Step("Получение id курьера")
public ValidatableResponse courierLogin(CourierLoginRequest courierLoginRequest){
    return requestSpecification()
            .body(courierLoginRequest)
            .when()
            .post(ApiEndpoint.LOGIN_COURIER_POST)
            .then();
}

@Step("Логин курьера, получение ID, удаление курьера")
    public void courierLoginAndDelete(CourierLoginRequest courierLoginAndDelete){
    ValidatableResponse response = courierLogin(courierLoginAndDelete);
    Response actualResponse = response.extract().response();
    CourierLoginResponse courierLoginResponse = actualResponse.as(CourierLoginResponse.class);
    int courierId = courierLogin(courierLoginAndDelete)
            .extract()
            .as(CourierLoginResponse.class)
            .getId();
    courierDelete(courierId);
}

    @Step("Удаление курьера")
    public void courierDelete(int courierId){
            requestSpecification()
            .pathParams("id", courierId)
            .delete(ApiEndpoint.DELETE_COURIER)
            .then()
            .log().ifError()
            .assertThat()
            .statusCode(200);
}

}
