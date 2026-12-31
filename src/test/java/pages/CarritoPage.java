package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CarritoPage extends BasePage {

    private final By nombreProducto = By.xpath("//*[@data-test='product-title']");
    private final By campoCantidad = By.xpath("//*[@data-test='product-quantity']");
    private final By precioUnitario = By.xpath("//*[@data-test='product-price']");
    private final By totalCarrito = By.xpath("//*[@data-test='cart-total']");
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
        WebElement campo = esperarElementoVisible(campoCantidad);
        campo.clear();
        campo.sendKeys(String.valueOf(cantidad), Keys.TAB);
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

    public void eliminarProducto(String nombre) {
        for (WebElement producto : obtenerElementos(nombreProducto)) {
            if (producto.getText().replace('\u00A0', ' ').trim().equals(nombre)) {
                WebElement fila = producto.findElement(By.xpath("./ancestor::tr"));
                WebElement boton = fila.findElement(By.cssSelector("a.btn-danger"));
                wait.until(ExpectedConditions.elementToBeClickable(boton)).click();
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró el producto en el carrito: " + nombre);
    }

    // Espera hasta que el producto indicado ya no esté en el carrito.
    public boolean esperarProductoEliminado(String nombre) {
        return wait.until(driver -> {
            try {
                for (WebElement producto : driver.findElements(nombreProducto)) {
                    String nombreEnCarrito = producto.getText().replace('\u00A0', ' ').trim();
                    if (nombreEnCarrito.equals(nombre)) {
                        return false; // El producto sigue en el carrito; se vuelve a comprobar.
                    }
                }
                return true; // El producto ya no aparece en el carrito.
            } catch (StaleElementReferenceException e) {
                // El carrito se está actualizando; se comprueba otra vez.
                return false;
            }
        });
    }

    private double convertirPrecio(String texto) {
        return Double.parseDouble(texto.replaceAll("[^0-9.]", ""));
    }
}