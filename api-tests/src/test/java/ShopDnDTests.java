import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import endpoints.GoodsApi;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import config.PROPS;

import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.actions;
import static com.codeborne.selenide.Selenide.open;

public class ShopDnDTests {

    String name;
    int id;
    SelenideElement card;
    SelenideElement cartButton = $x("//*[@id='open-cart-btn']");

    @BeforeEach
    void setup() {
        Configuration.browser = "chrome";
        Configuration.timeout = PROPS.uiConfig.timeout();

        name = PROPS.uiConfig.goodName();
        Response created = GoodsApi.addGood(name, PROPS.uiConfig.goodPrice());
        id = created.jsonPath().getInt("data.id");

        open(PROPS.uiConfig.url());
        card = $x("//*[@id='card-" + id + "']");
        card.shouldBe(visible);
    }

    @AfterEach
    void closeBrowser() {
        GoodsApi.deleteGood(id);
        Selenide.closeWebDriver();
    }

    @Test
    void DnDGoodToCart() {
        actions().moveToElement(card)
                .clickAndHold()
                .pause(1000)
                .moveToElement(cartButton)
                .release()
                .pause(Duration.ofSeconds(2))
                .perform();

        card.dragAndDrop(DragAndDropOptions.to(cartButton));

        cartButton.click();
        $x("//div[@id='cart-items']//b").shouldBe(exactText(name));
    }

    @Test
    void GoodNotShownCart() {
        actions().moveToElement(card)
                .clickAndHold()
                .pause(1000)
                .moveToElement(cartButton)
                .release()
                .pause(Duration.ofSeconds(2))
                .perform();

        card.dragAndDrop(DragAndDropOptions.to(cartButton));

        cartButton.click();
        $x("//div[@id='cart-items']//button[@data-action='remove']").click();
        $x("//div[@id='cart-items']//b[text()='" + name + "']").shouldNotBe(visible);
    }
}