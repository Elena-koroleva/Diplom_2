package data;

import model.IngredientModel;
import model.IngredientsResponseModel;
import model.OrderModel;
import steps.OrderSteps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrderData {
    public static final String INGREDIENTS_GET_PATH = "/api/ingredients"; //ручка на получение списка ингредиентов
    public static final String ORDER_CREATE_PATH = "/api/orders"; //ручка на создание заказа

    //Для негативного теста: пустой список ингредиентов
    public static OrderModel getEmptyOrder() {
        return new OrderModel(new ArrayList<>());
    }
    //Для негативного теста: невалидный хэш ингредиента
    public static OrderModel getOrderWithInvalidIngredients() {
        return new OrderModel(List.of("61c0c5a71d1f82001bdaaa6q", "61c0c5a71d1f82001bdaaa6d"));
    }
    //Для позитивного теста: собираем ингредиенты, перемешиваем и выбираем случайные ID ингредиентов
    public static OrderModel getRandomOrder() {
        IngredientsResponseModel response = OrderSteps.getIngredients()
                .then().extract().body()
                .as(IngredientsResponseModel.class); //Превращаем JSON в наш Java-объект
        List<IngredientModel> allIngredients = response.getData();
        //Перемешиваем список, чтобы каждый раз брать случайные элементы
        Collections.shuffle(allIngredients);
        //Берем первые 3 случайных ингредиента и вытаскиваем их ID
        List<String> randomIds = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            randomIds.add(allIngredients.get(i).get_id());
        }
        //Возвращаем готовую модель для отправки в запрос
        return new OrderModel(randomIds);
    }
}
