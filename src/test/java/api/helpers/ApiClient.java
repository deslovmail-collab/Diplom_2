package api.helpers;

import api.models.User;
import api.models.Order;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ApiClient {
    private static final String BASE_URL = "https://stellarburgers.education-services.ru";

    // Регистрация пользователя
    public static Response registerUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .post(BASE_URL + "/api/auth/register");
    }

    // Авторизация пользователя
    public static Response loginUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .post(BASE_URL + "/api/auth/login");
    }

    // Удаление пользователя
    public static Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .delete(BASE_URL + "/api/auth/user");
    }

    // Получение данных пользователя
    public static Response getUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .get(BASE_URL + "/api/auth/user");
    }

    // Создание заказа
    public static Response createOrder(Order order, String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            return given()
                    .header("Authorization", accessToken)
                    .contentType("application/json")
                    .body(order)
                    .post(BASE_URL + "/api/orders");
        } else {
            return given()
                    .contentType("application/json")
                    .body(order)
                    .post(BASE_URL + "/api/orders");
        }
    }

    // Получение списка ингредиентов
    public static Response getIngredients() {
        return given()
                .get(BASE_URL + "/api/ingredients");
    }

    // Генерация уникального email
    public static String generateUniqueEmail() {
        return "testuser_" + System.currentTimeMillis() + "@example.com";
    }
}