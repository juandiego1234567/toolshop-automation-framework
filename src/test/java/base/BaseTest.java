package base;

import driver.DriverFactory;
import driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import utils.ConfigReader;

import java.net.MalformedURLException;

@Listeners(utils.TestListener.class)
public class BaseTest {

    // Las pruebas y el listener reciben el navegador del hilo actual.
    public WebDriver getDriver() {
        return DriverManager.obtenerDriver();
    }

    // Inicializa el registro de mensajes de la clase actual utilizando la configuración de log4j2.xml.
    protected Logger logger = LogManager.getLogger(this.getClass());

    // Se ejecuta ANTES de cada método Test.
    // Abre el navegador local o en Grid, aplica headless y navega a la URL base.
    @BeforeMethod
    @Parameters("navegador")
    public void setup(@Optional("") String navegador) throws MalformedURLException {
        // Cada bloque de la suite paralela elige su navegador; las otras ejecuciones usan la configuracion.
        if (navegador.isEmpty()) {
            navegador = ConfigReader.get("nombre.navegador");
        }
        boolean headless = Boolean.parseBoolean(ConfigReader.get("navegador.headless"));
        boolean remota = Boolean.parseBoolean(ConfigReader.get("ejecucion.remota"));

        logger.info("Abriendo el navegador '{}', headless: {}, remota: {}.", navegador, headless, remota);

        WebDriver driver = DriverFactory.crearDriver(navegador, headless, remota);
        DriverManager.guardarDriver(driver);

        if (headless) {
            // En headless se define el tamaño para mantener el diseño de escritorio.
            int ancho = Integer.parseInt(ConfigReader.get("navegador.ancho"));
            int alto = Integer.parseInt(ConfigReader.get("navegador.alto"));
            driver.manage().window().setSize(new Dimension(ancho, alto));
        } else {
            driver.manage().window().maximize();
        }
        driver.get(ConfigReader.get("url.base"));
    }

    // Se ejecuta incluso si falla la preparacion o la prueba.
    // Cierra el navegador y libera los recursos.
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (getDriver() != null) {
            logger.info("Cerrando el navegador.");
        }
        DriverManager.cerrarDriver();
    }
}
