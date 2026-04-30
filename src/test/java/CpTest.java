import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class CpTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String URL_BASE = "https://www.saucedemo.com";
    private static final By CAMPO_USUARIO = By.id("user-name");
    private static final By CAMPO_SENHA = By.id("password");
    private static final By BOTAO_LOGIN = By.id("login-button");
    private static final By MENSAGEM_ERRO_LOGIN = By.cssSelector("[data-test='error']");
    private static final By BOTAO_ADD_CARRINHO = By.id("add-to-cart-sauce-labs-backpack");
    private static final By ICONE_CARRINHO = By.className("shopping_cart_link");
    private static final By BOTAO_CHECKOUT = By.id("checkout");
    private static final By TITULO_PRODUTOS = By.className("title");

    @BeforeEach
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void testLoginSucessoEAdicionarProdutoAoCarrinho() {
        driver.get(URL_BASE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CAMPO_USUARIO));

        driver.findElement(CAMPO_USUARIO).sendKeys("standard_user");
        driver.findElement(CAMPO_SENHA).sendKeys("secret_sauce");
        driver.findElement(BOTAO_LOGIN).click();

        WebElement tituloProdutos = wait.until(ExpectedConditions.visibilityOfElementLocated(TITULO_PRODUTOS));
        assertEquals("Products", tituloProdutos.getText(), "Título da página de produtos deve ser 'Products'");

        driver.findElement(BOTAO_ADD_CARRINHO).click();

        WebElement badgeCarrinho = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.className("shopping_cart_badge"))
        );
        assertEquals("1", badgeCarrinho.getText(), "Carrinho deve ter 1 item");

        driver.findElement(ICONE_CARRINHO).click();

        assertTrue(driver.getCurrentUrl().contains("cart"), "URL deve conter 'cart'");
        assertTrue(driver.findElement(By.className("cart_item")).isDisplayed(), "Item deve estar visível no carrinho");
    }

    @Test
    public void testLoginCredenciaisInvalidas() {
        driver.get(URL_BASE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CAMPO_USUARIO));

        driver.findElement(CAMPO_USUARIO).sendKeys("usuario_invalido");
        driver.findElement(CAMPO_SENHA).sendKeys("senha_errada");
        driver.findElement(BOTAO_LOGIN).click();

        WebElement mensagemErro = wait.until(
            ExpectedConditions.visibilityOfElementLocated(MENSAGEM_ERRO_LOGIN)
        );
        assertTrue(mensagemErro.isDisplayed(), "Mensagem de erro deve ser exibida");
        assertTrue(
            mensagemErro.getText().contains("Username and password do not match"),
            "Mensagem deve indicar que usuário/senha não correspondem"
        );

        assertEquals(URL_BASE + "/", driver.getCurrentUrl(), "Deve permanecer na página de login");
    }

    @Test
    public void testCheckoutSemProdutosNoCarrinho() {
        driver.get(URL_BASE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CAMPO_USUARIO));

        driver.findElement(CAMPO_USUARIO).sendKeys("standard_user");
        driver.findElement(CAMPO_SENHA).sendKeys("secret_sauce");
        driver.findElement(BOTAO_LOGIN).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(TITULO_PRODUTOS));
        driver.findElement(ICONE_CARRINHO).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("cart_list")));

        boolean carrinhoVazio = driver.findElements(By.className("cart_item")).isEmpty();
        assertTrue(carrinhoVazio, "Carrinho deve estar vazio");

        driver.findElement(BOTAO_CHECKOUT).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name")));
        assertTrue(driver.getCurrentUrl().contains("checkout-step-one"),
            "URL deve conter checkout-step-one mesmo sem produtos (comportamento inesperado)");
    }

    @Test
    public void testTimeoutElementoInexistente() {
        driver.get(URL_BASE);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CAMPO_USUARIO));

        driver.findElement(CAMPO_USUARIO).sendKeys("standard_user");
        driver.findElement(CAMPO_SENHA).sendKeys("secret_sauce");
        driver.findElement(BOTAO_LOGIN).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(TITULO_PRODUTOS));

        WebDriverWait waitCurto = new WebDriverWait(driver, Duration.ofSeconds(3));

        Exception exception = assertThrows(TimeoutException.class, () -> {
            waitCurto.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("elemento-que-nao-existe-nunca-vai-aparecer")
            ));
        });

        assertTrue(exception.getMessage().contains("Expected condition failed"),
            "Exceção deve indicar falha na condição esperada");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}