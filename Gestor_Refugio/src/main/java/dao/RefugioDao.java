package dao;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import idao.IRefugioDao;
import models.Refugio;
import org.bson.Document;
import utils.FechaUtils;

public class RefugioDao implements IRefugioDao {

    private MongoCollection<Document> coleccion;

    public RefugioDao() {
        coleccion = ConexionMongo.getInstancia().getBaseDatos().getCollection("refugio");
    }

    @Override
    public Refugio obtener() {
        try {
            Document doc = coleccion.find().first();
            if (doc == null) {
                return null;
            }

            Refugio refugio = new Refugio();
            refugio.setNombre(doc.getString("nombre"));
            refugio.setRazonSocial(doc.getString("razonSocial"));
            refugio.setCif(doc.getString("cif"));
            refugio.setFechaApertura(FechaUtils.aLocalDate(doc.getDate("fechaApertura")));

            // Subdocumentos embebidos
            Document direccion = doc.get("direccion", Document.class);
            if (direccion != null) {
                refugio.setCalle(direccion.getString("calle"));
                refugio.setCodigoPostal(direccion.getString("codigoPostal"));
                refugio.setCiudad(direccion.getString("ciudad"));
                refugio.setProvincia(direccion.getString("provincia"));
            }

            Document contacto = doc.get("contacto", Document.class);
            if (contacto != null) {
                refugio.setTelefono(contacto.getString("telefono"));
                refugio.setEmail(contacto.getString("email"));
            }

            return refugio;

        } catch (MongoException e) {
            System.out.println("Error al leer los datos del refugio: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean modificar(Refugio refugio) {
        try {
            UpdateResult resultado = coleccion.updateOne(
                    Filters.eq("_id", 1),
                    Updates.combine(
                            Updates.set("razonSocial", refugio.getRazonSocial()),
                            Updates.set("cif", refugio.getCif()),
                            Updates.set("direccion.calle", refugio.getCalle()),
                            Updates.set("direccion.codigoPostal", refugio.getCodigoPostal()),
                            Updates.set("direccion.ciudad", refugio.getCiudad()),
                            Updates.set("direccion.provincia", refugio.getProvincia()),
                            Updates.set("contacto.telefono", refugio.getTelefono()),
                            Updates.set("contacto.email", refugio.getEmail())
                    )
            );

            if (resultado.getMatchedCount() == 0) {
                System.out.println("No se ha encontrado el documento del refugio");
                return false;
            }
            return true;

        } catch (MongoException e) {
            System.out.println("Error al modificar los datos del refugio: " + e.getMessage());
            return false;
        }
    }
}