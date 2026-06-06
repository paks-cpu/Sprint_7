import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static myhome.constants.ApiEndpoint.BASE_URL;
import static myhome.constants.ApiEndpoint.LIST_ORDERS_GET;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;

public class GetOrdersListTest {

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка удачного получения списка заказов")
    public void getOrdersListTest(){
        given().log().all()
                .baseUri(BASE_URL)
                .get(LIST_ORDERS_GET)
                .then()
                .statusCode(200)
                .assertThat()
                .body("orders", hasSize(greaterThan(0)));
    }
}
