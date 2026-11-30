package idao;

import models.Animal;
import models.RegistroMedico;

import java.util.List;

public interface IAnimalDao {

    List<Animal> listar();

    Animal buscarPorId(int id);

    boolean insertar(Animal animal);

    boolean modificar(Animal animal);

    boolean tieneAdopcionesActivas(int idAnimal);

    boolean darDeBaja(int id);

    boolean anadirRegistroMedico(int idAnimal, RegistroMedico registro);
}