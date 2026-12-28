package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductoPage extends BasePage {

    private final By nombreProducto = By.xpath("//h1[@data-test='product-name']");
    private final By precio = By.xpath("//*[@data-test='unit-price']");
    private final By campoCantidad = By.xpath("//*[@data-test='quantity']");
    private final By botonAumentar = By.xpath("//*[@data-test='increase-quantity']");
    private final By botonDisminuir = By.xpath("//*[@data-test='decrease-quantity']");
    private final By botonAgregarCarrito = By.xpath("//*[@data-test='add-to-cart']");

    public ProductoPage(WebDriver driver) {
        super(driver);
    }

    public String obtenerNombre() {
        return obtenerTextoVisible(nombreProducto).trim();
    }

    public double obtenerPrecio() {
        return Double.parseDouble(obtenerTextoVisible(precio).replaceAll("[^0-9.]", ""));
    }

    // Aumenta la cantidad hasta llegar al valor indicado.
    public void seleccionarCantidad(int cantidad) {
        for (int actual = obtenerCantidad(); actual < cantidad; actual++) {
            hacerClic(botonAumentar);
        }
    }

    public void disminuirCantidad() {
        hacerClic(botonDisminuir);
    }

    public int obtenerCantidad() {
        return Integer.parseInt(esperarElementoVisible(campoCantidad).getDomProperty("value"));
    }

    public void agregarAlCarrito() {
        hacerClic(botonAgregarCarrito);
    }
}