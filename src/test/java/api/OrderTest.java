package api;

import api.helpers.ApiClient;
import api.models.User;
import api.models.Order;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

@DisplayName("Тесты API заказов")
public class OrderTest {
    private User user;
    private String accessToken;
    private List<String> validIngredientIds;

    @Before
    public void setUpTest() {
        // Создаем и регистрируем пользователя
        user = new User(
                ApiClient.generateUniqueEmail(),
                "password123",
                "Test User"
        );

        Response registerResponse = ApiClient.registerUser(user);
        System.out.println("Регистрация пользователя: статус " + registerResponse.statusCode());

        if (registerResponse.statusCode() != 200) {
            System.out.println("Ошибка регистрации: " + registerResponse.body().asString());
        }

        registerResponse.then().statusCode(200);
        accessToken = registerResponse.path("accessToken");
        System.out.println("Получен токен: " + (accessToken != null ? accessToken.substring(0, Math.min(20, accessToken.length())) + "..." : "null"));
        assertNotNull("Токен должен быть получен", accessToken);

        // Получаем список валидных ингредиентов
        Response ingredientsResponse = ApiClient.getIngredients();
        System.out.println("Получение ингредиентов: статус " + ingredientsResponse.statusCode());

        if (ingredientsResponse.statusCode() != 200) {
            System.out.println("Ошибка получения ингредиентов: " + ingredientsResponse.body().asString());
        }

        ingredientsResponse.then().statusCode(200);
        validIngredientIds = ingredientsResponse.jsonPath().getList("data._id");

        System.out.println("Получено ингредиентов: " + (validIngredientIds != null ? validIngredientIds.size() : 0));
        assertNotNull("Список ингредиентов не должен быть null", validIngredientIds);
        assertFalse("Список ингредиентов не должен быть пустым", validIngredientIds.isEmpty());
    }

    @After
    public void tearDown() {
        // Удаляем пользователя
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            Response deleteResponse = ApiClient.deleteUser(accessToken);
            if (deleteResponse != null) {
                System.out.println("Удаление пользователя: статус " + deleteResponse.statusCode());
                if (deleteResponse.statusCode() != 200) {
                    System.out.println("Не удалось удалить пользователя, тело ответа: " + deleteResponse.body().asString());
                }
            } else {
                System.out.println("Не удалось получить ответ при удалении пользователя");
            }
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void testCreateOrderWithAuthAndIngredients() {
        // Берем первые два валидных ингредиента
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        System.out.println("Создаем заказ с ингредиентами: " + ingredients);

        Order order = new Order(ingredients);
        Response response = ApiClient.createOrder(order, accessToken);

        System.out.println("Создание заказа: статус " + response.statusCode());
        System.out.println("Ответ: " + response.body().asString());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", greaterThan(0));
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    public void testCreateOrderWithoutAuthWithIngredients() {
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        Order order = new Order(ingredients);

        Response response = ApiClient.createOrder(order, "");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", greaterThan(0));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void testCreateOrderWithoutIngredients() {
        Order order = new Order(Arrays.asList());

        Response response = ApiClient.createOrder(order, accessToken);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void testCreateOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients = Arrays.asList("invalid_hash_1", "invalid_hash_2");
        Order order = new Order(invalidIngredients);

        Response response = ApiClient.createOrder(order, accessToken);

        response.then()
                .statusCode(500);
    }

    @Test
    @DisplayName("Получение заказов конкретного пользователя")
    public void testGetUserOrders() {
        // Сначала создаем заказ
        List<String> ingredients = validIngredientIds.subList(0, Math.min(2, validIngredientIds.size()));
        Order order = new Order(ingredients);
        ApiClient.createOrder(order, accessToken);

        // Получаем заказы пользователя
        Response response = io.restassured.RestAssured.given()
                .header("Authorization", accessToken)
                .when()
                .get("https://stellarburgers.education-services.ru/api/orders");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение всех заказов с авторизацией")
    public void testGetAllOrdersWithAuth() {
        Response response = io.restassured.RestAssured.given()
                .header("Authorization", accessToken)
                .when()
                .get("https://stellarburgers.education-services.ru/api/orders/all");

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Получение списка ингредиентов")
    public void testGetIngredients() {
        Response response = ApiClient.getIngredients();

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data", notNullValue())
                .body("data.size()", greaterThan(0));
    }

    @Test
    @DisplayName("Создание заказа с одним ингредиентом")
    public void testCreateOrderWithSingleIngredient() {
        List<String> ingredients = validIngredientIds.subList(0, 1);
        Order order = new Order(ingredients);

        Response response = ApiClient.createOrder(order, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", greaterThan(0));
    }

    @Test
    @DisplayName("Создание заказа с пустым объектом")
    public void testCreateOrderWithEmptyObject() {
        Order order = new Order();

        Response response = ApiClient.createOrder(order, accessToken);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }
}