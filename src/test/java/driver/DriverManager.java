package driver;

import org.openqa.selenium.WebDriver;

public final class DriverManager {

    // Cada hilo tiene su propio espacio para guardar el navegador.
    private static final ThreadLocal<WebDriver> navegadores = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void guardarDriver(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("No se puede guardar un navegador nulo.");
        }
        if (navegadores.get() != null) {
            throw new IllegalStateException("Este hilo ya tiene un navegador. Debe cerrarlo primero.");
        }
        navegadores.set(driver);
    }

    // Devuelve null si la preparacion fallo antes de crear el navegador.
    public static WebDriver obtenerDriver() {
        return navegadores.get();
    }

    public static void cerrarDriver() {
        WebDriver driver = navegadores.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            // Libera la referencia incluso si el navegador falla al cerrar.
            navegadores.remove();
        }
    }
}
