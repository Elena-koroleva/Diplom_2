package user;

import base.BaseApiTest;
import io.qameta.allure.*;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.UserModel;
import org.junit.*;

import static data.UserData.*;
import static java.net.HttpURLConnection.HTTP_FORBIDDEN;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static steps.UserSteps.createUser;
import static steps.UserSteps.deleteUser;

@Epic("Управление пользователями")
@Feature("Регистрация пользователя")
public class CreateUserTest extends BaseApiTest {

    private UserModel user;
    private String accessToken; // Переменная для хранения токена удаления

    @Before
    public void setUpUser() {
        user = getRandomUser();
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Story("Создание пользователя со всеми обязательными полями")
    @Description("Создается пользователь при передаче email, password и name.<br>" +
            "Ожидаемый результат: код ответа 200,<br>" +
            "с телом: \"success\": true, \"user\": \"email\" и \"name\", \"accessToken\", \"refreshToken\"")
    public void testCreateUserSuccessfully() {
        Response response = createUser(user);
        accessToken = response.path("accessToken");
        response.then().log().all()
                .statusCode(HTTP_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail())) // Сравниваем с нашей переменной почты
                .body("user.name", equalTo(user.getName()))   // Сравниваем с нашей переменной имени
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Ошибка при попытке создать дубликат пользователя")
    @Story("Невозможно создать уже зарегистрированного пользователя")
    @Description("Пользователь не создается, который уже есть в системе.<br>" +
            "Ожидаемый результат: код ответа 403,<br>" +
            "с телом: \"success\": false, \"message\": \"User already exists\"")
    public void testCreateExistingUserReturnsError() {
        Response response = createUser(user);
        accessToken = response.path("accessToken");
        response.then().log().all().statusCode(HTTP_OK);
        createUser(user).then().log().all().statusCode(HTTP_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Ошибка при создании пользователя без почты")
    @Story("Валидация обязательных полей пользователя (email)")
    @Description("Пользователь не создается без передачи почты.<br>" +
            "Ожидаемый результат: код ответа 403,<br>" +
            "с телом: \"success\": false, \"message\": \"Email, password and name are required fields\"")
    public void testCreateUserWithoutEmailThrowsError(){
        user.setEmail(null);
        createUser(user).then().log().all().statusCode(HTTP_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
    @Test
    @DisplayName("Ошибка при создании пользователя без пароля")
    @Story("Валидация обязательных полей пользователя (password)")
    @Description("Пользователь не создается без передачи пароля.<br>" +
            "Ожидаемый результат: код ответа 403,<br>" +
            "с телом: \"success\": false, \"message\": \"Email, password and name are required fields\"")
    public void testCreateUserWithoutPasswordThrowsError(){
        user.setPassword(null);
        createUser(user).then().log().all().statusCode(HTTP_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
    @Test
    @DisplayName("Ошибка при создании пользователя без имени")
    @Story("Валидация обязательных полей пользователя (name)")
    @Description("Пользователь не создается без передачи имени.<br>" +
            "Ожидаемый результат: код ответа 403,<br>" +
            "с телом: \"success\": false, \"message\": \"Email, password and name are required fields\"")
    public void testCreateUserWithoutNameThrowsError(){
        user.setName(null);
        createUser(user).then().log().all().statusCode(HTTP_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
    @After
    public void cleanUp() {
        if (accessToken != null) {
            deleteUser(accessToken);
        }
    }
}
