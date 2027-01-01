package tests;

import base.BaseTest;
import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.MenuPage;
import pages.RegistroPage;
import utils.DataGenerator;
import utils.JsonDataReader;

public class RegistroTest extends BaseTest {

    private JsonNode leerDatos() {
        return new JsonDataReader().leerJson("registro.json");
    }

    private void abrirRegistro() {
        MenuPage menuPage = new MenuPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        menuPage.irAIniciarSesion();
        loginPage.irARegistro();
    }

    // Datos personales aleatorios y dirección tomada del JSON.
    private void llenarFormulario(JsonNode datos, String correo, String contrasena) {
        RegistroPage registroPage = new RegistroPage(getDriver());

        registroPage.llenarDatosPersonales(DataGenerator.generarNombre(),
                DataGenerator.generarApellido(),
                datos.required("fechaNacimiento").asText());
        registroPage.llenarDireccion(datos.required("pais").asText(),
                datos.required("codigoPostal").asText(),
                datos.required("numero").asText(),
                datos.required("calle").asText(),
                datos.required("ciudad").asText(),
                datos.required("estado").asText());
        registroPage.llenarDatosDeCuenta(DataGenerator.generarTelefono(), correo, contrasena);
    }

    @Test(groups = {"smoke", "positive"}, description = "Verifica el registro de un usuario nuevo")
    @Feature("Registro")
    public void registrarUsuarioNuevo() {

        RegistroPage registroPage = new RegistroPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir el formulario de registro", () -> {
            abrirRegistro();
        });

        Allure.step("Completar el formulario y registrar", () -> {
            llenarFormulario(datos, DataGenerator.generarCorreo(), DataGenerator.generarContrasena());
            registroPage.registrar();
        });

        Allure.step("Validar que se abra el inicio de sesión", () -> {
            Assert.assertTrue(registroPage.esperarUrl(datos.required("urlLogin").asText()),
                    "Después del registro debería abrirse el inicio de sesión");
        });
    }

    @Test(groups = "negative", description = "Verifica las validaciones al enviar el formulario vacío")
    @Feature("Registro")
    public void registrarConCamposVacios() {

        RegistroPage registroPage = new RegistroPage(getDriver());

        Allure.step("Abrir el formulario de registro", () -> {
            abrirRegistro();
        });

        Allure.step("Enviar el formulario vacío", () -> {
            registroPage.registrar();
        });

        Allure.step("Validar los errores de campos obligatorios", () -> {
            Assert.assertTrue(registroPage.seMuestraErrorNombre(), "Falta el error del nombre");
            Assert.assertTrue(registroPage.seMuestraErrorCorreo(), "Falta el error del correo");
            Assert.assertTrue(registroPage.seMuestraErrorContrasena(), "Falta el error de la contraseña");
        });
    }

    @Test(groups = "negative", description = "Verifica que no se registre un correo ya existente")
    @Feature("Registro")
    public void registrarConCorreoExistente() {

        RegistroPage registroPage = new RegistroPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir el formulario de registro", () -> {
            abrirRegistro();
        });

        Allure.step("Registrar con un correo existente", () -> {
            llenarFormulario(datos, datos.required("correoExistente").asText(),
                    DataGenerator.generarContrasena());
            registroPage.registrar();
        });

        Allure.step("Validar el error del registro", () -> {
            Assert.assertTrue(registroPage.seMuestraErrorRegistro(),
                    "Debería rechazarse un correo ya registrado");
        });
    }

    @Test(groups = "negative", description = "Verifica que se rechace una contraseña débil")
    @Feature("Registro")
    public void registrarConContrasenaDebil() {

        RegistroPage registroPage = new RegistroPage(getDriver());
        JsonNode datos = leerDatos();

        Allure.step("Abrir el formulario de registro", () -> {
            abrirRegistro();
        });

        Allure.step("Registrar con una contraseña débil", () -> {
            llenarFormulario(datos, DataGenerator.generarCorreo(),
                    datos.required("contrasenaDebil").asText());
            registroPage.registrar();
        });

        Allure.step("Validar el error de la contraseña", () -> {
            Assert.assertTrue(registroPage.seMuestraErrorContrasena(),
                    "Debería rechazarse una contraseña débil");
        });
    }
}