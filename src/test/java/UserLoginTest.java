import client.UserClient;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserLoginTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        String uniqueEmail = "login_" + UUID.randomUUID() + "@yandex.ru";
        user = new User(uniqueEmail, "Pass12345!", "GalacticTester");

        ValidatableResponse registerResponse = userClient.register(user);
        accessToken = registerResponse.extract().path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void loginExistingUserReturnsOk() {
        User loginCredentials = new User(user.getEmail(), user.getPassword());

        ValidatableResponse response = userClient.login(loginCredentials);

        response.statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void loginWithWrongPasswordReturnsUnauthorized() {
        User wrongPasswordUser = new User(user.getEmail(), "WrongPassword999");

        ValidatableResponse response = userClient.login(wrongPasswordUser);

        response.statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void loginWithWrongEmailReturnsUnauthorized() {
        User wrongEmailUser = new User("non_existent_" + UUID.randomUUID() + "@yandex.ru", user.getPassword());

        ValidatableResponse response = userClient.login(wrongEmailUser);

        response.statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
