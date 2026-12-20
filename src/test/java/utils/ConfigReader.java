package utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class ConfigReader {

    // Almacena las propiedades del archivo config.properties.
    private static final Properties propiedades = new Properties();

    // Bloque static
    // Se utiliza para cargar automáticamente las propiedades del archivo.
    static {
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {

            // Si no encontró el archivo, "is" queda en null
            if (is == null) {
                throw new RuntimeException("No se encontró config.properties en src/test/resources");
            }

            // Carga config.properties en el objeto propiedades usando UTF-8 para conservar las tildes.
            propiedades.load(new InputStreamReader(is, StandardCharsets.UTF_8));
        } catch (IOException e) {
            // Captura los errores que puedan ocurrir durante la lectura del archivo.
            throw new RuntimeException("Error leyendo config.properties", e);
        }
    }

    // Recibe el nombre de una propiedad y devuelve su valor como texto.
    public static String get(String nombreDeLaPropiedad) {
        // Primero usa el valor enviado por consola con -D.
        String valor = System.getProperty(nombreDeLaPropiedad);

        // Si no se envio por consola, usa el valor del archivo.
        if (valor == null) {
            valor = propiedades.getProperty(nombreDeLaPropiedad);
        }

        if (valor == null) {
            throw new IllegalArgumentException("No existe la propiedad '" + nombreDeLaPropiedad
                    + "' en los parametros de consola ni en config.properties");
        }

        return valor.trim();
    }

}