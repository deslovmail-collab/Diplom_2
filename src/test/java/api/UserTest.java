package api;

import api.helpers.ApiClient;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

@DisplayName("Тесты API пользователя")
public class UserTest {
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

        createdUserTokens.add(token);
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void testCreateDuplicateUser() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Сначала создаем пользователя
        Response firstResponse = ApiClient.registerUser(user);
        String token = firstResponse.path("accessToken");
        createdUserTokens.add(token);

        // Пытаемся создать того же пользователя снова
        Response secondResponse = ApiClient.registerUser(user);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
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

    @Test
    @DisplayName("Вход под существующим пользователем")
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

    @Test
    @DisplayName("Получение данных пользователя с авторизацией")
    public void testGetUserWithAuth() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Регистрируем пользователя
        Response registerResponse = ApiClient.registerUser(user);
        String token = registerResponse.path("accessToken");
        createdUserTokens.add(token);

        // Получаем данные пользователя
        Response userResponse = ApiClient.getUser(token);

        userResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Получение данных пользователя без авторизации")
    public void testGetUserWithoutAuth() {
        Response response = ApiClient.getUser("");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Обновление данных пользователя с авторизацией")
    public void testUpdateUserWithAuth() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Регистрируем пользователя
        Response registerResponse = ApiClient.registerUser(user);
        String token = registerResponse.path("accessToken");
        createdUserTokens.add(token);

        // Обновляем данные
        User updatedUser = new User();
        updatedUser.setEmail("updated_" + user.getEmail());
        updatedUser.setName("Updated Name");

        Response updateResponse = io.restassured.RestAssured.given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(updatedUser)
                .when()
                .patch("https://stellarburgers.education-services.ru/api/auth/user");

        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedUser.getEmail().toLowerCase()))
                .body("user.name", equalTo(updatedUser.getName()));
    }

    @Test
    @DisplayName("Выход пользователя из системы")
    public void testUserLogout() {
        User user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        // Регистрируем пользователя
        Response registerResponse = ApiClient.registerUser(user);
        String token = registerResponse.path("accessToken");
        createdUserTokens.add(token);

        // Получаем refreshToken
        String refreshToken = registerResponse.path("refreshToken");
        assertNotNull("Refresh token должен быть получен", refreshToken);

        // Выходим из системы
        Response logoutResponse = io.restassured.RestAssured.given()
                .contentType("application/json")
                .body("{\"token\": \"" + refreshToken + "\"}")
                .when()
                .post("https://stellarburgers.education-services.ru/api/auth/logout");

        logoutResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", equalTo("Successful logout"));
    }
}