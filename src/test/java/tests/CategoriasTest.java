package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CategoriaPage;
import pages.MenuPage;
import utils.JsonDataReader;

import java.util.List;

public class CategoriasTest extends BaseTest {

    private JsonNode leerDatos() {
        return new JsonDataReader().leerJson("categorias.json");
    }

    @DataProvider(name = "categorias")
    public Object[][] categorias() {
        JsonNode lista = leerDatos().required("categorias");
        Object[][] filas = new Object[lista.size()][1];
        for (int i = 0; i < lista.size(); i++) {
            filas[i][0] = lista.get(i);
        }
        return filas;
    }

    @Test(dataProvider = "categorias", groups = {"smoke", "positive"},
            description = "Verifica la navegación a cada categoría desde el menú")
    @Feature("Categorías")
    public void navegarACategoria(JsonNode categoria) {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());

        String nombre = categoria.required("nombre").asText();

        Allure.step("Seleccionar la categoría " + nombre, () -> {
            menuPage.seleccionarCategoria(nombre);
        });

        Allure.step("Validar la URL y el título de la categoría", () -> {
            Assert.assertTrue(categoriaPage.esperarUrl(categoria.required("url").asText()),
                    "No se abrió la URL de la categoría " + nombre);
            Assert.assertEquals(categoriaPage.obtenerTitulo(), categoria.required("titulo").asText(),
                    "El título de la categoría no coincide");
        });
    }

    @Test(groups = "positive", description = "Verifica el orden de productos por precio ascendente")
    @Feature("Categorías")
    public void ordenarProductosPorPrecio() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir una categoría", () -> {
            menuPage.seleccionarCategoria(datos.required("categorias").get(0).required("nombre").asText());
        });

        Allure.step("Ordenar de menor a mayor precio", () -> {
            categoriaPage.ordenarPor(datos.required("orden").asText());
        });

        Allure.step("Validar el orden de los precios", () -> {
            List<Double> precios = categoriaPage.obtenerPreciosProductos();
            Assert.assertEquals(precios, precios.stream().sorted().toList(),
                    "Los precios no están ordenados de menor a mayor");
        });
    }

    @Test(groups = "positive", description = "Verifica el filtro de productos dentro de una categoría")
    @Feature("Categorías")
    public void filtrarProductos() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        JsonNode datos = leerDatos();
        String filtro = datos.required("filtro").asText();

        Allure.step("Abrir una categoría", () -> {
            menuPage.seleccionarCategoria(datos.required("categorias").get(0).required("nombre").asText());
        });

        Allure.step("Aplicar el filtro " + filtro, () -> {
            categoriaPage.filtrarPor(filtro);
        });

        Allure.step("Validar los productos filtrados", () -> {
            List<String> nombres = categoriaPage.obtenerNombresProductos();
            Assert.assertTrue(nombres.stream()
                            .allMatch(nombre -> nombre.toLowerCase().contains(filtro.toLowerCase())),
                    "Hay productos que no corresponden al filtro: " + nombres);
        });
    }

    @Test(groups = "negative", description = "Verifica el mensaje en una categoría sin productos")
    @Feature("Categorías")
    public void mostrarMensajeEnCategoriaSinProductos() {

        MenuPage menuPage = new MenuPage(getDriver());
        CategoriaPage categoriaPage = new CategoriaPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir una categoría sin productos", () -> {
            menuPage.seleccionarCategoria(datos.required("categoriaSinProductos").asText());
        });

        Allure.step("Validar el mensaje de categoría sin productos", () -> {
            Assert.assertEquals(categoriaPage.obtenerMensajeSinProductos(),
                    datos.required("mensajeSinProductos").asText(),
                    "Debería informarse que la categoría no tiene productos");
        });
    }
}