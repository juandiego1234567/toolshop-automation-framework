package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegistroPage extends BasePage {

    private final By campoNombre = By.xpath("//input[@data-test='first-name']");
    private final By campoApellido = By.xpath("//input[@data-test='last-name']");
    private final By campoFechaNacimiento = By.xpath("//input[@data-test='dob']");
    private final By listaPais = By.xpath("//select[@data-test='country']");
    private final By campoCodigoPostal = By.xpath("//input[@data-test='postal_code']");
    private final By campoNumero = By.xpath("//input[@data-test='house_number']");
    private final By campoCalle = By.xpath("//input[@data-test='street']");
    private final By campoCiudad = By.xpath("//input[@data-test='city']");
    private final By campoEstado = By.xpath("//input[@data-test='state']");
    private final By campoTelefono = By.xpath("//input[@data-test='phone']");
    private final By campoCorreo = By.xpath("//input[@data-test='email']");
    private final By campoContrasena = By.xpath("//input[@data-test='password']");
    private final By botonRegistrar = By.xpath("//button[@data-test='register-submit']");
    private final By errorNombre = By.xpath("//*[@data-test='first-name-error']");
    private final By errorCorreo = By.xpath("//*[@data-test='email-error']");
    private final By errorContrasena = By.xpath("//*[@data-test='password-error']");
    private final By errorRegistro = By.xpath("//*[@data-test='register-error']");

    public RegistroPage(WebDriver driver) {
        super(driver);
    }

    public void llenarDatosPersonales(String nombre, String apellido, String fechaNacimiento) {
        escribirTexto(campoNombre, nombre);
        escribirTexto(campoApellido, apellido);
        escribirTexto(campoFechaNacimiento, fechaNacimiento);
    }

    public void llenarDireccion(String pais, String codigoPostal, String numero, String calle, String ciudad, String estado) {
        seleccionarPorValor(listaPais, pais);
        escribirTexto(campoCodigoPostal, codigoPostal);
        escribirTexto(campoNumero, numero);
        escribirTexto(campoCalle, calle);
        escribirTexto(campoCiudad, ciudad);
        escribirTexto(campoEstado, estado);
    }

    public void llenarDatosDeCuenta(String telefono, String correo, String contrasena) {
        escribirTexto(campoTelefono, telefono);
        escribirTexto(campoCorreo, correo);
        escribirTexto(campoContrasena, contrasena);
    }

    public void registrar() {
        hacerClic(botonRegistrar);
    }

    public boolean seMuestraErrorNombre() {
        return esperarElementoVisible(errorNombre).isDisplayed();
    }

    public boolean seMuestraErrorCorreo() {
        return esperarElementoVisible(errorCorreo).isDisplayed();
    }

    public boolean seMuestraErrorContrasena() {
        return esperarElementoVisible(errorContrasena).isDisplayed();
    }

    public boolean seMuestraErrorRegistro() {
        return esperarElementoVisible(errorRegistro).isDisplayed();
    }
}