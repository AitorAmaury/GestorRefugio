package conexion;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class ConexionMongo {

    // Direccion del servidor local, con 3 segundos de espera maxima
    private static final String URI = "mongodb://localhost:27017/?serverSelectionTimeoutMS=3000";
    private static final String NOMBRE_BD = "refugio_animales";

    // Unica instancia de la clase (Singleton)
    private static ConexionMongo instancia;

    private MongoClient cliente;
    private MongoDatabase baseDatos;

    // Constructor privado: nadie puede crear otra conexion con new
    private ConexionMongo() {
        cliente = MongoClients.create(URI);
        baseDatos = cliente.getDatabase(NOMBRE_BD);
    }

    public static ConexionMongo getInstancia() {
        if (instancia == null) {
            instancia = new ConexionMongo();
        }
        return instancia;
    }

    public MongoDatabase getBaseDatos() {
        return baseDatos;
    }

    public MongoClient getCliente() {
        return cliente;
    }

    // El driver no conecta hasta que se hace la primera operacion,
    // asi que se envia un ping para comprobar que el servidor responde
    public boolean probarConexion() {
        try {
            Document ping = new Document("ping", 1);
            baseDatos.runCommand(ping);
            return true;
        } catch (MongoException e) {
            System.out.println("No se ha podido conectar con MongoDB: " + e.getMessage());
            return false;
        }
    }

    public void cerrar() {
        if (cliente != null) {
            cliente.close();
            cliente = null;
            baseDatos = null;
            instancia = null;
        }
    }
}