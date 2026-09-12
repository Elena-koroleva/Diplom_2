package user;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.LoginModel;
import model.UserModel;
import org.junit.*;

import static data.UserData.getRandomUser;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static steps.UserSteps.*;

@Epic("Управление пользователями")
@Feature("Авторизация пользователя")
public class LoginUserTest extends BaseApiTest {
    private UserModel user;
    private String accessToken;
    @Before
    public void setUpUser() {
        user = getRandomUser();
        Response response = createUser(user);
        accessToken = response.path("accessToken");
        response.then().log().all().statusCode(HTTP_OK);
    }
    @Test
    @DisplayName("Вход под существующим пользователем")
    @Story("Авторизация пользователя со всеми обязательными полями")
    @Description("Пользователь авторизуется при передаче правильных mail и password.<br>" +
            "Ожидаемый результат: код ответа 200,<br>" +
            "с телом: \"success\": true, \"accessToken\", \"refreshToken\", \"user\": \"email\" и \"name\"")
    public void testLoginUserSuccessfully() {
        LoginModel loginModel = new LoginModel(user.getEmail(), user.getPassword());
        accessToken = loginUser(loginModel)
                .then().log().all().statusCode(HTTP_OK)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail())) // Сравниваем с нашей переменной почты
                .body("user.name", equalTo(user.getName())) // Сравниваем с нашей переменной имени
                .extract().path("accessToken");
    }
    @Test
    @DisplayName("Ошибка при авторизации с неверным паролем")
    @Story("Авторизация с несуществующими/неверными данными")
    @Description("Пользователь не авторизуется, если передать неверный password.<br>" +
            "Ожидаемый результат: код ответа 401,<br>" +
            "с телом: \"success\": false, \"message\": \"email or password are incorrect\"")
    public void testLoginUserWithIncorrectPasswordThrowsError() {
        LoginModel loginModel = new LoginModel(user.getEmail(),"11111");
        loginUser(loginModel)
                .then().log().all().statusCode(HTTP_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
    @Test
    @DisplayName("Ошибка при авторизации с неверной почтой")
    @Story("Авторизация с несуществующими/неверными данными")
    @Description("Пользователь не авторизуется, если передать неверный email.<br>" +
            "Ожидаемый результат: код ответа 401,<br>" +
            "с телом: \"success\": false, \"message\": \"email or password are incorrect\"")
    public void testLoginUserWithIncorrectEmailThrowsError() {
        LoginModel loginModel = new LoginModel("wrong.email@yandex.ru",user.getPassword());
        loginUser(loginModel)
                .then().log().all().statusCode(HTTP_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
    @After
    public void cleanUp() {
        if (accessToken != null) {
            deleteUser(accessToken);
        }
    }
}
