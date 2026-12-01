package exportacion;

import org.bson.Document;
import org.bson.json.JsonWriterSettings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class ExportadorJson {

    public boolean exportar(String rutaFichero, String nombreRaiz, List<Document> documentos) {
        try {
            Path ruta = Paths.get(rutaFichero);
            if (ruta.getParent() != null) {
                Files.createDirectories(ruta.getParent());
            }

            // La lista se mete dentro de un documento raiz para que el JSON sea valido
            Document raiz = new Document(nombreRaiz, documentos);
            JsonWriterSettings ajustes = JsonWriterSettings.builder().indent(true).build();
            String json = raiz.toJson(ajustes);

            Files.writeString(ruta, json, StandardCharsets.UTF_8);
            return true;

        } catch (IOException e) {
            System.out.println("Error al escribir el fichero JSON: " + e.getMessage());
            return false;
        } catch (RuntimeException e) {
            System.out.println("Error al generar el JSON: " + e.getMessage());
            return false;
        }
    }
}