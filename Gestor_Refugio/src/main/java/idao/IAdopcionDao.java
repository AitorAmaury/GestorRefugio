package idao;

import models.Adopcion;
import models.Seguimiento;

import java.time.LocalDate;
import java.util.List;

public interface IAdopcionDao {

    List<Adopcion> listar();

    List<Adopcion> listarPorAdoptante(String dni);

    Adopcion buscarPorId(int id);

    boolean insertar(Adopcion adopcion);

    boolean resolver(int id, String nuevoEstado, LocalDate fechaResolucion, String observaciones);

    boolean anadirSeguimiento(int id, Seguimiento seguimiento);

    boolean darDeBaja(int id);
}