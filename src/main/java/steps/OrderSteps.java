package steps;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import model.OrderModel;

import static data.OrderData.INGREDIENTS_GET_PATH;
import static data.OrderData.ORDER_CREATE_PATH;
import static io.restassured.RestAssured.given;

public class OrderSteps {
    @Step("Получить список доступных ингредиентов")
    public static Response getIngredients() {
        return given()
                .log().all().contentType(ContentType.JSON)
                .when().get(INGREDIENTS_GET_PATH);
    }
    @Step("Создать заказ с авторизацией")
    public static Response createOrderWithAuth(OrderModel order, String accessToken) {
        return given()
                .log().all().contentType(ContentType.JSON)
                .header("Authorization", accessToken)
                .body(order)
                .when().post(ORDER_CREATE_PATH);
    }

    @Step("Создать заказ без авторизации")
    public static Response createOrderWithoutAuth(OrderModel order) {
        return given()
                .log().all().contentType(ContentType.JSON)
                .body(order)
                .when().post(ORDER_CREATE_PATH);
    }
}
