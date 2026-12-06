import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

public class ShopUiTestsSelenide {

    @BeforeEach
    void openBrowser() {
        Configuration.browser = "chrome";
        Configuration.timeout = 5000;
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }

    @Test
    void addedGoodOnVitrine() {
        open("http://localhost:8080/admin");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $x("//button[text()='Sign in']").click();

        String name = "Чайник";
        $("#n-name").setValue(name);
        $("#n-price").setValue("15");
        $("#add-btn").click();

        $x("//tbody//input[@value='" + name + "']").shouldBe(visible);

        open("http://localhost:8080/");
        $x("//h4[text()='" + name + "']").shouldBe(exactText(name));
    }


    @Test
    void addedGoodInCart() {
        open("http://localhost:8080/");

        String name = $x("//div[@id='products-list']//h4").getText();

        $x("//button[@data-action='add-to-cart']").click();
        $("#open-cart-btn").click();

        $x("//div[@id='cart-items']//b").shouldBe(exactText(name));
    }

    @Test
    void adminWrongredentials() {
        open("http://localhost:8080/admin");
        $("#username").setValue("1223");
        $("#password").setValue("123");
        $x("//button[text()='Sign in']").click();

        $x("//div[contains(@class,'alert-danger')]")
                .shouldBe(exactText("Неверные учетные данные пользователя"));
    }

    @Test
    void GoodsIsKeptAfterRefresh() {
        open("http://localhost:8080/");

        String name = $x("//div[@id='products-list']//h4").getText();

        $x("//button[@data-action='add-to-cart']").click();
        Selenide.refresh();

        $("#open-cart-btn").click();
        $x("//div[@id='cart-items']//b").shouldBe(exactText(name));
    }


    @Test
    void orderOver300ShowsAlert() {
        open("http://localhost:8080/admin");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $x("//button[text()='Sign in']").click();

        String name = "Ваза";
        $("#n-name").setValue(name);
        $("#n-price").setValue("301");
        $("#add-btn").click();
        $x("//tbody//input[@value='" + name + "']").shouldBe(visible);

        open("http://localhost:8080/");
        $x("//div[@data-name='" + name + "']//button[@data-action='add-to-cart']").click();
        $("#open-cart-btn").click();
        $("#makeOrder").click();

        Selenide.confirm("[SmartShop]: Денег не хватает! Сумма 301 ₽ превышает лимит 300 ₽.");
    }
}