package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CategoriaPage;
import pages.MenuPage;
import pages.ProductoPage;
import utils.JsonDataReader;

public class ProductoTest extends BaseTest {

    private JsonNode leerDatos() {
        return new JsonDataReader().leerJson("producto.json");
    }

    @Test(groups = {"smoke", "positive"}, description = "Verifica el nombre y el precio en el detalle del producto")
    @Feature("Producto")
    public void verDetalleDelProducto() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        ProductoPage productoPage = new ProductoPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir el producto", () -> {
            menuPage.seleccionarCategoria(datos.required("categoria").asText());
            categoriaPage.abrirProducto(datos.required("nombre").asText());
        });

        Allure.step("Validar el nombre y el precio", () -> {
            Assert.assertEquals(productoPage.obtenerNombre(), datos.required("nombre").asText(),
                    "El nombre del producto no coincide");
            Assert.assertEquals(productoPage.obtenerPrecio(), datos.required("precio").asDouble(),
                    "El precio del producto no coincide");
        });
    }

    @Test(groups = "positive", description = "Verifica que se agreguen varias unidades al carrito y que el contador refleje la cantidad")
    @Feature("Producto")
    public void agregarProductoAlCarrito() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        ProductoPage productoPage = new ProductoPage(getDriver());
        JsonNode datos = leerDatos();
        int cantidad = datos.required("cantidad").asInt();

        Allure.step("Abrir el producto", () -> {
            menuPage.seleccionarCategoria(datos.required("categoria").asText());
            categoriaPage.abrirProducto(datos.required("nombre").asText());
        });

        Allure.step("Seleccionar la cantidad y agregar al carrito", () -> {
            productoPage.seleccionarCantidad(cantidad);
            Assert.assertEquals(productoPage.obtenerCantidad(), cantidad,
                    "La cantidad seleccionada no coincide");
            productoPage.agregarAlCarrito();
        });

        Allure.step("Validar el contador del carrito", () -> {
            Assert.assertTrue(menuPage.esperarCantidadCarrito(cantidad),
                    "El contador del carrito no muestra la cantidad esperada");
        });
    }

    @Test(groups = "negative", description = "Verifica que la cantidad no pueda ser inferior al mínimo permitido")
    @Feature("Producto")
    public void impedirCantidadInferiorAlMinimo() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        ProductoPage productoPage = new ProductoPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir el producto", () -> {
            menuPage.seleccionarCategoria(datos.required("categoria").asText());
            categoriaPage.abrirProducto(datos.required("nombre").asText());
        });

        Allure.step("Intentar disminuir la cantidad mínima", () -> {
            productoPage.disminuirCantidad();
        });

        Allure.step("Validar que se mantenga la cantidad mínima", () -> {
            Assert.assertEquals(productoPage.obtenerCantidad(), datos.required("cantidadMinima").asInt(),
                    "La cantidad no debería bajar del mínimo");
        });
    }
}