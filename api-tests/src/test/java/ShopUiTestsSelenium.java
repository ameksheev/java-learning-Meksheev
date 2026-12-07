import config.PROPS;
import endpoints.UiUrls;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

public class ShopUiTestsSelenium {

public static WebDriver driver;

    @AfterEach
    void closeBrowser() {
        driver.quit();
    }

    @BeforeEach
    void openBrowser() {
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(PROPS.uiConfig.timeout()));
    }

    @Test
    void addedGoodOnVitrine() {
        driver.get(PROPS.uiConfig.url() + UiUrls.ADMIN);
        driver.findElement(By.id("username")).sendKeys(PROPS.uiConfig.login());
        driver.findElement(By.id("password")).sendKeys(PROPS.uiConfig.password());
        driver.findElement(By.xpath("//button[text()='Sign in']")).click();

        String name = "Лампа";
        driver.findElement(By.id("n-name")).sendKeys(name);
        driver.findElement(By.id("n-price")).sendKeys("15");
        driver.findElement(By.id("add-btn")).click();

        driver.findElement(By.xpath("//tbody//input[@value='" + name + "']"));

        driver.get(PROPS.uiConfig.url());
        WebElement title = driver.findElement(By.xpath("//h4[text()='" + name + "']"));
        Assertions.assertThat(title.getText()).isEqualTo(name);
    }

    @Test
    void addedGoodAppearsInCart() {
        driver.get(PROPS.uiConfig.url());

        WebElement title = driver.findElement(By.xpath("//div[@id='products-list']//h4"));
        String name = title.getText();

        driver.findElement(By.xpath("//button[@data-action='add-to-cart']")).click();
        driver.findElement(By.id("open-cart-btn")).click();

        WebElement cartName = driver.findElement(By.xpath("//div[@id='cart-items']//b"));
        Assertions.assertThat(cartName.getText()).isEqualTo(name);
    }

    @Test
    void adminWrongredentials() {
        driver.get(PROPS.uiConfig.url() + UiUrls.ADMIN);
        driver.findElement(By.id("username")).sendKeys("123");
        driver.findElement(By.id("password")).sendKeys("123");
        driver.findElement(By.xpath("//button[text()='Sign in']")).click();

        WebElement alert = driver.findElement(By.xpath("//div[contains(@class,'alert-danger')]"));
        Assertions.assertThat(alert.getText()).isEqualTo("Неверные учетные данные пользователя");
    }

    @Test
    void GoodsIsKeptAfterRefresh() {
        driver.get(PROPS.uiConfig.url());

        WebElement title = driver.findElement(By.xpath("//div[@id='products-list']//h4"));
        String name = title.getText();

        driver.findElement(By.xpath("//button[@data-action='add-to-cart']")).click();
        driver.navigate().refresh();

        driver.findElement(By.id("open-cart-btn")).click();
        String cartText = driver.findElement(By.id("cart-items")).getText();
        Assertions.assertThat(cartText).contains(name);
    }



}
