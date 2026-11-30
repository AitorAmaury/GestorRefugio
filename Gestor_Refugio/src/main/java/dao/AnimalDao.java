package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import idao.IAnimalDao;
import models.Animal;
import models.RegistroMedico;
import org.bson.Document;
import utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

public class AnimalDao implements IAnimalDao {

    private MongoCollection<Document> coleccion;
    private MongoCollection<Document> coleccionAdopciones;

    public AnimalDao() {
        MongoDatabase baseDatos = ConexionMongo.getInstancia().getBaseDatos();
        coleccion = baseDatos.getCollection("animales");
        coleccionAdopciones = baseDatos.getCollection("adopciones");
    }

    @Override
    public List<Animal> listar() {
        List<Animal> lista = new ArrayList<>();
        try {
            for (Document doc : coleccion.find(Filters.eq("eliminado", false)).sort(Sorts.ascending("_id"))) {
                lista.add(documentoAAnimal(doc));
            }
        } catch (MongoException e) {
            System.out.println("Error al leer los animales: " + e.getMessage());
        }
        return lista;
    }

    // Solo devuelve animales que no estan dados de baja
    @Override
    public Animal buscarPorId(int id) {
        try {
            Document doc = coleccion.find(Filters.and(
                    Filters.eq("_id", id),
                    Filters.eq("eliminado", false))).first();
            if (doc == null) {
                return null;
            }
            return documentoAAnimal(doc);
        } catch (MongoException e) {
            System.out.println("Error al buscar el animal: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean insertar(Animal animal) {
        try {
            // Id nuevo = el mayor que existe + 1 (incluye los dados de baja)
            Document ultimo = coleccion.find().sort(Sorts.descending("_id")).first();
            int id = 1;
            if (ultimo != null) {
                id = ultimo.getInteger("_id") + 1;
            }
            animal.setId(id);

            coleccion.insertOne(animalADocumento(animal));
            return true;
        } catch (MongoException e) {
            System.out.println("Error al guardar el animal: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean modificar(Animal animal) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", animal.getId()),
                    Updates.combine(
                            Updates.set("nombre", animal.getNombre()),
                            Updates.set("especie", animal.getEspecie()),
                            Updates.set("raza", animal.getRaza()),
                            Updates.set("edad", animal.getEdad()),
                            Updates.set("sexo", animal.getSexo()),
                            Updates.set("descripcion", animal.getDescripcion()),
                            Updates.set("estado", animal.getEstado())
                    )
            );
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al modificar el animal: " + e.getMessage());
            return false;
        }
    }

    // Un animal tiene adopciones activas si hay alguna pendiente o aprobada que lo referencia
    @Override
    public boolean tieneAdopcionesActivas(int idAnimal) {
        try {
            long total = coleccionAdopciones.countDocuments(Filters.and(
                    Filters.eq("idAnimal", idAnimal),
                    Filters.eq("eliminado", false),
                    Filters.in("estado", "pendiente", "aprobada")));
            return total > 0;
        } catch (MongoException e) {
            System.out.println("Error al comprobar las adopciones del animal: " + e.getMessage());
            // Por seguridad, si no se puede comprobar se impide la baja
            return true;
        }
    }

    // Baja logica: el documento se queda en la base de datos marcado como eliminado
    @Override
    public boolean darDeBaja(int id) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", id),
                    Updates.set("eliminado", true));
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al dar de baja el animal: " + e.getMessage());
            return false;
        }
    }

    // push anade un elemento al final del array historialMedico sin tocar el resto del documento
    @Override
    public boolean anadirRegistroMedico(int idAnimal, RegistroMedico registro) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", idAnimal),
                    Updates.push("historialMedico", registroADocumento(registro)));
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al anadir el registro medico: " + e.getMessage());
            return false;
        }
    }

    private Document registroADocumento(RegistroMedico registro) {
        Document doc = new Document();
        doc.append("fecha", FechaUtils.aDate(registro.getFecha()));
        doc.append("tipo", registro.getTipo());
        doc.append("descripcion", registro.getDescripcion());
        doc.append("veterinario", registro.getVeterinario());
        return doc;
    }

    private Document animalADocumento(Animal animal) {
        Document doc = new Document();
        doc.append("_id", animal.getId());
        doc.append("nombre", animal.getNombre());
        doc.append("especie", animal.getEspecie());
        doc.append("raza", animal.getRaza());
        doc.append("edad", animal.getEdad());
        doc.append("sexo", animal.getSexo());
        doc.append("descripcion", animal.getDescripcion());
        doc.append("fechaIngreso", FechaUtils.aDate(animal.getFechaIngreso()));
        doc.append("estado", animal.getEstado());
        doc.append("eliminado", animal.isEliminado());

        List<Document> historial = new ArrayList<>();
        for (RegistroMedico registro : animal.getHistorialMedico()) {
            historial.add(registroADocumento(registro));
        }
        doc.append("historialMedico", historial);

        return doc;
    }

    private Animal documentoAAnimal(Document doc) {
        Animal animal = new Animal();
        animal.setId(doc.getInteger("_id"));
        animal.setNombre(doc.getString("nombre"));
        animal.setEspecie(doc.getString("especie"));
        animal.setRaza(doc.getString("raza"));
        animal.setEdad(doc.getInteger("edad"));
        animal.setSexo(doc.getString("sexo"));
        animal.setDescripcion(doc.getString("descripcion"));
        animal.setFechaIngreso(FechaUtils.aLocalDate(doc.getDate("fechaIngreso")));
        animal.setEstado(doc.getString("estado"));
        animal.setEliminado(doc.getBoolean("eliminado", false));

        List<RegistroMedico> historial = new ArrayList<>();
        List<Document> documentosHistorial = doc.getList("historialMedico", Document.class);
        if (documentosHistorial != null) {
            for (Document docRegistro : documentosHistorial) {
                RegistroMedico registro = new RegistroMedico();
                registro.setFecha(FechaUtils.aLocalDate(docRegistro.getDate("fecha")));
                registro.setTipo(docRegistro.getString("tipo"));
                registro.setDescripcion(docRegistro.getString("descripcion"));
                registro.setVeterinario(docRegistro.getString("veterinario"));
                historial.add(registro);
            }
        }
        animal.setHistorialMedico(historial);

        return animal;
    }
}