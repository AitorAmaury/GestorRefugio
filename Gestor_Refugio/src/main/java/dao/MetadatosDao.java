package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import conexion.ConexionMongo;
import idao.IMetadatosDao;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MetadatosDao implements IMetadatosDao {

    private MongoDatabase baseDatos;

    public MetadatosDao() {
        baseDatos = ConexionMongo.getInstancia().getBaseDatos();
    }

    @Override
    public Document obtenerMetadatos() {
        try {
            Document metadatos = new Document();
            metadatos.append("baseDatos", baseDatos.getName());

            List<Document> colecciones = new ArrayList<>();
            for (String nombre : baseDatos.listCollectionNames()) {
                MongoCollection<Document> coleccion = baseDatos.getCollection(nombre);

                Document infoColeccion = new Document();
                infoColeccion.append("nombre", nombre);
                infoColeccion.append("numeroDocumentos", coleccion.countDocuments());

                List<Document> indices = new ArrayList<>();
                for (Document indice : coleccion.listIndexes()) {
                    indices.add(documentoDeIndice(indice));
                }
                infoColeccion.append("indices", indices);

                colecciones.add(infoColeccion);
            }
            metadatos.append("colecciones", colecciones);

            return metadatos;

        } catch (MongoException e) {
            System.out.println("Error al leer los metadatos de la base de datos: " + e.getMessage());
            return null;
        }
    }

    // Prepara los datos de un indice: nombre, campos, tipo y si es unico
    private Document documentoDeIndice(Document indice) {
        String nombre = indice.getString("name");
        Document claves = indice.get("key", Document.class);

        String campos = "";
        String tipo = "simple";
        for (String campo : claves.keySet()) {
            Object valor = claves.get(campo);

            if (!campos.isEmpty()) {
                campos = campos + ", ";
            }
            campos = campos + campo + " (" + valor + ")";

            // Si el valor es un texto, el indice es especial (text, 2dsphere, hashed...)
            if (valor instanceof String) {
                tipo = valor.toString();
            }
        }

        if (claves.size() > 1 && tipo.equals("simple")) {
            tipo = "compuesto";
        }

        // El indice _id_ es siempre unico aunque no lo indique
        boolean unico = indice.getBoolean("unique", false);
        if (nombre.equals("_id_")) {
            unico = true;
        }

        Document info = new Document();
        info.append("nombre", nombre);
        info.append("campos", campos);
        info.append("tipo", tipo);
        info.append("unico", unico);
        return info;
    }
}