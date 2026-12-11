package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MiCuentaPage extends BasePage {

    private final By tituloMiCuenta = By.xpath("//h1[@data-test='page-title']");

    public MiCuentaPage(WebDriver driver) {
        super(driver);
    }

    public String obtenerTitulo(){
        return obtenerTextoVisible(tituloMiCuenta);
    }
}
