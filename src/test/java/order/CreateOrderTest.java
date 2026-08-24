package order;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.LoginModel;
import model.OrderModel;
import model.UserModel;
import org.junit.*;

import static data.OrderData.*;
import static data.UserData.getRandomUser;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static steps.OrderSteps.createOrderWithAuth;
import static steps.OrderSteps.createOrderWithoutAuth;
import static steps.UserSteps.*;

@Epic("Управление заказами")
@Feature("Создание заказа")
public class CreateOrderTest extends BaseApiTest {
    private String accessToken;
    private OrderModel order;
    private UserModel user;

    @Before
    public void setUpOrder() {
        user = getRandomUser();
        Response response = createUser(user);
        accessToken = response.path("accessToken");
        response.then().log().all().statusCode(HTTP_OK);
    }
    @Test
    @DisplayName("Создание заказа без авторизации")
    @Story("Создается заказ у неавторизованного пользователя")
    @Description("Создается заказ без авторизации при передаче существующих id ингредиентов.<br>" +
            "Ожидаемый результат: код ответа 200,<br>" +
            "с телом: \"success\": true, \"name\", \"order\": \"number\"")
    public void testCreateOrderWithoutAuthSuccessfully(){
        order = getRandomOrder();
        createOrderWithoutAuth(order)
                .then().log().all().statusCode(HTTP_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }
    @Test
    @DisplayName("Создание заказа c авторизацией")
    @Story("Создается заказ у авторизованного пользователя")
    @Description("Создается заказ с авторизацией при передаче существующих id ингредиентов.<br>" +
            "Ожидаемый результат: код ответа 200,<br>" +
            "с телом: \"success\": true, \"name\", \"order\": \"ingredients\", \"_id\", \"owner\"" +
            "(\"name\", \"email\"), \"status\", \"name\", \"createdAt\", \"updatedAt\", \"number\", \"price\"")
    public void testCreateOrderWithtAuthSuccessfully(){
        LoginModel loginModel = new LoginModel(user.getEmail(), user.getPassword());
        loginUser(loginModel).then().log().all().statusCode(HTTP_OK);
        order = getRandomOrder();
        createOrderWithAuth(order, accessToken)
                .then().log().all().statusCode(HTTP_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.ingredients._id", containsInAnyOrder(order.getIngredients().toArray()))
                .body("order._id", notNullValue())
                .body("order.owner.name", equalTo(user.getName()))
                .body("order.owner.email", equalTo(user.getEmail()))
                .body("order.status", notNullValue())
                .body("order.name", notNullValue())
                .body("order.createdAt", notNullValue())
                .body("order.updatedAt", notNullValue())
                .body("order.number", notNullValue())
                .body("order.price", notNullValue());
    }
    @Test
    @DisplayName("Ошибка при создании заказа без ингредиентов")
    @Story("Валидация наличия ингредиентов в заказе")
    @Description("Не создается заказ у авторизованного пользователя при передаче запроса без ингредиентов.<br>" +
            "Ожидаемый результат: код ответа 400,<br>" +
            "с телом: \"success\": false, \"message\": \"Ingredient ids must be provided\"")
    public void testCreateOrderWithoutIngredientsThrowsError() {
        order = getEmptyOrder();
        createOrderWithAuth(order, accessToken)
                .then().log().all().statusCode(HTTP_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }
    //по документации на неверный хеш ингредиентов ждем 500, но это должно являться багом
    @Test
    @DisplayName("Ошибка при создании заказа с неверным хешем ингредиентов")
    @Story("Валидация корректности ID ингредиентов")
    @Description("<b>[Severity: CRITICAL]</b><br>" +
            "Не создается заказ у авторизованного пользователя при передаче неверных хешев ингредиентов.<br>" +
            "Ожидаемый результат: код ответа 400, с телом: \"success\": false.<br>" +
            "Фактический результат: сервер падает в 500 ошибку.")
    public void testCreateOrderWithIncorrectHashIngredientsThrowsError() {
        order = getOrderWithInvalidIngredients();
        createOrderWithAuth(order, accessToken)
                .then().log().all().statusCode(HTTP_BAD_REQUEST)
                .body("success", equalTo(false));
    }
    @After
    public void cleanUp() {
        if (accessToken != null) {
            deleteUser(accessToken);
        }
    }
}
