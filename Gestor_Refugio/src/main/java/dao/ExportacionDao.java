package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import conexion.ConexionMongo;
import idao.IExportacionDao;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class ExportacionDao implements IExportacionDao {

    private MongoDatabase baseDatos;

    public ExportacionDao() {
        baseDatos = ConexionMongo.getInstancia().getBaseDatos();
    }

    @Override
    public List<Document> obtenerDocumentos(String nombreColeccion) {
        List<Document> lista = new ArrayList<>();
        try {
            MongoCollection<Document> coleccion = baseDatos.getCollection(nombreColeccion);
            for (Document doc : coleccion.find(Filters.eq("eliminado", false)).sort(Sorts.ascending("_id"))) {
                // El campo eliminado es interno de la aplicacion y no se exporta
                doc.remove("eliminado");
                lista.add(doc);
            }
            return lista;
        } catch (MongoException e) {
            System.out.println("Error al leer la coleccion " + nombreColeccion + ": " + e.getMessage());
            return null;
        }
    }
}