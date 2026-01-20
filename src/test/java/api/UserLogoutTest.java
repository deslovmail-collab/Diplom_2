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

@DisplayName("Тесты API выхода пользователя")
public class UserLogoutTest {
    private User user;
    private String accessToken;
    private String refreshToken;

    @Before
    public void setUpTest() {
        // Создаем и регистрируем пользователя для тестов
        user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        Response registerResponse = ApiClient.registerUser(user);
        registerResponse.then().statusCode(200);

        accessToken = registerResponse.path("accessToken");
        refreshToken = registerResponse.path("refreshToken");

        assertNotNull("Access токен должен быть получен", accessToken);
        assertNotNull("Refresh токен должен быть получен", refreshToken);
    }

    @After
    public void tearDown() {
        // Удаляем пользователя
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            Response deleteResponse = ApiClient.deleteUser(accessToken);
            if (deleteResponse != null) {
                System.out.println("Удаление пользователя: статус " + deleteResponse.statusCode());
            }
        }
    }

    @Test
    @DisplayName("Выход пользователя из системы")
    @Description("Проверка успешного выхода пользователя из системы")
    public void testUserLogout() {
        // Выходим из системы
        Response logoutResponse = given()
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