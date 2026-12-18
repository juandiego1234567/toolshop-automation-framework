package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.MiCuentaPage;
import utils.JsonDataReader;

public class LoginTest extends BaseTest {

    @Test(groups = "positive", description = "Verifica el inicio de sesión con credenciales válidas")
    @Feature("Inicio de sesión")
    public void iniciarSesionConCredencialesValidas(){

        // Cada ejecucion crea sus propias paginas con su propio navegador.
        HomePage homePage = new HomePage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());
        MiCuentaPage miCuentaPage = new MiCuentaPage(getDriver());

        // Los datos del escenario vienen del JSON.
        JsonDataReader lector = new JsonDataReader();
        JsonNode datos = lector.leerJson("inicioSesionValido.json");
        String correo = datos.required("correo").requireNonNull().asText();
        String contrasena = datos.required("contrasena").requireNonNull().asText();
        String urlEsperada = datos.required("urlEsperada").requireNonNull().asText();
        String tituloEsperado = datos.required("tituloEsperado").requireNonNull().asText();

        Allure.step("Abrir la página de inicio de sesión", () -> {
            homePage.irAIniciarSesion();
        });

        Allure.step("Iniciar sesión con credenciales válidas", () -> {
            loginPage.iniciarSesion(correo, contrasena);
        });

        Allure.step("Validar la URL de Mi cuenta", () -> {
            Assert.assertTrue(miCuentaPage.esperarUrl(urlEsperada),
                    "Después de iniciar sesión debería abrirse Mi cuenta");
        });

        Allure.step("Validar el título de Mi cuenta", () -> {
            Assert.assertEquals(miCuentaPage.obtenerTitulo(), tituloEsperado,
                    "El título mostrado después de iniciar sesión no coincide con '" + tituloEsperado + "'");
        });

    }

}
