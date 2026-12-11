package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By campoCorreo = By.xpath("//input[@data-test='email']");
    private final By campoPassword = By.xpath("//input[@data-test='password']");
    private final By botonIniciarSesion = By.xpath("//input[@data-test='login-submit']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void iniciarSesion(String correo, String password){
        escribirTexto(campoCorreo, correo);
        escribirTexto(campoPassword, password);
        hacerClic(botonIniciarSesion);
    }
}
