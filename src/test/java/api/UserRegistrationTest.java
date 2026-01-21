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

@DisplayName("Тесты API регистрации пользователя")
public class UserRegistrationTest {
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
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации пользователя с валидными данными")
    public void testCreateUniqueUser() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        System.out.println("Тестируем создание пользователя с email: " + user.getEmail());

        Response response = ApiClient.registerUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));

        String token = response.path("accessToken");
        System.out.println("Получен токен: " + (token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null"));
        assertNotNull("Access token должен быть получен", token);

        // Добавление токена в список для удаления в tearDown()
        createdUserTokens.add(token);
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверка ошибки при попытке регистрации уже существующего пользователя")
    public void testCreateDuplicateUser() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Создание пользователя
        Response firstResponse = ApiClient.registerUser(user);
        String token = firstResponse.path("accessToken");
        createdUserTokens.add(token);

        // Попытка создать того же пользователя снова
        Response secondResponse = ApiClient.registerUser(user);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Проверка ошибки при регистрации пользователя без email")
    public void testCreateUserWithoutEmail() {
        User user = new User();
        user.setPassword("password123");
        user.setName("Test User");

        Response response = ApiClient.registerUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Проверка ошибки при регистрации пользователя без пароля")
    public void testCreateUserWithoutPassword() {
        User user = new User();
        user.setEmail(ApiClient.generateUniqueEmail());
        user.setName("Test User");

        Response response = ApiClient.registerUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Проверка ошибки при регистрации пользователя без имени")
    public void testCreateUserWithoutName() {
        User user = new User();
        user.setEmail(ApiClient.generateUniqueEmail());
        user.setPassword("password123");

        Response response = ApiClient.registerUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}