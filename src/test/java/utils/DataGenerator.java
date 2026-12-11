package utils;

import net.datafaker.Faker;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Locale;

public class DataGenerator {

    // Generador de datos falsos de Datafaker, configurado en español.
    private static final Faker generadorDatos = new Faker(Locale.forLanguageTag("es"));

    public static String generarCedula(){
        return RandomStringUtils.insecure().nextNumeric(10);
    }

    public static String generarNombre(){
        return generadorDatos.name().firstName();
    }

    public static String generarApellido(){
        return generadorDatos.name().lastName();
    }

    public static String generarCorreo(){
        return generadorDatos.internet().emailAddress();
    }

    public static String generarContrasena(){
        return RandomStringUtils.insecure().nextAlphanumeric(10);
    }

}
