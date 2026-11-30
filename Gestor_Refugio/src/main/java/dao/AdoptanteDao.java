package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import idao.IAdoptanteDao;
import models.Adoptante;
import org.bson.Document;
import utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

public class AdoptanteDao implements IAdoptanteDao {

    private MongoCollection<Document> coleccion;
    private MongoCollection<Document> coleccionAdopciones;

    public AdoptanteDao() {
        MongoDatabase baseDatos = ConexionMongo.getInstancia().getBaseDatos();
        coleccion = baseDatos.getCollection("adoptantes");
        coleccionAdopciones = baseDatos.getCollection("adopciones");
    }

    @Override
    public List<Adoptante> listar() {
        List<Adoptante> lista = new ArrayList<>();
        try {
            for (Document doc : coleccion.find(Filters.eq("eliminado", false)).sort(Sorts.ascending("apellidos"))) {
                lista.add(documentoAAdoptante(doc));
            }
        } catch (MongoException e) {
            System.out.println("Error al leer los adoptantes: " + e.getMessage());
        }
        return lista;
    }

    // Solo devuelve adoptantes que no estan dados de baja
    @Override
    public Adoptante buscarPorDni(String dni) {
        try {
            Document doc = coleccion.find(Filters.and(
                    Filters.eq("_id", dni),
                    Filters.eq("eliminado", false))).first();
            if (doc == null) {
                return null;
            }
            return documentoAAdoptante(doc);
        } catch (MongoException e) {
            System.out.println("Error al buscar el adoptante: " + e.getMessage());
            return null;
        }
    }

    // Comprueba si el DNI ya esta usado, tambien por adoptantes dados de baja
    @Override
    public boolean existeDni(String dni) {
        try {
            long total = coleccion.countDocuments(Filters.eq("_id", dni));
            return total > 0;
        } catch (MongoException e) {
            System.out.println("Error al comprobar el DNI/NIE: " + e.getMessage());
            // Si no se puede comprobar se considera que existe para no arriesgarse a duplicarlo
            return true;
        }
    }

    @Override
    public boolean insertar(Adoptante adoptante) {
        try {
            coleccion.insertOne(adoptanteADocumento(adoptante));
            return true;
        } catch (MongoException e) {
            System.out.println("Error al guardar el adoptante: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean modificar(Adoptante adoptante) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", adoptante.getDni()),
                    Updates.combine(
                            Updates.set("nombre", adoptante.getNombre()),
                            Updates.set("apellidos", adoptante.getApellidos()),
                            Updates.set("telefono", adoptante.getTelefono()),
                            Updates.set("direccion", adoptante.getDireccion()),
                            Updates.set("email", adoptante.getEmail()),
                            Updates.set("preferencias.especies", adoptante.getEspeciesPreferidas()),
                            Updates.set("preferencias.edadMaxima", adoptante.getEdadMaximaPreferida())
                    )
            );
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al modificar el adoptante: " + e.getMessage());
            return false;
        }
    }

    // Tiene adopciones activas si hay alguna pendiente o aprobada que lo referencia
    @Override
    public boolean tieneAdopcionesActivas(String dni) {
        try {
            long total = coleccionAdopciones.countDocuments(Filters.and(
                    Filters.eq("dniAdoptante", dni),
                    Filters.eq("eliminado", false),
                    Filters.in("estado", "pendiente", "aprobada")));
            return total > 0;
        } catch (MongoException e) {
            System.out.println("Error al comprobar las adopciones del adoptante: " + e.getMessage());
            // Por seguridad, si no se puede comprobar se impide la baja
            return true;
        }
    }

    // Baja logica: el documento se queda en la base de datos marcado como eliminado
    @Override
    public boolean darDeBaja(String dni) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", dni),
                    Updates.set("eliminado", true));
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al dar de baja el adoptante: " + e.getMessage());
            return false;
        }
    }

    private Document adoptanteADocumento(Adoptante adoptante) {
        Document preferencias = new Document();
        preferencias.append("especies", adoptante.getEspeciesPreferidas());
        preferencias.append("edadMaxima", adoptante.getEdadMaximaPreferida());

        Document doc = new Document();
        doc.append("_id", adoptante.getDni());
        doc.append("nombre", adoptante.getNombre());
        doc.append("apellidos", adoptante.getApellidos());
        doc.append("telefono", adoptante.getTelefono());
        doc.append("direccion", adoptante.getDireccion());
        doc.append("email", adoptante.getEmail());
        doc.append("fechaRegistro", FechaUtils.aDate(adoptante.getFechaRegistro()));
        doc.append("preferencias", preferencias);
        doc.append("eliminado", adoptante.isEliminado());
        return doc;
    }

    private Adoptante documentoAAdoptante(Document doc) {
        Adoptante adoptante = new Adoptante();
        adoptante.setDni(doc.getString("_id"));
        adoptante.setNombre(doc.getString("nombre"));
        adoptante.setApellidos(doc.getString("apellidos"));
        adoptante.setTelefono(doc.getString("telefono"));
        adoptante.setDireccion(doc.getString("direccion"));
        adoptante.setEmail(doc.getString("email"));
        adoptante.setFechaRegistro(FechaUtils.aLocalDate(doc.getDate("fechaRegistro")));
        adoptante.setEliminado(doc.getBoolean("eliminado", false));

        Document preferencias = doc.get("preferencias", Document.class);
        if (preferencias != null) {
            List<String> especies = preferencias.getList("especies", String.class);
            if (especies != null) {
                adoptante.setEspeciesPreferidas(especies);
            }
            Integer edadMaxima = preferencias.getInteger("edadMaxima");
            if (edadMaxima != null) {
                adoptante.setEdadMaximaPreferida(edadMaxima);
            }
        }

        return adoptante;
    }
}