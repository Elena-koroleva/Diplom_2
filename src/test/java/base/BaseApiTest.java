package base;

import io.restassured.RestAssured;
import org.junit.Before;

import static config.ApiConfig.BASE_URL;

public class BaseApiTest {
    @Before
    public void setUp(){
        RestAssured.baseURI = BASE_URL;
    }
}
