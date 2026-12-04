import client.OrderClient;
import client.UserClient;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import model.Order;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

    private OrderClient orderClient;
    private UserClient userClient;
    private String accessToken;
    private List<String> validIngredients;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        userClient = new UserClient();

        // Получаем актуальные ID ингредиентов с сервера
        List<String> allIds = orderClient.getIngredients()
                .statusCode(SC_OK)
                .extract()
                .path("data._id");
        validIngredients = allIds.subList(0, 2);

        // Регистрируем тестового пользователя для заказов с авторизацией
        String uniqueEmail = "order_" + UUID.randomUUID() + "@yandex.ru";
        User user = new User(uniqueEmail, "Pass12345!", "BurgerBuyer");
        accessToken = userClient.register(user)
                .extract()
                .path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredientsReturnsOk() {
        Order order = new Order(validIngredients);

        ValidatableResponse response = orderClient.createOrderWithAuth(order, accessToken);

        response.statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    public void createOrderWithoutAuthWithIngredientsReturnsOk() {
        Order order = new Order(validIngredients);

        ValidatableResponse response = orderClient.createOrderWithoutAuth(order);

        response.statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов")
    public void createOrderWithAuthWithoutIngredientsReturnsBadRequest() {
        Order emptyOrder = new Order(Collections.emptyList());

        ValidatableResponse response = orderClient.createOrderWithAuth(emptyOrder, accessToken);

        response.statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации и без ингредиентов")
    public void createOrderWithoutAuthAndWithoutIngredientsReturnsBadRequest() {
        Order emptyOrder = new Order(Collections.emptyList());

        ValidatableResponse response = orderClient.createOrderWithoutAuth(emptyOrder);

        response.statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashReturnsServerError() {
        Order invalidOrder = new Order(List.of("invalid_ingredient_hash_12345"));

        ValidatableResponse response = orderClient.createOrderWithAuth(invalidOrder, accessToken);

        response.statusCode(SC_INTERNAL_SERVER_ERROR);
    }
}
