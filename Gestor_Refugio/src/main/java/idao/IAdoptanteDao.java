package idao;

import models.Adoptante;

import java.util.List;

public interface IAdoptanteDao {

    List<Adoptante> listar();

    Adoptante buscarPorDni(String dni);

    boolean existeDni(String dni);

    boolean insertar(Adoptante adoptante);

    boolean modificar(Adoptante adoptante);

    boolean tieneAdopcionesActivas(String dni);

    boolean darDeBaja(String dni);
}