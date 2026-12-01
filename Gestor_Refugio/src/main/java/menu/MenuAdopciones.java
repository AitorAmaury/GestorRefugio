package menu;

import dao.AdopcionDao;
import dao.AdoptanteDao;
import dao.AnimalDao;
import idao.IAdopcionDao;
import idao.IAdoptanteDao;
import idao.IAnimalDao;
import models.Adopcion;
import models.Adoptante;
import models.Animal;
import models.Seguimiento;
import utils.FechaUtils;
import utils.Validaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuAdopciones {

    private Scanner sc;
    private IAdopcionDao adopcionDao;
    private IAnimalDao animalDao;
    private IAdoptanteDao adoptanteDao;

    public MenuAdopciones(Scanner sc) {
        this.sc = sc;
        adopcionDao = new AdopcionDao();
        animalDao = new AnimalDao();
        adoptanteDao = new AdoptanteDao();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== ADOPCIONES =====");
            System.out.println("1. Listar adopciones");
            System.out.println("2. Ver ficha de una adopcion (con seguimiento)");
            System.out.println("3. Registrar una solicitud de adopcion");
            System.out.println("4. Resolver una solicitud (aprobar o rechazar)");
            System.out.println("5. Anadir seguimiento a una adopcion aprobada");
            System.out.println("6. Dar de baja una adopcion");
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
                    listarAdopciones();
                    break;
                case 2:
                    verFicha();
                    break;
                case 3:
                    registrarSolicitud();
                    break;
                case 4:
                    System.out.println("La resolucion estara disponible en el siguiente paso");
                    break;
                case 5:
                    System.out.println("El seguimiento estara disponible en el siguiente paso");
                    break;
                case 6:
                    System.out.println("La baja estara disponible en el siguiente paso");
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }

    // Busca el nombre del animal a partir de la referencia guardada en la adopcion
    private String nombreAnimal(int idAnimal) {
        Animal animal = animalDao.buscarPorId(idAnimal);
        if (animal == null) {
            return "(animal dado de baja)";
        }
        return animal.getNombre();
    }

    // Busca el nombre del adoptante a partir de su DNI guardado en la adopcion
    private String nombreAdoptante(String dni) {
        Adoptante adoptante = adoptanteDao.buscarPorDni(dni);
        if (adoptante == null) {
            return "(adoptante dado de baja)";
        }
        return adoptante.getNombre() + " " + adoptante.getApellidos();
    }

    private void listarAdopciones() {
        List<Adopcion> adopciones = adopcionDao.listar();

        System.out.println();
        System.out.println("===== LISTADO DE ADOPCIONES =====");

        if (adopciones.isEmpty()) {
            System.out.println("No hay adopciones registradas");
            return;
        }

        for (Adopcion adopcion : adopciones) {
            System.out.println(adopcion.getId() + " | " + nombreAnimal(adopcion.getIdAnimal())
                    + " | " + nombreAdoptante(adopcion.getDniAdoptante())
                    + " | solicitud " + FechaUtils.formatear(adopcion.getFechaSolicitud())
                    + " | " + adopcion.getEstado());
        }
    }

    private void verFicha() {
        System.out.println("Id de la adopcion:");
        String texto = sc.nextLine().trim();

        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("Error: el id debe ser un numero");
            return;
        }

        Adopcion adopcion = adopcionDao.buscarPorId(id);
        if (adopcion == null) {
            System.out.println("Error: no existe ninguna adopcion con ese id");
            return;
        }

        mostrarFicha(adopcion);
    }

    private void mostrarFicha(Adopcion adopcion) {
        System.out.println();
        System.out.println("===== FICHA DE LA ADOPCION =====");
        System.out.println("Id: " + adopcion.getId());
        System.out.println("Animal: " + adopcion.getIdAnimal() + " - " + nombreAnimal(adopcion.getIdAnimal()));
        System.out.println("Adoptante: " + adopcion.getDniAdoptante() + " - " + nombreAdoptante(adopcion.getDniAdoptante()));
        System.out.println("Fecha de solicitud: " + FechaUtils.formatear(adopcion.getFechaSolicitud()));

        if (adopcion.getFechaResolucion() == null) {
            System.out.println("Fecha de resolucion: (sin resolver)");
        } else {
            System.out.println("Fecha de resolucion: " + FechaUtils.formatear(adopcion.getFechaResolucion()));
        }

        System.out.println("Estado: " + adopcion.getEstado());
        System.out.println("Observaciones: " + adopcion.getObservaciones());
        System.out.println("Seguimiento:");

        if (adopcion.getSeguimiento().isEmpty()) {
            System.out.println("  (sin registros)");
        } else {
            for (Seguimiento seguimiento : adopcion.getSeguimiento()) {
                System.out.println("  - " + FechaUtils.formatear(seguimiento.getFecha())
                        + " | " + seguimiento.getComentario());
            }
        }
    }

    private void registrarSolicitud() {
        System.out.println("Registrar solicitud de adopcion");

        System.out.println("Id del animal:");
        String textoId = sc.nextLine().trim();

        int idAnimal;
        try {
            idAnimal = Integer.parseInt(textoId);
        } catch (NumberFormatException e) {
            System.out.println("Error: el id debe ser un numero");
            return;
        }

        Animal animal = animalDao.buscarPorId(idAnimal);
        if (animal == null) {
            System.out.println("Error: no existe ningun animal con ese id");
            return;
        }

        if (!animal.getEstado().equals("disponible")) {
            System.out.println("Error: solo se pueden solicitar animales disponibles (" + animal.getNombre()
                    + " esta " + animal.getEstado() + ")");
            return;
        }

        System.out.println("DNI/NIE del adoptante:");
        String dni = sc.nextLine().trim().toUpperCase();

        Adoptante adoptante = adoptanteDao.buscarPorDni(dni);
        if (adoptante == null) {
            System.out.println("Error: no existe ningun adoptante con ese DNI/NIE");
            return;
        }

        String observaciones = "";
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Observaciones (Enter para dejarlas vacias):");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                observaciones = entrada;
                correcto = true;
            } else {
                System.out.println("Error: las observaciones no pueden superar los 100 caracteres");
            }
        }

        Adopcion adopcion = new Adopcion();
        adopcion.setIdAnimal(idAnimal);
        adopcion.setDniAdoptante(dni);
        adopcion.setFechaSolicitud(LocalDate.now());
        adopcion.setEstado("pendiente");
        adopcion.setObservaciones(observaciones);
        adopcion.setEliminado(false);
        adopcion.setSeguimiento(new ArrayList<Seguimiento>());

        boolean guardada = adopcionDao.insertar(adopcion);
        if (guardada) {
            System.out.println("Solicitud registrada con el id " + adopcion.getId()
                    + ". " + animal.getNombre() + " pasa a estar reservado");
        } else {
            System.out.println("No se ha podido registrar la solicitud");
        }
    }
}