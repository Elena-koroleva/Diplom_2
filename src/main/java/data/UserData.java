package data;

import com.github.javafaker.Faker;
import model.UserModel;

public class UserData {
    public static final String USER_CREATE_PATH = "/api/auth/register"; //ручка на создание пользователя
    public static final String USER_LOGIN_PATH = "/api/auth/login"; //ручка на авторизацию пользователя
    public static final String USER_DELETE_PATH = "/api/auth/user"; //ручка на удаление пользователя

    private static Faker faker = new Faker();
    public static UserModel getRandomUser() {
        String randomEmail = faker.regexify("[0-9]{4}") + faker.name().username() + "@yandex.ru";
        String randomPassword = "password" + faker.regexify("[0-9]{4}");
        String randomName = faker.name().firstName();
        return new UserModel(randomEmail, randomPassword, randomName);
    }
}
