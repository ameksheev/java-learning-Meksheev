package endpoints;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class GoodsApi {

    public static Response getList() {
        return RestApiBuilder.getBaseRS()
                .get(Urls.LIST);
    }

    public static Response addGood(String name, double price) {
        return RestApiBuilder.getBaseRS()
                .contentType(ContentType.JSON)
                .body(new DTOGood(name, price))
                .post(Urls.ADD);
    }

    public record DTOGood(String name, double price) {}

    public static Response getGood(int id) {
        return RestApiBuilder.getBaseRS()
                .get(Urls.BY_ID, id);
    }

    public static Response deleteGood(int id) {
        return RestApiBuilder.getBaseRS()
                .delete(Urls.BY_ID, id);
    }

    public static Response updateGood(int id, String name, double price) {
        return RestApiBuilder.getBaseRS()
                .contentType(ContentType.JSON)
                .body(new DTOGood(name, price))
                .patch(Urls.BY_ID, id);
    }
}
