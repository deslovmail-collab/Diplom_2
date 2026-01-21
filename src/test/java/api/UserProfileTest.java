package api;

import api.helpers.ApiClient;
import api.models.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

@DisplayName("Тесты API профиля пользователя")
public class UserProfileTest {
    private User user;
    private String accessToken;

    @Before
    public void setUpTest() {
        // Создание и регистрация пользователя для тестов
        user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        Response registerResponse = ApiClient.registerUser(user);
        registerResponse.then().statusCode(200);
        accessToken = registerResponse.path("accessToken");
        assertNotNull("Токен должен быть получен", accessToken);
    }

    @After
    public void tearDown() {
        // Удаление пользователя
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            Response deleteResponse = ApiClient.deleteUser(accessToken);
            if (deleteResponse != null) {
                System.out.println("Удаление пользователя: статус " + deleteResponse.statusCode());
            }
        }
    }

    @Test
    @DisplayName("Получение данных пользователя с авторизацией")
    @Description("Проверка получения данных пользователя с валидным токеном авторизации")
    public void testGetUserWithAuth() {
        // Получение данных пользователя
        Response userResponse = ApiClient.getUser(accessToken);

        userResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Получение данных пользователя без авторизации")
    @Description("Проверка ошибки при попытке получения данных пользователя без авторизации")
    public void testGetUserWithoutAuth() {
        Response response = ApiClient.getUser("");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Обновление данных пользователя с авторизацией")
    @Description("Проверка успешного обновления данных пользователя с валидным токеном")
    public void testUpdateUserWithAuth() {
        // Обновление данных
        User updatedUser = new User();
        updatedUser.setEmail("updated_" + user.getEmail());
        updatedUser.setName("Updated Name");

        Response updateResponse = given()
                .header("Authorization", accessToken)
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
}