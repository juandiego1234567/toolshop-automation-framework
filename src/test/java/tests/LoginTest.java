package tests;

import base.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.MiCuentaPage;
import utils.ConfigReader;

public class LoginTest extends BaseTest {

    private HomePage homePage;
    private LoginPage loginPage;
    private MiCuentaPage miCuentaPage;

    @Test(groups = "positive", description = "Verifica el inicio de sesión con credenciales válidas")
    @Feature("Inicio de sesión")
    public void iniciarSesionConCredencialesValidas(){

        homePage = new HomePage(driver);
        loginPage = new LoginPage(driver);
        miCuentaPage = new MiCuentaPage(driver);

        String correo = ConfigReader.get("usuario.correo");
        String password = ConfigReader.get("usuario.password");
        String urlEsperada = ConfigReader.get("url.miCuenta");
        String tituloEsperado = ConfigReader.get("titulo.miCuenta");

        Allure.step("Abrir la página de inicio de sesión", () -> {
            homePage.irAIniciarSesion();
        });

        Allure.step("Iniciar sesión con credenciales válidas", () -> {
            loginPage.iniciarSesion(correo, password);
        });

        Allure.step("Validar la URL sea la URL de la vista Mi cuenta", () -> {
            Assert.assertTrue(miCuentaPage.esperarUrl(urlEsperada),
                    "La URL actual no corresponde a la vista Mi cuenta después del inicio de sesión");
        });

        Allure.step("Validar el título de Mi cuenta", () -> {
            Assert.assertEquals(miCuentaPage.obtenerTitulo(), tituloEsperado,
                    "El título de la página no coincide con el esperado: '" + tituloEsperado);
        });

    }

}
