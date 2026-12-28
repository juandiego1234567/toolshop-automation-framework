package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.MenuPage;
import pages.LoginPage;
import pages.MiCuentaPage;
import utils.JsonDataReader;

public class LoginTest extends BaseTest {

    @Test(groups = "smoke", description = "Verifica que el formulario de inicio de sesión esté visible y disponible")
    @Feature("Inicio de sesión")
    public void visualizarFormularioDeInicioDeSesion() {

        MenuPage menuPage = new MenuPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        Allure.step("Abrir la página de inicio de sesión", () -> {
            menuPage.irAIniciarSesion();
        });

        Allure.step("Validar el campo de correo", () -> {
            Assert.assertTrue(loginPage.estaDisponibleCampoCorreo(),
                    "El campo de correo debería estar habilitado");
        });

        Allure.step("Validar el campo de contraseña", () -> {
            Assert.assertTrue(loginPage.estaDisponibleCampoContrasena(),
                    "El campo de contraseña debería estar habilitado");
        });

        Allure.step("Validar el botón de inicio de sesión", () -> {
            Assert.assertTrue(loginPage.estaDisponibleBotonIniciarSesion(),
                    "El botón de inicio de sesión debería estar habilitado");
        });
    }

    @Test(groups = {"smoke", "positive"}, description = "Verifica el inicio de sesión con credenciales válidas")
    @Feature("Inicio de sesión")
    public void iniciarSesionConCredencialesValidas() {

        MenuPage menuPage = new MenuPage(getDriver());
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
            menuPage.irAIniciarSesion();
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

    @Test(groups = "negative", description = "Verifica que se rechace el inicio de sesión con una contraseña incorrecta")
    @Feature("Inicio de sesión")
    public void iniciarSesionConContrasenaIncorrecta() {

        MenuPage menuPage = new MenuPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        JsonDataReader lector = new JsonDataReader();
        JsonNode datos = lector.leerJson("inicioSesionContrasenaIncorrecta.json");
        String correo = datos.required("correo").requireNonNull().asText();
        String contrasena = datos.required("contrasena").requireNonNull().asText();
        String urlEsperada = datos.required("urlEsperada").requireNonNull().asText();
        String mensajeEsperado = datos.required("mensajeEsperado").requireNonNull().asText();

        Allure.step("Abrir la página de inicio de sesión", () -> {
            menuPage.irAIniciarSesion();
        });

        Allure.step("Iniciar sesión con una contraseña incorrecta", () -> {
            loginPage.iniciarSesion(correo, contrasena);
        });

        Allure.step("Validar el mensaje de credenciales incorrectas", () -> {
            Assert.assertEquals(loginPage.obtenerMensajeError(), mensajeEsperado,
                    "El mensaje de error mostrado no coincide con '" + mensajeEsperado + "'");
        });

        Allure.step("Validar la URL de la página de inicio de sesión", () -> {
            Assert.assertTrue(loginPage.esperarUrl(urlEsperada),
                    "Con una contraseña incorrecta, el usuario debería permanecer en el inicio de sesión");
        });
    }

    @Test(groups = "negative", description = "Verifica que se rechace el inicio de sesión con un correo en formato inválido")
    @Feature("Inicio de sesión")
    public void iniciarSesionConCorreoEnFormatoInvalido() {

        MenuPage menuPage = new MenuPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        JsonDataReader lector = new JsonDataReader();
        JsonNode datos = lector.leerJson("inicioSesionCorreoInvalido.json");
        String correo = datos.required("correo").requireNonNull().asText();
        String contrasena = datos.required("contrasena").requireNonNull().asText();
        String urlEsperada = datos.required("urlEsperada").requireNonNull().asText();
        String mensajeEsperado = datos.required("mensajeEsperado").requireNonNull().asText();

        Allure.step("Abrir la página de inicio de sesión", () -> {
            menuPage.irAIniciarSesion();
        });

        Allure.step("Iniciar sesión con un correo en formato inválido", () -> {
            loginPage.iniciarSesion(correo, contrasena);
        });

        Allure.step("Validar el mensaje de formato de correo inválido", () -> {
            Assert.assertEquals(loginPage.obtenerMensajeCorreo(), mensajeEsperado,
                    "El mensaje del campo correo no coincide");
        });

        Allure.step("Validar la URL de la página de inicio de sesión", () -> {
            Assert.assertTrue(loginPage.esperarUrl(urlEsperada),
                    "Con un correo inválido, el usuario debería permanecer en el inicio de sesión");
        });
    }

    @Test(groups = "negative", description = "Verifica que no se permita iniciar sesión con los campos obligatorios vacíos")
    @Feature("Inicio de sesión")
    public void iniciarSesionConCamposVacios() {

        MenuPage menuPage = new MenuPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        JsonDataReader lector = new JsonDataReader();
        JsonNode datos = lector.leerJson("inicioSesionCamposVacios.json");
        String correo = datos.required("correo").requireNonNull().asText();
        String contrasena = datos.required("contrasena").requireNonNull().asText();
        String urlEsperada = datos.required("urlEsperada").requireNonNull().asText();
        String mensajeCorreoEsperado = datos.required("mensajeCorreoEsperado").requireNonNull().asText();
        String mensajeContrasenaEsperado = datos.required("mensajeContrasenaEsperado").requireNonNull().asText();

        Allure.step("Abrir la página de inicio de sesión", () -> {
            menuPage.irAIniciarSesion();
        });

        Allure.step("Enviar el formulario con los campos vacíos", () -> {
            loginPage.iniciarSesion(correo, contrasena);
        });

        Allure.step("Validar el mensaje del campo correo", () -> {
            Assert.assertEquals(loginPage.obtenerMensajeCorreo(), mensajeCorreoEsperado,
                    "El mensaje del campo correo no coincide");
        });

        Allure.step("Validar el mensaje del campo contraseña", () -> {
            Assert.assertEquals(loginPage.obtenerMensajeContrasena(), mensajeContrasenaEsperado,
                    "El mensaje del campo contraseña no coincide");
        });

        Allure.step("Validar la URL de la página de inicio de sesión", () -> {
            Assert.assertTrue(loginPage.esperarUrl(urlEsperada),
                    "Con los campos vacíos, el usuario debería permanecer en el inicio de sesión");
        });
    }
}