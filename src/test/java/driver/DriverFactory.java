package driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import utils.ConfigReader;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Locale;

public final class DriverFactory {

    private static final Logger logger = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    // Construye el navegador; BaseTest conserva la preparacion y el cierre.
    public static WebDriver crearDriver(String navegador, boolean headless, boolean remota)
            throws MalformedURLException {

        switch (navegador.toLowerCase(Locale.ROOT)) {
            case "chrome": {
                ChromeOptions opciones = new ChromeOptions();
                if (headless) {
                    opciones.addArguments("--headless=new");
                }
                if (remota) {
                    return new RemoteWebDriver(URI.create(ConfigReader.get("grid.url")).toURL(), opciones);
                }
                return new ChromeDriver(opciones);
            }

            case "edge": {
                EdgeOptions opciones = new EdgeOptions();
                if (headless) {
                    opciones.addArguments("--headless=new");
                }
                if (remota) {
                    return new RemoteWebDriver(URI.create(ConfigReader.get("grid.url")).toURL(), opciones);
                }
                return new EdgeDriver(opciones);
            }

            case "firefox": {
                FirefoxOptions opciones = new FirefoxOptions();
                if (headless) {
                    opciones.addArguments("-headless");
                }
                if (remota) {
                    return new RemoteWebDriver(URI.create(ConfigReader.get("grid.url")).toURL(), opciones);
                }
                return new FirefoxDriver(opciones);
            }

            default: {
                logger.error("El navegador '{}' no es compatible. Revisa la propiedad 'nombre.navegador'.", navegador);
                throw new RuntimeException("Error: El navegador especificado no es compatible.");
            }
        }
    }
}
