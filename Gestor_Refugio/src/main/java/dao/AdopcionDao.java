package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import idao.IAdopcionDao;
import models.Adopcion;
import models.Seguimiento;
import org.bson.Document;
import utils.FechaUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdopcionDao implements IAdopcionDao {

    private MongoCollection<Document> coleccion;
    private MongoCollection<Document> coleccionAnimales;

    public AdopcionDao() {
        MongoDatabase baseDatos = ConexionMongo.getInstancia().getBaseDatos();
        coleccion = baseDatos.getCollection("adopciones");
        coleccionAnimales = baseDatos.getCollection("animales");
    }

    @Override
    public List<Adopcion> listar() {
        List<Adopcion> lista = new ArrayList<>();
        try {
            for (Document doc : coleccion.find(Filters.eq("eliminado", false)).sort(Sorts.ascending("_id"))) {
                lista.add(documentoAAdopcion(doc));
            }
        } catch (MongoException e) {
            System.out.println("Error al leer las adopciones: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Adopcion> listarPorAdoptante(String dni) {
        List<Adopcion> lista = new ArrayList<>();
        try {
            for (Document doc : coleccion.find(Filters.and(
                    Filters.eq("dniAdoptante", dni),
                    Filters.eq("eliminado", false))).sort(Sorts.ascending("fechaSolicitud"))) {
                lista.add(documentoAAdopcion(doc));
            }
        } catch (MongoException e) {
            System.out.println("Error al leer las adopciones del adoptante: " + e.getMessage());
        }
        return lista;
    }

    // Solo devuelve adopciones que no estan dadas de baja
    @Override
    public Adopcion buscarPorId(int id) {
        try {
            Document doc = coleccion.find(Filters.and(
                    Filters.eq("_id", id),
                    Filters.eq("eliminado", false))).first();
            if (doc == null) {
                return null;
            }
            return documentoAAdopcion(doc);
        } catch (MongoException e) {
            System.out.println("Error al buscar la adopcion: " + e.getMessage());
            return null;
        }
    }

    // Guarda la solicitud y pone el animal en estado reservado
    @Override
    public boolean insertar(Adopcion adopcion) {
        try {
            Document ultimo = coleccion.find().sort(Sorts.descending("_id")).first();
            int id = 1;
            if (ultimo != null) {
                id = ultimo.getInteger("_id") + 1;
            }
            adopcion.setId(id);

            coleccion.insertOne(adopcionADocumento(adopcion));

            boolean animalActualizado = cambiarEstadoAnimal(adopcion.getIdAnimal(), "reservado");
            if (!animalActualizado) {
                // Sin transacciones, si falla el segundo paso se deshace el primero
                coleccion.deleteOne(Filters.eq("_id", id));
                return false;
            }
            return true;
        } catch (MongoException e) {
            System.out.println("Error al guardar la adopcion: " + e.getMessage());
            return false;
        }
    }

    // Aprueba o rechaza una solicitud y actualiza el estado del animal:
    // aprobada -> adoptado, rechazada -> vuelve a disponible
    @Override
    public boolean resolver(int id, String nuevoEstado, LocalDate fechaResolucion, String observaciones) {
        try {
            Document doc = coleccion.find(Filters.eq("_id", id)).first();
            if (doc == null) {
                return false;
            }
            int idAnimal = doc.getInteger("idAnimal");

            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", id),
                    Updates.combine(
                            Updates.set("estado", nuevoEstado),
                            Updates.set("fechaResolucion", FechaUtils.aDate(fechaResolucion)),
                            Updates.set("observaciones", observaciones)
                    )
            );
            if (resultado.getMatchedCount() == 0) {
                return false;
            }

            String estadoAnimal = "disponible";
            if (nuevoEstado.equals("aprobada")) {
                estadoAnimal = "adoptado";
            }
            return cambiarEstadoAnimal(idAnimal, estadoAnimal);

        } catch (MongoException e) {
            System.out.println("Error al resolver la adopcion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean anadirSeguimiento(int id, Seguimiento seguimiento) {
        try {
            Document registro = new Document();
            registro.append("fecha", FechaUtils.aDate(seguimiento.getFecha()));
            registro.append("comentario", seguimiento.getComentario());

            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", id),
                    Updates.push("seguimiento", registro));
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al anadir el seguimiento: " + e.getMessage());
            return false;
        }
    }

    // Baja logica. Si la adopcion estaba pendiente, el animal vuelve a estar disponible
    @Override
    public boolean darDeBaja(int id) {
        try {
            Document doc = coleccion.find(Filters.eq("_id", id)).first();
            if (doc == null) {
                return false;
            }
            String estado = doc.getString("estado");
            int idAnimal = doc.getInteger("idAnimal");

            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", id),
                    Updates.set("eliminado", true));
            if (resultado.getMatchedCount() == 0) {
                return false;
            }

            if (estado.equals("pendiente")) {
                return cambiarEstadoAnimal(idAnimal, "disponible");
            }
            return true;

        } catch (MongoException e) {
            System.out.println("Error al dar de baja la adopcion: " + e.getMessage());
            return false;
        }
    }

    private boolean cambiarEstadoAnimal(int idAnimal, String estado) {
        try {
            UpdateResult resultado = coleccionAnimales.updateOne(
                    Filters.eq("_id", idAnimal),
                    Updates.set("estado", estado));
            return resultado.getMatchedCount() > 0;
        } catch (MongoException e) {
            System.out.println("Error al cambiar el estado del animal: " + e.getMessage());
            return false;
        }
    }

    private Document adopcionADocumento(Adopcion adopcion) {
        Document doc = new Document();
        doc.append("_id", adopcion.getId());
        doc.append("idAnimal", adopcion.getIdAnimal());
        doc.append("dniAdoptante", adopcion.getDniAdoptante());
        doc.append("fechaSolicitud", FechaUtils.aDate(adopcion.getFechaSolicitud()));
        // La fecha de resolucion solo existe si la adopcion ya se ha resuelto
        if (adopcion.getFechaResolucion() != null) {
            doc.append("fechaResolucion", FechaUtils.aDate(adopcion.getFechaResolucion()));
        }
        doc.append("estado", adopcion.getEstado());
        doc.append("observaciones", adopcion.getObservaciones());
        doc.append("eliminado", adopcion.isEliminado());

        List<Document> seguimiento = new ArrayList<>();
        for (Seguimiento s : adopcion.getSeguimiento()) {
            Document registro = new Document();
            registro.append("fecha", FechaUtils.aDate(s.getFecha()));
            registro.append("comentario", s.getComentario());
            seguimiento.add(registro);
        }
        doc.append("seguimiento", seguimiento);

        return doc;
    }

    private Adopcion documentoAAdopcion(Document doc) {
        Adopcion adopcion = new Adopcion();
        adopcion.setId(doc.getInteger("_id"));
        adopcion.setIdAnimal(doc.getInteger("idAnimal"));
        adopcion.setDniAdoptante(doc.getString("dniAdoptante"));
        adopcion.setFechaSolicitud(FechaUtils.aLocalDate(doc.getDate("fechaSolicitud")));
        adopcion.setFechaResolucion(FechaUtils.aLocalDate(doc.getDate("fechaResolucion")));
        adopcion.setEstado(doc.getString("estado"));
        adopcion.setObservaciones(doc.getString("observaciones"));
        adopcion.setEliminado(doc.getBoolean("eliminado", false));

        List<Seguimiento> seguimiento = new ArrayList<>();
        List<Document> documentosSeguimiento = doc.getList("seguimiento", Document.class);
        if (documentosSeguimiento != null) {
            for (Document docSeguimiento : documentosSeguimiento) {
                Seguimiento s = new Seguimiento();
                s.setFecha(FechaUtils.aLocalDate(docSeguimiento.getDate("fecha")));
                s.setComentario(docSeguimiento.getString("comentario"));
                seguimiento.add(s);
            }
        }
        adopcion.setSeguimiento(seguimiento);

        return adopcion;
    }
}