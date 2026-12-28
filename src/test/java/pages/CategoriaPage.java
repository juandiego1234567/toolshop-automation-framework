package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class CategoriaPage extends BasePage {

    private final By titulo = By.xpath("//h2[@data-test='page-title']");
    private final By listaOrdenar = By.xpath("//select[@data-test='sort']");
    private final By nombresProductos = By.xpath("//*[@data-test='product-name']");
    private final By preciosProductos = By.xpath("//*[@data-test='product-price']");
    private final By ordenCompletado = By.xpath("//*[@data-test='sorting_completed']");
    private final By filtroCompletado = By.xpath("//*[@data-test='filter_completed']");
    private final By mensajeSinProductos = By.xpath("//*[normalize-space(text())='No se encontraron productos.']");

    public CategoriaPage(WebDriver driver) {
        super(driver);
    }

    public String obtenerTitulo() {
        return obtenerTextoVisible(titulo);
    }

    // Valores esperados: "name,asc", "name,desc", "price,asc", "price,desc".
    public void ordenarPor(String valor) {
        seleccionarPorValor(listaOrdenar, valor);
        esperarElementoVisible(ordenCompletado);
    }

    public void filtrarPor(String nombreFiltro) {
        By casilla = By.xpath("//label[normalize-space()='" + nombreFiltro + "']/input");
        marcarCheckbox(casilla);
        esperarElementoVisible(filtroCompletado);
    }

    public List<String> obtenerNombresProductos() {
        List<String> nombres = new ArrayList<>();

        for (WebElement elemento : obtenerElementos(nombresProductos)) {
            nombres.add(elemento.getText().trim());
        }

        return nombres;
    }

    // Obtiene los precios como números; espera punto decimal, por ejemplo $14.15.
    public List<Double> obtenerPreciosProductos() {
        List<Double> precios = new ArrayList<>();

        for (WebElement elemento : obtenerElementos(preciosProductos)) {
            String precioTexto = elemento.getText().replaceAll("[^0-9.]", "");
            precios.add(Double.parseDouble(precioTexto));
        }

        return precios;
    }

    public String obtenerMensajeSinProductos() {
        return obtenerTextoVisible(mensajeSinProductos);
    }

    // Abre el detalle de un producto visible en la lista.
    public void abrirProducto(String nombre) {
        hacerClic(By.xpath(
                "//*[@data-test='product-name' and normalize-space()='" + nombre + "']"));
    }

}