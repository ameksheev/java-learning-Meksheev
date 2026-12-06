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
                .baseUri("http://localhost:8080")
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .body("goods", empty());
    }


    @Test
    void listIsEmptyRequestSpecification() {
        RequestSpecification listSpec = new RequestSpecBuilder()
                .setBaseUri("http://localhost:8080")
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
                .baseUri("http://localhost:8080")
                .auth().basic("admin", "secret123")
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Apple\",\"price\":1.5}")
        .when()
                .post("/goods/add")
        .then()
                .statusCode(200);

        given()
                .baseUri("http://localhost:8080")
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .body("goods.name", hasItem("Apple"));
    }

    @Test
    void createdGoodListAssertJ() {
        given()
                .baseUri("http://localhost:8080")
                .auth().basic("admin", "secret123")
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Pear\",\"price\":2.0}")
        .when()
                .post("/goods/add")
        .then()
                .statusCode(200);

        Response response =

        given()
                .baseUri("http://localhost:8080")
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
                .baseUri("http://localhost:8080")
        .when()
                .get("/goods/list")
        .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("goods.id", Long.class);
        for (Long id : ids) {
            given()
                    .baseUri("http://localhost:8080")
                    .auth().basic("admin", "secret123")
            .when()
                    .delete("/goods/{id}", id)
            .then()
                    .statusCode(200);
        }
    }

}

