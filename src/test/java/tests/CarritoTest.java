package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CarritoPage;
import pages.CategoriaPage;
import pages.MenuPage;
import pages.ProductoPage;
import utils.JsonDataReader;

public class CarritoTest extends BaseTest {

    private JsonNode leerDatos() {
        return new JsonDataReader().leerJson("carrito.json");
    }

    // Precondición común: un producto en el carrito y el carrito abierto.
    private void prepararCarritoConProducto(JsonNode datos) {
        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        ProductoPage productoPage = new ProductoPage(getDriver());

        menuPage.seleccionarCategoria(datos.required("categoria").asText());
        categoriaPage.abrirProducto(datos.required("nombre").asText());
        productoPage.agregarAlCarrito();
        // Espera a que el producto se agregue antes de abrir el carrito.
        menuPage.esperarCantidadCarrito(datos.required("cantidadInicial").asInt());
        menuPage.irAlCarrito();
    }

    @Test(groups = {"smoke", "positive"}, description = "Verifica que el producto agregado aparezca en el carrito")
    @Feature("Carrito")
    public void verProductoEnElCarrito() {

        CarritoPage carritoPage = new CarritoPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Agregar un producto y abrir el carrito", () -> {
            prepararCarritoConProducto(datos);
        });

        Allure.step("Validar nombre, cantidad, precio y total", () -> {
            Assert.assertEquals(carritoPage.obtenerNombre(), datos.required("nombre").asText(),
                    "El nombre del producto no coincide");
            Assert.assertEquals(carritoPage.obtenerCantidad(), datos.required("cantidadInicial").asInt(),
                    "La cantidad no coincide");
            Assert.assertEquals(carritoPage.obtenerPrecio(), datos.required("precio").asDouble(),
                    "El precio no coincide");
            Assert.assertEquals(carritoPage.obtenerTotal(), datos.required("precio").asDouble(),
                    "El total no coincide");
        });
    }

    @Test(groups = "positive", description = "Verifica que el total se recalcule al cambiar la cantidad")
    @Feature("Carrito")
    public void actualizarCantidadDelProducto() {

        CarritoPage carritoPage = new CarritoPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Agregar un producto y abrir el carrito", () -> {
            prepararCarritoConProducto(datos);
        });

        Allure.step("Cambiar la cantidad", () -> {
            carritoPage.cambiarCantidad(datos.required("cantidadNueva").asInt());
        });

        Allure.step("Validar el total recalculado", () -> {
            Assert.assertTrue(carritoPage.esperarTotal(datos.required("totalEsperado").asText()),
                    "El total no se recalculó correctamente");
        });
    }

    @Test(groups = "positive", description = "Verifica que se pueda eliminar un producto del carrito")
    @Feature("Carrito")
    public void eliminarProductoDelCarrito() {

        CarritoPage carritoPage = new CarritoPage(getDriver());
        JsonNode datos = leerDatos();
        String nombreProducto = datos.required("nombre").requireNonNull().asText();

        Allure.step("Agregar un producto y abrir el carrito", () -> {
            prepararCarritoConProducto(datos);
        });

        Allure.step("Eliminar el producto", () -> {
            carritoPage.eliminarProducto(nombreProducto);
        });

        Allure.step("Validar que el producto ya no aparezca", () -> {
            Assert.assertTrue(carritoPage.esperarProductoEliminado(nombreProducto),
                    "El producto sigue en el carrito");
        });
    }

    @Test(groups = "negative", description = "Verifica que el carrito no acepte una cantidad igual a cero")
    @Feature("Carrito")
    public void rechazarCantidadCeroEnElCarrito() {

        CarritoPage carritoPage = new CarritoPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Agregar un producto y abrir el carrito", () -> {
            prepararCarritoConProducto(datos);
        });

        Allure.step("Ingresar una cantidad inválida", () -> {
            carritoPage.cambiarCantidad(datos.required("cantidadInvalida").asInt());
        });

        Allure.step("Validar que se conserven la cantidad y el total", () -> {
            // El aviso desaparece solo, por eso se valida primero.
            Assert.assertTrue(carritoPage.seMuestraMensajeError(),
                    "Debería mostrarse un aviso de error");
            Assert.assertTrue(carritoPage.esperarCantidad(datos.required("cantidadInicial").asInt()),
                    "La cantidad inválida no fue rechazada");
            Assert.assertTrue(carritoPage.esperarTotal(datos.required("totalInicial").asText()),
                    "El total no debería cambiar");
        });
    }
}