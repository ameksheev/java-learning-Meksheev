import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import endpoints.GoodsApi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

public class ShopTask3Tests {

    @BeforeEach
    void openBrowser() {
        Configuration.browser = "chrome";
        Configuration.timeout = 5000;
    }

    @AfterEach
    void closeBrowser() {
        Selenide.closeWebDriver();
    }
    @AfterEach
    void deleteCreatedGoods() {
        List<Integer> ids = GoodsApi.getList()
                .jsonPath()
                .getList("goods.id", Integer.class);

        for (Integer id : ids) {
            GoodsApi.deleteGood(id);
        }
    }
    void loginToAdmin() {
        open("http://localhost:8080/admin");
        $("#username").setValue("admin");
        $("#password").setValue("secret123");
        $x("//button[text()='Sign in']").click();
    }

    @Test
    void payForThreeGoods() {
        loginToAdmin();

        String name = "Кружка";
        $("#n-name").setValue(name);
        $("#n-price").setValue("10");
        $("#add-btn").click();
        $x("//tbody//input[@value='" + name + "']").shouldBe(visible);

        open("http://localhost:8080/");
        $x("//div[@data-name='" + name + "']//input[contains(@class,'qty-input')]").setValue("3");
        $x("//div[@data-name='" + name + "']//button[@data-action='add-to-cart']").click();
        $("#open-cart-btn").click();
        $x("//div[contains(@class,'toast')]").shouldBe(disappear, Duration.ofSeconds(6));
        $("#makeOrder").click();

        $x("//div[contains(@class,'toast')]")
                .shouldBe(exactText("Заказ принят в обработку!"));
    }

    @Test
    void cartTotalIsSumOfDifferentGoods() {
        String cup = "Чашка";
        String plate = "Тарелка";
        GoodsApi.addGood(cup, 40);
        GoodsApi.addGood(plate, 60);

        open("http://localhost:8080/");
        $x("//div[@data-name='" + cup + "']//button[@data-action='add-to-cart']").click();
        $x("//div[@data-name='" + plate + "']//button[@data-action='add-to-cart']").click();
        $("#open-cart-btn").click();

        $("#total-price").shouldBe(exactText("100"));
    }

    @Test
    void adminAddShowsNotification() {
        loginToAdmin();

        String name = "Ложка";
        $("#n-name").setValue(name);
        $("#n-price").setValue("25");
        $("#add-btn").click();

        $x("//div[@id='toast-container']//div[contains(@class,'toast')]")
                .shouldBe(exactText("Товар успешно добавлен!"));
    }

    @Test
    void editedGoodInList() {
        String oldName = "Карандаш";
        String newName = oldName + " Новый";
        int oldPrice = 12;
        int newPrice = 77;

        GoodsApi.addGood(oldName, oldPrice);

        open("http://localhost:8080/");
        $x("//div[@data-name='" + oldName + "']//h4/following-sibling::div[1]")
                .shouldBe(exactText(oldPrice + " ₽"));

        loginToAdmin();

        $x("//tr[.//input[@value='" + oldName + "']]//input[contains(@id,'nm-')]").setValue(newName);
        $x("//tr[.//input[@value='" + oldName + "']]//input[contains(@id,'pr-')]").setValue(String.valueOf(newPrice));
        $x("//tr[.//input[@value='" + oldName + "']]//button[@data-action='update']").click();
        $x("//div[contains(@class,'toast') and contains(text(),'обновлен')]").shouldBe(visible);

        open("http://localhost:8080/");
        $x("//h4[text()='" + newName + "']").shouldBe(visible);
        $x("//div[@data-name='" + newName + "']//h4/following-sibling::div[1]").shouldBe(exactText(newPrice + " ₽"));
    }



}