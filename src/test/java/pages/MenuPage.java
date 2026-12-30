package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class MenuPage extends BasePage {

    private final By enlaceIniciarSesion = By.xpath("//a[@data-test='nav-sign-in']");
    private final By botonCategorias = By.xpath("//button[@data-test='nav-categories']");
    private final By enlaceCarrito = By.xpath("//*[@data-test='nav-cart']");
    private final By contadorCarrito = By.xpath("//*[@data-test='cart-quantity']");

    public MenuPage(WebDriver driver) {
        super(driver);
    }

    public void irAIniciarSesion() {
        hacerClic(enlaceIniciarSesion);
    }

    public void seleccionarCategoria(String nombreCategoria) {
        // Depende del nombre recibido, por eso se construye aquí.
        By opcionCategoria = By.xpath(
                "//ul[@aria-label='nav-categories']//a[normalize-space()='" + nombreCategoria + "']");

        hacerClic(botonCategorias);
        hacerClic(opcionCategoria);
    }

    public void irAlCarrito() {
        hacerClic(enlaceCarrito);
    }

    public boolean esperarCantidadCarrito(int cantidad) {
        return wait.until(ExpectedConditions.textToBe(contadorCarrito, String.valueOf(cantidad)));
    }
}