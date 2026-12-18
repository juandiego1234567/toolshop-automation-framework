package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public class JsonDataReader {

    private final ObjectMapper lector = new ObjectMapper();

    // Busca el archivo en testdata y convierte su contenido en datos JSON.
    public JsonNode leerJson(String nombreArchivo) {
        String ruta = "testdata/" + nombreArchivo;

        try (InputStream archivo = getClass().getClassLoader().getResourceAsStream(ruta)) {
            if (archivo == null) {
                throw new IllegalArgumentException("No se encontro el archivo JSON: " + ruta);
            }

            JsonNode datos = lector.readTree(archivo);
            if (datos == null || datos.isMissingNode() || datos.isNull()) {
                throw new IllegalArgumentException("El archivo JSON no contiene datos: " + ruta);
            }
            return datos;
        } catch (IOException e) {
            // No incluye el contenido del archivo, que puede contener credenciales.
            throw new IllegalStateException("No se pudo leer el archivo JSON: " + ruta, e);
        }
    }
}
