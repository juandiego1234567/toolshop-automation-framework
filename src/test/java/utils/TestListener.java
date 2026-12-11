package utils;

import base.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

// TestNG llama a estos metodos automaticamente cuando las pruebas inician, terminan o fallan.
// Reporter guarda los mensajes en TestNG y Log4j los muestra en consola y archivo.
public class TestListener implements ITestListener, IConfigurationListener {

    private static final Logger logger = LogManager.getLogger(TestListener.class);

    // Registra el inicio del grupo de pruebas definido en TestNG.
    @Override
    public void onStart(ITestContext contexto) {
        registrarInfo("[INICIO DE EJECUCION] " + contexto.getName());
    }

    // Muestra el nombre del test que esta por ejecutarse.
    @Override
    public void onTestStart(ITestResult resultado) {
        registrarInfo("[INICIO] " + resultado.getName());
    }

    // Informa que el test termino correctamente.
    @Override
    public void onTestSuccess(ITestResult resultado) {
        registrarInfo("[APROBADA] " + resultado.getName());
    }

    // Si falla un test, registra el error e intenta guardar una captura.
    @Override
    public void onTestFailure(ITestResult resultado) {
        registrarFallo(resultado, "PRUEBA FALLIDA");
    }

    // Detecta fallos en la preparacion o limpieza, como @BeforeMethod y @AfterMethod.
    @Override
    public void onConfigurationFailure(ITestResult resultado) {
        registrarFallo(resultado, "CONFIGURACION FALLIDA");
    }

    // Informa que TestNG marco el test como omitido, no como aprobado o fallido.
    @Override
    public void onTestSkipped(ITestResult resultado) {
        registrarInfo("[OMITIDA] " + resultado.getName());
    }

    // Al finalizar el grupo de pruebas, muestra el total de aprobadas, fallidas y omitidas.
    @Override
    public void onFinish(ITestContext contexto) {
        int pruebasAprobadas = contexto.getPassedTests().size();
        int pruebasFallidas = contexto.getFailedTests().size();
        int pruebasOmitidas = contexto.getSkippedTests().size();

        registrarInfo("[FIN DE EJECUCION] Aprobadas: " + pruebasAprobadas  + " | Fallidas: " + pruebasFallidas  + " | Omitidas: " + pruebasOmitidas);
    }

    // Guarda el mensaje en TestNG y lo registra con nivel INFO en Log4j, sin duplicarlo en consola.
    private void registrarInfo(String mensaje) {
        Reporter.log(mensaje);
        logger.info(mensaje);
    }

    // Los eventos de fallo llaman a este metodo para mostrar el error y solicitar la captura.
    private void registrarFallo(ITestResult resultado, String tipoFallo) {
        String mensaje = "[" + tipoFallo + "] " + resultado.getName();
        Reporter.log(mensaje);

        Throwable errorDelTest = resultado.getThrowable();
        logger.error(mensaje, errorDelTest);
        if (errorDelTest != null) {
            Reporter.log("[ERROR] " + errorDelTest);
        }

        guardarCaptura(resultado);
    }


    // Guarda un PNG del fallo y lo adjunta a Allure antes de cerrar el navegador.
    private void guardarCaptura(ITestResult resultado) {
        if (!(resultado.getInstance() instanceof BaseTest pruebaBase)
                || !(pruebaBase.getDriver() instanceof TakesScreenshot capturador)) {
            String mensaje = "[CAPTURA NO DISPONIBLE] No hay un navegador que permita capturas.";
            Reporter.log(mensaje);
            logger.warn(mensaje);
            return;
        }

        try {
            File imagen = capturador.getScreenshotAs(OutputType.FILE);
            File rutaCaptura = new File("screenshots", "captura_" + UUID.randomUUID() + ".png");
            FileUtils.copyFile(imagen, rutaCaptura);

            resultado.setAttribute("captura", rutaCaptura.getAbsolutePath());
            registrarInfo("[CAPTURA GUARDADA] " + rutaCaptura.getAbsolutePath());
            try (InputStream captura = new FileInputStream(rutaCaptura)) {
                Allure.attachment("Captura de " + resultado.getName(), "image/png", captura,
                        AttachmentOptions.withFileExtension(".png"));
            }
        } catch (IOException | WebDriverException errorCaptura) {
            Reporter.log("[ERROR DE CAPTURA] " + resultado.getName() + ": " + errorCaptura);
            logger.error("[ERROR DE CAPTURA] " + resultado.getName(), errorCaptura);
        }
    }
}

