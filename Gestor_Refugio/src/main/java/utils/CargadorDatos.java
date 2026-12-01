package utils;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Indexes;
import conexion.ConexionMongo;
import org.bson.Document;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class CargadorDatos {

    private static final String CARPETA = "datos/";

    public static void cargarDatosIniciales() {
        cargarColeccion("refugio");
        cargarColeccion("animales");
        cargarColeccion("adoptantes");
        cargarColeccion("adopciones");
        crearIndices();
    }

    // Lee datos/<nombre>.json y lo inserta solo si la coleccion esta vacia
    private static void cargarColeccion(String nombre) {
        try {
            MongoDatabase baseDatos = ConexionMongo.getInstancia().getBaseDatos();
            MongoCollection<Document> coleccion = baseDatos.getCollection(nombre);

            long total = coleccion.countDocuments();
            if (total > 0) {
                return;
            }

            String ruta = CARPETA + nombre + ".json";
            String texto = Files.readString(Paths.get(ruta), StandardCharsets.UTF_8);

            // El fichero es un array JSON. Se mete dentro de un documento para poder
            // leerlo con Document.parse, que tambien entiende las fechas {"$date": ...}
            Document envoltorio = Document.parse("{\"lista\": " + texto + "}");
            List<Document> documentos = envoltorio.getList("lista", Document.class);

            coleccion.insertMany(documentos);
            System.out.println("Coleccion " + nombre + ": cargados " + documentos.size() + " documentos");

        } catch (IOException e) {
            System.out.println("No se ha podido leer el fichero de datos de " + nombre + ": " + e.getMessage());
        } catch (MongoException e) {
            System.out.println("Error de MongoDB al cargar " + nombre + ": " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("El fichero de " + nombre + " no tiene un JSON valido: " + e.getMessage());
        }
    }

    // Indices que aceleran las consultas cruzadas, las comprobaciones de bajas y los listados ordenados
    private static void crearIndices() {
        try {
            MongoDatabase baseDatos = ConexionMongo.getInstancia().getBaseDatos();

            baseDatos.getCollection("adopciones").createIndex(Indexes.ascending("dniAdoptante"));
            baseDatos.getCollection("adopciones").createIndex(Indexes.ascending("idAnimal"));
            baseDatos.getCollection("animales").createIndex(Indexes.ascending("estado"));
            baseDatos.getCollection("adoptantes").createIndex(Indexes.ascending("apellidos"));

        } catch (MongoException e) {
            System.out.println("Error de MongoDB al crear los indices: " + e.getMessage());
        }
    }
}