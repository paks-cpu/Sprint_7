package myhome.steps;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import myhome.constants.ApiEndpoint;
import myhome.pojo.OrderCreateRequest;

import static io.restassured.RestAssured.given;
import static myhome.constants.ApiEndpoint.CREATE_ORDERS_POST;

public class OrderSteps {

    public static RequestSpecification requestSpecification() {
        return given().log().all()
                .contentType(ContentType.JSON)
                .baseUri(ApiEndpoint.BASE_URL);
    }

    @Step("Создание нового заказа")
    public ValidatableResponse orderCreate(OrderCreateRequest orderCreateRequest) {
        return requestSpecification()
                .body(orderCreateRequest)
                .post(CREATE_ORDERS_POST)
                .then();
    }

}
