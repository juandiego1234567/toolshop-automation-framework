package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class MenuPage extends BasePage {

    private final By enlaceIniciarSesion = By.xpath("//a[@data-test='nav-sign-in']");
    private final By botonCategorias = By.xpath("//button[@data-test='nav-categories']");

    public MenuPage(WebDriver driver) {
        super(driver);
    }

    public void irAIniciarSesion(){
        hacerClic(enlaceIniciarSesion);
    }

    public void seleccionarCategoria(String nombreCategoria){
        By opcionCategoria = By.xpath("//ul[@aria-label='nav-categories']//a[normalize-space()='" + nombreCategoria + "']");

        hacerClic(botonCategorias);
        hacerClic(opcionCategoria);
    }

    public boolean esperarCantidadCarrito(int cantidad) {
        return wait.until(ExpectedConditions.textToBe(
                By.xpath("//*[@data-test='cart-quantity']"), String.valueOf(cantidad)));
    }
}