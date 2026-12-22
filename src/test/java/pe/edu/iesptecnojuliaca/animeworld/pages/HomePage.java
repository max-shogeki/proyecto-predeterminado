package pe.edu.iesptecnojuliaca.animeworld.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object de la portada de AnimeWorld. */
public class HomePage extends BasePage {
    private static final By HERO_TITLE = By.cssSelector("#hero-contenido .hero-titulo");
    private static final By USER_ZONE = By.id("zona-usuario");
    private static final By ADMIN_LINK = By.id("nav-admin");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage waitUntilLoaded() {
        visible(HERO_TITLE);
        return this;
    }

    public String getHeroTitle() {
        return visible(HERO_TITLE).getText();
    }

    public String getUserZoneText() {
        return visible(USER_ZONE).getText();
    }

    public boolean isAdminLinkVisible() {
        return driver.findElement(ADMIN_LINK).isDisplayed();
    }
}
