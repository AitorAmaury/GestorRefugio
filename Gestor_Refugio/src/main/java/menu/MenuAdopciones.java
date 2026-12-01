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
                    resolverSolicitud();
                    break;
                case 5:
                    anadirSeguimiento();
                    break;
                case 6:
                    bajaAdopcion();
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

    private void resolverSolicitud() {
        System.out.println("Id de la adopcion a resolver:");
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

        if (!adopcion.getEstado().equals("pendiente")) {
            System.out.println("Error: solo se pueden resolver solicitudes pendientes (esta adopcion esta "
                    + adopcion.getEstado() + ")");
            return;
        }

        System.out.println("Solicitud de " + nombreAdoptante(adopcion.getDniAdoptante())
                + " para " + nombreAnimal(adopcion.getIdAnimal()));

        String nuevoEstado = "";
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Resolucion:");
            System.out.println("1. aprobar");
            System.out.println("2. rechazar");
            String entrada = sc.nextLine().trim();
            if (entrada.equals("1")) {
                nuevoEstado = "aprobada";
                correcto = true;
            } else if (entrada.equals("2")) {
                nuevoEstado = "rechazada";
                correcto = true;
            } else {
                System.out.println("Error: elige 1 o 2");
            }
        }

        String observaciones = adopcion.getObservaciones();
        correcto = false;
        while (!correcto) {
            System.out.println("Observaciones actuales: " + adopcion.getObservaciones());
            System.out.println("Observaciones (Enter para dejarlas igual):");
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

        // La fecha de resolucion es la del dia en que se resuelve
        boolean resuelta = adopcionDao.resolver(id, nuevoEstado, LocalDate.now(), observaciones);
        if (resuelta) {
            System.out.println("Solicitud " + nuevoEstado + " correctamente");
        } else {
            System.out.println("No se ha podido resolver la solicitud");
        }
    }

    private void anadirSeguimiento() {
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

        if (!adopcion.getEstado().equals("aprobada")) {
            System.out.println("Error: solo se puede hacer seguimiento de adopciones aprobadas (esta adopcion esta "
                    + adopcion.getEstado() + ")");
            return;
        }

        LocalDate fecha = LocalDate.now();
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Fecha del seguimiento (dd/MM/aaaa, Enter para hoy):");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                fecha = LocalDate.now();
                correcto = true;
            } else {
                LocalDate fechaLeida = FechaUtils.parsear(entrada);
                if (fechaLeida == null) {
                    System.out.println("Error: fecha no valida, usa el formato dd/MM/aaaa");
                } else if (fechaLeida.isAfter(LocalDate.now())) {
                    System.out.println("Error: la fecha no puede ser futura");
                } else if (adopcion.getFechaResolucion() != null && fechaLeida.isBefore(adopcion.getFechaResolucion())) {
                    System.out.println("Error: el seguimiento no puede ser anterior a la aprobacion ("
                            + FechaUtils.formatear(adopcion.getFechaResolucion()) + ")");
                } else {
                    fecha = fechaLeida;
                    correcto = true;
                }
            }
        }

        String comentario = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Comentario:");
            comentario = sc.nextLine().trim();
            if (Validaciones.esTextoValido(comentario)) {
                correcto = true;
            } else {
                System.out.println("Error: el comentario no puede estar vacio ni superar los 100 caracteres");
            }
        }

        Seguimiento seguimiento = new Seguimiento();
        seguimiento.setFecha(fecha);
        seguimiento.setComentario(comentario);

        boolean guardado = adopcionDao.anadirSeguimiento(id, seguimiento);
        if (guardado) {
            System.out.println("Seguimiento anadido correctamente");
        } else {
            System.out.println("No se ha podido anadir el seguimiento");
        }
    }

    private void bajaAdopcion() {
        System.out.println("Id de la adopcion a dar de baja:");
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

        // Las adopciones aprobadas son el historico del refugio y no se pueden dar de baja
        if (adopcion.getEstado().equals("aprobada")) {
            System.out.println("Error: una adopcion aprobada forma parte del historico y no se puede dar de baja");
            return;
        }

        if (adopcion.getEstado().equals("pendiente")) {
            System.out.println("Esta solicitud esta pendiente: al darla de baja el animal volvera a estar disponible");
        }

        System.out.println("Seguro que quieres dar de baja la adopcion " + id + "? (s/n)");
        String respuesta = sc.nextLine().trim();

        if (!respuesta.equalsIgnoreCase("s")) {
            System.out.println("Baja cancelada");
            return;
        }

        boolean baja = adopcionDao.darDeBaja(id);
        if (baja) {
            System.out.println("Adopcion dada de baja correctamente");
        } else {
            System.out.println("No se ha podido dar de baja la adopcion");
        }
    }
}