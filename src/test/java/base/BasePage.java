package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.List;

public class BasePage {

    // Registra los mensajes de BasePage usando la configuración de Log4j.
    private static final Logger logger = LogManager.getLogger(BasePage.class);

    // Driver compartido con las páginas hijas.
    protected final WebDriver driver;

    // Espera explícita reutilizable por las páginas hijas.
    protected final WebDriverWait wait;

    // Constructor: recibe el driver desde el test y configura la espera explícita
    public BasePage(WebDriver driver) {
        this.driver = driver;
        int tiempoDeEspera = Integer.parseInt(ConfigReader.get("espera.segundos"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(tiempoDeEspera));
    }

    // Espera hasta que el elemento sea visible en pantalla y lo devuelve.
    public WebElement esperarElementoVisible(By locator) {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );
        return element;
    }

    // Espera a que exista al menos un elemento y todos los encontrados sean visibles; devuelve la lista.
    public List<WebElement> obtenerElementos(By localizador) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(localizador));
    }

    // Espera hasta que el elemento esté visible y habilitado, y lo devuelve.
    public WebElement esperarElementoClickeable(By locator) {
        WebElement element = wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        );
        return element;
    }

    // Cierra el banner de cookies solo si aparece.
    public void cerrarCookiesSiAparece(By locator) {
        try {
            WebElement element = esperarElementoClickeable(locator);
            element.click();
        } catch (TimeoutException e) {
            logger.info("El banner de cookies no estuvo disponible para cerrar; la prueba continúa");
        }
    }

    // Espera el elemento, borra el contenido previo del campo y escribe el texto indicado.
    public void escribirTexto(By locator, String texto) {
        WebElement element = esperarElementoVisible(locator);
        element.clear();
        element.sendKeys(texto);
    }

    // Espera el elemento y le hace clic.
    public void hacerClic(By locator) {
        WebElement element = esperarElementoClickeable(locator);
        element.click();
    }

    // Espera el checkbox y lo marca solo si todavía no está seleccionado.
    public void marcarCheckbox(By locator) {
        try {
            WebElement checkbox = esperarElementoClickeable(locator);
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        } catch (StaleElementReferenceException e) {
            WebElement checkbox = esperarElementoClickeable(locator);
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        }
    }

    // Espera que la URL coincida exactamente y devuelve true; si vence la espera, lanza TimeoutException.
    public boolean esperarUrl(String urlEsperada) {
        return wait.until(ExpectedConditions.urlToBe(urlEsperada));
    }

    // Espera hasta que el elemento sea visible y devuelve su texto mostrado.
    public String obtenerTextoVisible(By locator) {
        WebElement element = esperarElementoVisible(locator);
        return element.getText();
    }

    // Espera el elemento y desplaza la página con JavaScript para centrarlo verticalmente en la pantalla.
    public void hacerScrollHastaElemento(By locator) {
        WebElement element = esperarElementoVisible(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    // Espera la lista desplegable y selecciona una opción por su atributo value.
    public void seleccionarPorValor(By locator, String valor) {
        WebElement element = esperarElementoVisible(locator);
        Select select = new Select(element);
        select.selectByValue(valor);
    }

}
