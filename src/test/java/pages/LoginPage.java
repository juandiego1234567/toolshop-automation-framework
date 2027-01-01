package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By campoCorreo = By.xpath("//input[@data-test='email']");
    private final By campoPassword = By.xpath("//input[@data-test='password']");
    private final By botonIniciarSesion = By.xpath("//input[@data-test='login-submit']");
    private final By mensajeError = By.xpath("//div[@data-test='login-error']");
    private final By mensajeCorreo = By.xpath("//div[@data-test='email-error']");
    private final By mensajeContrasena = By.xpath("//div[@data-test='password-error']");
    private final By enlaceRegistro = By.xpath("//a[@data-test='register-link']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void iniciarSesion(String correo, String password){
        escribirTexto(campoCorreo, correo);
        escribirTexto(campoPassword, password);
        hacerClic(botonIniciarSesion);
    }

    public void irARegistro(){
        hacerClic(enlaceRegistro);
    }

    public String obtenerMensajeError(){
        return obtenerTextoVisible(mensajeError);
    }

    public String obtenerMensajeCorreo(){
        return obtenerTextoVisible(mensajeCorreo);
    }

    public String obtenerMensajeContrasena(){
        return obtenerTextoVisible(mensajeContrasena);
    }

    public boolean estaDisponibleCampoCorreo(){
        return esperarElementoVisible(campoCorreo).isEnabled();
    }

    public boolean estaDisponibleCampoContrasena(){
        return esperarElementoVisible(campoPassword).isEnabled();
    }

    public boolean estaDisponibleBotonIniciarSesion(){
        return esperarElementoVisible(botonIniciarSesion).isEnabled();
    }

}
