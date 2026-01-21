package api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.BeforeClass;

public class BaseTest {
    protected static RequestSpecification requestSpec;

    @BeforeClass
    public static void setUp() {
        // Настройка дефолтного парсера для JSON
        RestAssured.defaultParser = io.restassured.parsing.Parser.JSON;

        // Создание спецификации запроса
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://stellarburgers.education-services.ru")
                .setContentType(ContentType.JSON)
                .build();

        RestAssured.requestSpecification = requestSpec;
    }
}