import client.UserClient;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserCreateTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        String uniqueEmail = "stellar_" + UUID.randomUUID() + "@yandex.ru";
        user = new User(uniqueEmail, "Pass12345!", "SpaceExplorer");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserReturnsOk() {
        ValidatableResponse response = userClient.register(user);

        accessToken = response.extract().path("accessToken");

        response.statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    public void createExistingUserReturnsForbidden() {
        ValidatableResponse firstResponse = userClient.register(user);
        accessToken = firstResponse.extract().path("accessToken");

        ValidatableResponse secondResponse = userClient.register(user);

        secondResponse.statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }
}
