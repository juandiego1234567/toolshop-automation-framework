package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By enlaceIniciarSesion = By.xpath("//a[@data-test='nav-sign-in']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void irAIniciarSesion(){
        hacerClic(enlaceIniciarSesion);
    }

}
