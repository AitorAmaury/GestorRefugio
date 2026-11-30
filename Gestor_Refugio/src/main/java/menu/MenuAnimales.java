package menu;

import dao.AnimalDao;
import idao.IAnimalDao;
import models.Animal;
import models.RegistroMedico;
import utils.FechaUtils;
import utils.Validaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuAnimales {

    private Scanner sc;
    private IAnimalDao animalDao;

    public MenuAnimales(Scanner sc) {
        this.sc = sc;
        animalDao = new AnimalDao();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== ANIMALES =====");
            System.out.println("1. Listar animales");
            System.out.println("2. Ver ficha de un animal (con historial medico)");
            System.out.println("3. Dar de alta un animal");
            System.out.println("4. Modificar un animal");
            System.out.println("5. Dar de baja un animal");
            System.out.println("6. Anadir registro al historial medico");
            System.out.println("0. Volver");
            System.out.println("Elige una opcion:");
            String texto = sc.nextLine();

            try {
                opcion = Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: debes escribir un numero");
                opcion = -1;
                continue;
            }

            switch (opcion) {
                case 1:
                    listarAnimales();
                    break;
                case 2:
                    verFicha();
                    break;
                case 3:
                    altaAnimal();
                    break;
                case 4:
                    System.out.println("La modificacion estara disponible en el siguiente paso");
                    break;
                case 5:
                    System.out.println("La baja estara disponible en el siguiente paso");
                    break;
                case 6:
                    System.out.println("El historial medico estara disponible en el siguiente paso");
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }

    private void listarAnimales() {
        List<Animal> animales = animalDao.listar();

        System.out.println();
        System.out.println("===== LISTADO DE ANIMALES =====");

        if (animales.isEmpty()) {
            System.out.println("No hay animales registrados");
            return;
        }

        for (Animal animal : animales) {
            System.out.println(animal.getId() + " | " + animal.getNombre() + " | " + animal.getEspecie()
                    + " | " + animal.getRaza() + " | " + animal.getEdad() + " anios | "
                    + animal.getSexo() + " | " + animal.getEstado());
        }
    }

    private void verFicha() {
        System.out.println("Id del animal:");
        String texto = sc.nextLine().trim();

        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("Error: el id debe ser un numero");
            return;
        }

        Animal animal = animalDao.buscarPorId(id);
        if (animal == null) {
            System.out.println("Error: no existe ningun animal con ese id");
            return;
        }

        mostrarFicha(animal);
    }

    private void mostrarFicha(Animal animal) {
        System.out.println();
        System.out.println("===== FICHA DEL ANIMAL =====");
        System.out.println("Id: " + animal.getId());
        System.out.println("Nombre: " + animal.getNombre());
        System.out.println("Especie: " + animal.getEspecie());
        System.out.println("Raza: " + animal.getRaza());
        System.out.println("Edad: " + animal.getEdad() + " anios");
        System.out.println("Sexo: " + animal.getSexo());
        System.out.println("Descripcion: " + animal.getDescripcion());
        System.out.println("Fecha de ingreso: " + FechaUtils.formatear(animal.getFechaIngreso()));
        System.out.println("Estado: " + animal.getEstado());
        System.out.println("Historial medico:");

        if (animal.getHistorialMedico().isEmpty()) {
            System.out.println("  (sin registros)");
        } else {
            for (RegistroMedico registro : animal.getHistorialMedico()) {
                System.out.println("  - " + FechaUtils.formatear(registro.getFecha()) + " | " + registro.getTipo()
                        + " | " + registro.getDescripcion() + " | " + registro.getVeterinario());
            }
        }
    }

    private void altaAnimal() {
        System.out.println("Alta de un animal");

        String nombre = "";
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Nombre:");
            nombre = sc.nextLine().trim();
            if (Validaciones.esTextoValido(nombre)) {
                correcto = true;
            } else {
                System.out.println("Error: el nombre no puede estar vacio ni superar los 100 caracteres");
            }
        }

        String especie = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Especie:");
            especie = sc.nextLine().trim();
            if (Validaciones.esTextoValido(especie)) {
                correcto = true;
            } else {
                System.out.println("Error: la especie no puede estar vacia ni superar los 100 caracteres");
            }
        }

        String raza = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Raza:");
            raza = sc.nextLine().trim();
            if (Validaciones.esTextoValido(raza)) {
                correcto = true;
            } else {
                System.out.println("Error: la raza no puede estar vacia ni superar los 100 caracteres");
            }
        }

        int edad = 0;
        correcto = false;
        while (!correcto) {
            System.out.println("Edad en anios:");
            String entrada = sc.nextLine().trim();
            try {
                edad = Integer.parseInt(entrada);
                if (Validaciones.esEdadValida(edad)) {
                    correcto = true;
                } else {
                    System.out.println("Error: la edad debe estar entre 0 y 40");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: la edad debe ser un numero entero");
            }
        }

        String sexo = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Sexo (Macho o Hembra):");
            String entrada = sc.nextLine().trim();
            if (Validaciones.esSexoValido(entrada)) {
                if (entrada.equalsIgnoreCase("Macho")) {
                    sexo = "Macho";
                } else {
                    sexo = "Hembra";
                }
                correcto = true;
            } else {
                System.out.println("Error: el sexo debe ser Macho o Hembra");
            }
        }

        String descripcion = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Descripcion:");
            descripcion = sc.nextLine().trim();
            if (Validaciones.esTextoValido(descripcion)) {
                correcto = true;
            } else {
                System.out.println("Error: la descripcion no puede estar vacia ni superar los 100 caracteres");
            }
        }

        // Al dar de alta solo se puede elegir disponible o en tratamiento.
        // Reservado y adoptado los pone el sistema de adopciones.
        String estado = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Estado:");
            System.out.println("1. disponible");
            System.out.println("2. en tratamiento");
            String entrada = sc.nextLine().trim();
            if (entrada.equals("1")) {
                estado = "disponible";
                correcto = true;
            } else if (entrada.equals("2")) {
                estado = "en tratamiento";
                correcto = true;
            } else {
                System.out.println("Error: elige 1 o 2");
            }
        }

        Animal animal = new Animal();
        animal.setNombre(nombre);
        animal.setEspecie(especie);
        animal.setRaza(raza);
        animal.setEdad(edad);
        animal.setSexo(sexo);
        animal.setDescripcion(descripcion);
        // La fecha de ingreso es la del dia del alta
        animal.setFechaIngreso(LocalDate.now());
        animal.setEstado(estado);
        animal.setEliminado(false);
        animal.setHistorialMedico(new ArrayList<RegistroMedico>());

        boolean guardado = animalDao.insertar(animal);
        if (guardado) {
            System.out.println("Animal dado de alta correctamente con el id " + animal.getId());
        } else {
            System.out.println("No se ha podido dar de alta el animal");
        }
    }
}