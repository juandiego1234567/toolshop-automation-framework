package utils;

import net.datafaker.Faker;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Locale;

public class DataGenerator {

    // Generador de datos falsos de Datafaker, configurado en español.
    private static final Faker generadorDatos = new Faker(Locale.forLanguageTag("es"));

    public static String generarCedula() {
        return RandomStringUtils.insecure().nextNumeric(10);
    }

    public static String generarNombre() {
        return generadorDatos.name().firstName();
    }

    public static String generarApellido() {
        return generadorDatos.name().lastName();
    }

    // Correo distinto en cada ejecución y sin tildes.
    public static String generarCorreo() {
        return "qa." + RandomStringUtils.insecure().nextAlphanumeric(10).toLowerCase() + "@example.com";
    }

    // El prefijo garantiza mayúscula, minúscula, número y símbolo.
    public static String generarContrasena() {
        return "Qa7#" + RandomStringUtils.insecure().nextAlphanumeric(8);
    }

    public static String generarTelefono() {
        return "3" + RandomStringUtils.insecure().nextNumeric(9);
    }
}