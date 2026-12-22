package pe.edu.iesptecnojuliaca.animeworld.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object de la pantalla de inicio de sesión. */
public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("login-usuario");
    private static final By PASSWORD = By.id("login-password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By DEMO_BUTTON = By.id("btn-demo");
    private static final By MESSAGE = By.id("login-mensaje");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login.html");
        visible(USERNAME);
        return this;
    }

    public LoginPage fillCredentials(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        return this;
    }

    public LoginPage fillDemoCredentials() {
        click(DEMO_BUTTON);
        return this;
    }

    public void submit() {
        click(LOGIN_BUTTON);
    }

    public String getUsername() {
        return visible(USERNAME).getAttribute("value");
    }

    public String getMessage() {
        return visible(MESSAGE).getText();
    }
}
