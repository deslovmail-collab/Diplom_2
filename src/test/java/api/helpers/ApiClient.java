package api.helpers;

import api.models.User;
import api.models.Order;
import io.restassured.response.Response;
import io.qameta.allure.Step;

import static io.restassured.RestAssured.given;

public class ApiClient {

    // Регистрация пользователя
    @Step("Регистрация пользователя")
    public static Response registerUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .post(Endpoints.BASE_URL + Endpoints.REGISTER);
    }

    // Авторизация пользователя
    @Step("Авторизация пользователя")
    public static Response loginUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .post(Endpoints.BASE_URL + Endpoints.LOGIN);
    }

    // Удаление пользователя
    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .delete(Endpoints.BASE_URL + Endpoints.USER);
    }

    // Получение данных пользователя
    @Step("Получение данных пользователя")
    public static Response getUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .get(Endpoints.BASE_URL + Endpoints.USER);
    }

    // Создание заказа
    @Step("Создание заказа")
    public static Response createOrder(Order order, String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            return given()
                    .header("Authorization", accessToken)
                    .contentType("application/json")
                    .body(order)
                    .post(Endpoints.BASE_URL + Endpoints.ORDERS);
        } else {
            return given()
                    .contentType("application/json")
                    .body(order)
                    .post(Endpoints.BASE_URL + Endpoints.ORDERS);
        }
    }

    // Получение списка ингредиентов
    @Step("Получение списка ингредиентов")
    public static Response getIngredients() {
        return given()
                .get(Endpoints.BASE_URL + Endpoints.INGREDIENTS);
    }

    // Генерация уникального email
    @Step("Генерация уникального email")
    public static String generateUniqueEmail() {
        return "testuser_" + System.currentTimeMillis() + "@example.com";
    }
}