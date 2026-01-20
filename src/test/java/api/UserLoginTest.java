package api;

import api.helpers.ApiClient;
import api.models.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

@DisplayName("Тесты API входа пользователя")
public class UserLoginTest {
    private List<String> createdUserTokens;

    @Before
    public void setUpTest() {
        createdUserTokens = new ArrayList<>();
    }

    @After
    public void tearDown() {
        for (String token : createdUserTokens) {
            if (token != null && !token.trim().isEmpty()) {
                Response deleteResponse = ApiClient.deleteUser(token);
                if (deleteResponse != null) {
                    System.out.println("Удаление пользователя: статус " + deleteResponse.statusCode());
                } else {
                    System.out.println("Не удалось получить ответ при удалении пользователя");
                }
            }
        }
        createdUserTokens.clear();
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    @Description("Проверка успешного входа с валидными учетными данными")
    public void testLoginWithValidCredentials() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Регистрируем пользователя
        Response registerResponse = ApiClient.registerUser(user);
        String token = registerResponse.path("accessToken");
        createdUserTokens.add(token);

        // Логинимся с теми же данными
        Response loginResponse = ApiClient.loginUser(user);

        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Вход с неверным email")
    @Description("Проверка ошибки при входе с неверным email")
    public void testLoginWithInvalidEmail() {
        User invalidUser = new User(
                "wrong@example.com",
                "password123",
                "Test User"
        );

        Response response = ApiClient.loginUser(invalidUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    @Description("Проверка ошибки при входе с неверным паролем")
    public void testLoginWithInvalidPassword() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Регистрируем пользователя
        Response registerResponse = ApiClient.registerUser(user);
        String token = registerResponse.path("accessToken");
        createdUserTokens.add(token);

        // Пытаемся залогиниться с неверным паролем
        User userWithWrongPassword = new User(
                user.getEmail(),
                "wrongpassword",
                user.getName()
        );

        Response loginResponse = ApiClient.loginUser(userWithWrongPassword);

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}