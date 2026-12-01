package idao;

import org.bson.Document;

public interface IMetadatosDao {

    // Devuelve un documento con el nombre de la base de datos y sus colecciones, o null si falla
    Document obtenerMetadatos();
}