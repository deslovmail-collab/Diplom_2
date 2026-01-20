package api.helpers;

public class Endpoints {
    public static final String BASE_URL = "https://stellarburgers.education-services.ru";

    // Auth endpoints
    public static final String REGISTER = "/api/auth/register";
    public static final String LOGIN = "/api/auth/login";
    public static final String USER = "/api/auth/user";
    public static final String LOGOUT = "/api/auth/logout";

    // Order endpoints
    public static final String ORDERS = "/api/orders";
    public static final String ORDERS_ALL = "/api/orders/all";
    public static final String INGREDIENTS = "/api/ingredients";
}