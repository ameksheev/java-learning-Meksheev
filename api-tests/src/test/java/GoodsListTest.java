import assertion.BasicApiAssert;
import config.PROPS;
import endpoints.GoodsApi;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;

public class GoodsListTest {

    @Test
    void listIsEmpty() {
        given()
                .baseUri(PROPS.apiConfig.url())
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .body("goods", empty());
    }


    @Test
    void listIsEmptyRequestSpecification() {
        RequestSpecification listSpec = new RequestSpecBuilder()
                .setBaseUri(PROPS.apiConfig.url())
                .build();

        given()
                .spec(listSpec)
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .body("goods", empty());
    }

    @Test
    void createdGoodInList() {
        given()
                .baseUri(PROPS.apiConfig.url())
                .auth().basic(PROPS.uiConfig.login(), PROPS.uiConfig.password())
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Apple\",\"price\":1.5}")
        .when()
                .post("/goods/add")
        .then()
                .statusCode(200);

        given()
                .baseUri(PROPS.apiConfig.url())
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .body("goods.name", hasItem("Apple"));
    }

    @Test
    void createdGoodListAssertJ() {
        given()
                .baseUri(PROPS.apiConfig.url())
                .auth().basic(PROPS.uiConfig.login(), PROPS.uiConfig.password())
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Pear\",\"price\":2.0}")
        .when()
                .post("/goods/add")
        .then()
                .statusCode(200);

        Response response =

        given()
                .baseUri(PROPS.apiConfig.url())
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .extract()
                .response();

        List<String> names = response.jsonPath().getList("goods.name");
        Assertions.assertThat(names).contains("Pear");
    }

    @BeforeEach
    void deleteCreatedGoods() {
        List<Long> ids =
        given()
                .baseUri(PROPS.apiConfig.url())
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("goods.id", Long.class);
        for (Long id : ids) {
            given()
                    .baseUri(PROPS.apiConfig.url())
                    .auth().basic(PROPS.uiConfig.login(), PROPS.uiConfig.password())
            .when()
                    .delete("/goods/{id}", id)
            .then()
                    .statusCode(200);
        }
    }

    @Test
    void addGoodReturns200() {
        Response response = GoodsApi.addGood("Apple", 1.5);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyFieldExists("data.id");
    }

    @Test
    void addGoodWithoutNameReturn400() {
        Response response = GoodsApi.addGood("", 1.5);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(400)
                .bodyFieldExists("name");
    }

    @Test
    void getGoodReturns200() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");

        Response response = GoodsApi.getGood(id);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyFieldExists("name");
    }

    @Test
    void getMissingGoodReturns404() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");
        GoodsApi.deleteGood(id);

        Response response = GoodsApi.getGood(id);
        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(404)
                .bodyFieldExists("message");
    }

    @Test
    void deleteGoodReturns200() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");

        Response response = GoodsApi.deleteGood(id);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200);
        Assertions.assertThat(response.asString())
                .contains("deleted successfully");
    }

    @Test
    void deleteMissingGoodReturns404() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");
        GoodsApi.deleteGood(id);

        Response response = GoodsApi.deleteGood(id);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(404);
        Assertions.assertThat(response.asString())
                .contains("not found");
    }

    @Test
    void updateGoodReturns200() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");

        Response response = GoodsApi.updateGood(id, "Pear", 2.0);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(200)
                .bodyFieldExists("name");
    }

    @Test
    void updateGoodWithEmptyNameReturns400() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");

        Response response = GoodsApi.updateGood(id, "", -1);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(400)
                .bodyFieldExists("name");
    }

    @Test
    void updateMissingGoodReturns404() {
        Response created = GoodsApi.addGood("Apple", 1.5);
        int id = created.jsonPath().getInt("data.id");
        GoodsApi.deleteGood(id);

        Response response = GoodsApi.updateGood(id, "Apple", 1.5);

        BasicApiAssert.assertThat(response)
                .statusCodeIsEqual(404);
        Assertions.assertThat(response.asString())
                .contains("not found");
    }

}

