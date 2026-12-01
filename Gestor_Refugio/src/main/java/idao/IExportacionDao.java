package idao;

import org.bson.Document;

import java.util.List;

public interface IExportacionDao {

    // Devuelve los documentos de una coleccion que no estan dados de baja, o null si falla la lectura
    List<Document> obtenerDocumentos(String nombreColeccion);
}