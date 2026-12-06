import assertion.BasicApiAssert;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

public class ApiTest {

    @Test
    void simpleTest(){
        Response response = GoodsApi.addGood("Apple", 1.5);
        response.prettyPrint();
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200);

        GoodsApi.getList().prettyPrint();
    }
}
