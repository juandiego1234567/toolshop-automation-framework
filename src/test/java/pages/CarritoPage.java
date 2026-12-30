package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CarritoPage extends BasePage {

    private final By nombreProducto = By.xpath("//*[@data-test='product-title']");
    private final By campoCantidad = By.xpath("//*[@data-test='product-quantity']");
    private final By precioUnitario = By.xpath("//*[@data-test='product-price']");
    private final By totalCarrito = By.xpath("//*[@data-test='cart-total']");
    private final By botonEliminar = By.xpath("//tbody//*[contains(@class,'btn-danger')]");
    private final By mensajeError = By.xpath("//*[@id='toast-container']/*");

    public CarritoPage(WebDriver driver) {
        super(driver);
    }

    public String obtenerNombre() {
        return obtenerTextoVisible(nombreProducto).trim();
    }

    public int obtenerCantidad() {
        return Integer.parseInt(esperarElementoVisible(campoCantidad).getDomProperty("value"));
    }

    public double obtenerPrecio() {
        return convertirPrecio(obtenerTextoVisible(precioUnitario));
    }

    public double obtenerTotal() {
        return convertirPrecio(obtenerTextoVisible(totalCarrito));
    }

    // Reemplaza la cantidad y sale del campo para que la página recalcule.
    public void cambiarCantidad(int cantidad) {
        esperarElementoVisible(campoCantidad)
                .sendKeys(Keys.chord(Keys.CONTROL, "a"), String.valueOf(cantidad), Keys.TAB);
    }

    // Espera hasta que el total en pantalla sea el esperado, por ejemplo $42.45.
    public boolean esperarTotal(String totalEsperado) {
        return wait.until(ExpectedConditions.textToBe(totalCarrito, totalEsperado));
    }

    public boolean esperarCantidad(int cantidadEsperada) {
        return wait.until(ExpectedConditions.attributeToBe(
                campoCantidad, "value", String.valueOf(cantidadEsperada)));
    }

    public boolean seMuestraMensajeError() {
        return esperarElementoVisible(mensajeError).isDisplayed();
    }

    public void eliminarProducto() {
        hacerClic(botonEliminar);
    }

    public boolean esperarProductoEliminado() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(nombreProducto));
    }

    private double convertirPrecio(String texto) {
        return Double.parseDouble(texto.replaceAll("[^0-9.]", ""));
    }
}