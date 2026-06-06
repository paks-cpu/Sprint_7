import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import myhome.pojo.*;
import myhome.steps.OrderSteps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.List;

import static org.hamcrest.CoreMatchers.instanceOf;

@RunWith(Parameterized.class)
public class CreateOrderTest {

    private final List<String> color;

    public CreateOrderTest(List<String> color) {
        this.color = color;
    }

@Parameterized.Parameters (name = "Цвет самоката - {0}")
    public static Object[][] dataGen(){
        return new Object[][] {
                { List.of("BLACK", "GREY") },
                { List.of("BLACK") },
                { List.of("GREY") },
                { List.of() }
        };
}

@Test
@DisplayName("Создание заказа")
@Description("Успешное создание заказа с помощью параметризации")
    public void createOrderTest(){
        OrderCreateRequest orderCreateRequest = new OrderCreateRequest(color);
        OrderSteps orderSteps = new OrderSteps();

        orderSteps.orderCreate(orderCreateRequest)
                .assertThat()
                .body("track", instanceOf(Integer.class))
                .and()
                .statusCode(201);
}
}
