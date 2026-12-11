package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.*;
import utils.ConfigReades;

import java.net.MalformedURLException;
import java.net.URI;

@Listeners(utils.TestListener.class)
public class BaseTest {

    // Driver compartido con las clases hijas (protected).
    protected WebDriver driver;

    // Devuelve el navegador para que el listener pueda tomar capturas de los fallos.
    public WebDriver getDriver() {
        return driver;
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
            navegador = ConfigReades.get("nombre.navegador");
        }
        boolean headless = Boolean.parseBoolean(ConfigReades.get("navegador.headless"));
        boolean remota = Boolean.parseBoolean(ConfigReades.get("ejecucion.remota"));

        logger.info("Abriendo el navegador '{}', headless: {}, remota: {}.", navegador, headless, remota);

        if (navegador.equalsIgnoreCase("chrome")) {
            ChromeOptions opciones = new ChromeOptions();
            if (headless) {
                opciones.addArguments("--headless=new");
            }
            if (remota) {
                driver = new RemoteWebDriver(URI.create(ConfigReades.get("grid.url")).toURL(), opciones);
            } else {
                driver = new ChromeDriver(opciones);
            }
        } else if (navegador.equalsIgnoreCase("edge")) {
            EdgeOptions opciones = new EdgeOptions();
            if (headless) {
                opciones.addArguments("--headless=new");
            }
            if (remota) {
                driver = new RemoteWebDriver(URI.create(ConfigReades.get("grid.url")).toURL(), opciones);
            } else {
                driver = new EdgeDriver(opciones);
            }
        } else if (navegador.equalsIgnoreCase("firefox")) {
            FirefoxOptions opciones = new FirefoxOptions();
            if (headless) {
                opciones.addArguments("-headless");
            }
            if (remota) {
                driver = new RemoteWebDriver(URI.create(ConfigReades.get("grid.url")).toURL(), opciones);
            } else {
                driver = new FirefoxDriver(opciones);
            }
        } else {
            logger.error("El navegador '{}' no es compatible. Revisa la propiedad 'nombre.navegador'.", navegador);
            throw new RuntimeException("Error: El navegador especificado no es compatible.");
        }

        if (headless) {
            // En headless se define el tamaño para mantener el diseño de escritorio.
            int ancho = Integer.parseInt(ConfigReades.get("navegador.ancho"));
            int alto = Integer.parseInt(ConfigReades.get("navegador.alto"));
            driver.manage().window().setSize(new Dimension(ancho, alto));
        } else {
            driver.manage().window().maximize();
        }
        driver.get(ConfigReades.get("url.base"));
    }

    // Se ejecuta incluso si falla la preparacion o la prueba.
    // Cierra el navegador y libera los recursos.
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            logger.info("Cerrando el navegador.");
            driver.quit();
        }
    }
}
