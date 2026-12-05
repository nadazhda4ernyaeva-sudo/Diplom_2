import client.UserClient;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import model.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.UUID;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class UserCreateMissingFieldTest {

    private final User user;
    private UserClient userClient;

    public UserCreateMissingFieldTest(String testCaseName, User user) {
        this.user = user;
    }

    @Parameterized.Parameters(name = "{0}")
    public static Object[][] getTestData() {
        String email = "stellar_" + UUID.randomUUID() + "@yandex.ru";
        return new Object[][]{
                {"Без поля email", new User(null, "Pass12345!", "SpaceExplorer")},
                {"Без поля password", new User(email, null, "SpaceExplorer")},
                {"Без поля name", new User(email, "Pass12345!", null)},
                {"С пустым полем email", new User("", "Pass12345!", "SpaceExplorer")},
                {"С пустым полем password", new User(email, "", "SpaceExplorer")},
                {"С пустым полем name", new User(email, "Pass12345!", "")}
        };
    }

    @Before
    public void setUp() {
        userClient = new UserClient();
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля возвращает 403 Forbidden")
    public void createUserWithoutRequiredFieldReturnsForbidden() {
        ValidatableResponse response = userClient.register(user);

        response.statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
