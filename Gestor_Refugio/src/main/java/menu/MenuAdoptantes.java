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
import utils.FechaUtils;
import utils.Validaciones;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuAdoptantes {

    private Scanner sc;
    private IAdoptanteDao adoptanteDao;
    private IAdopcionDao adopcionDao;
    private IAnimalDao animalDao;

    public MenuAdoptantes(Scanner sc) {
        this.sc = sc;
        adoptanteDao = new AdoptanteDao();
        adopcionDao = new AdopcionDao();
        animalDao = new AnimalDao();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== ADOPTANTES =====");
            System.out.println("1. Listar adoptantes");
            System.out.println("2. Ver ficha de un adoptante (con sus solicitudes y adopciones)");
            System.out.println("3. Dar de alta un adoptante");
            System.out.println("4. Modificar un adoptante");
            System.out.println("5. Dar de baja un adoptante");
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
                    listarAdoptantes();
                    break;
                case 2:
                    verFicha();
                    break;
                case 3:
                    altaAdoptante();
                    break;
                case 4:
                    modificarAdoptante();
                    break;
                case 5:
                    bajaAdoptante();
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

    private void listarAdoptantes() {
        List<Adoptante> adoptantes = adoptanteDao.listar();

        System.out.println();
        System.out.println("===== LISTADO DE ADOPTANTES =====");

        if (adoptantes.isEmpty()) {
            System.out.println("No hay adoptantes registrados");
            return;
        }

        for (Adoptante adoptante : adoptantes) {
            System.out.println(adoptante.getDni() + " | " + adoptante.getNombre() + " " + adoptante.getApellidos()
                    + " | " + adoptante.getTelefono() + " | " + adoptante.getEmail());
        }
    }

    private void verFicha() {
        System.out.println("DNI/NIE del adoptante:");
        String dni = sc.nextLine().trim().toUpperCase();

        Adoptante adoptante = adoptanteDao.buscarPorDni(dni);
        if (adoptante == null) {
            System.out.println("Error: no existe ningun adoptante con ese DNI/NIE");
            return;
        }

        mostrarFicha(adoptante);
    }

    private void mostrarFicha(Adoptante adoptante) {
        System.out.println();
        System.out.println("===== FICHA DEL ADOPTANTE =====");
        System.out.println("DNI/NIE: " + adoptante.getDni());
        System.out.println("Nombre: " + adoptante.getNombre() + " " + adoptante.getApellidos());
        System.out.println("Telefono: " + adoptante.getTelefono());
        System.out.println("Direccion: " + adoptante.getDireccion());
        System.out.println("Email: " + adoptante.getEmail());
        System.out.println("Fecha de registro: " + FechaUtils.formatear(adoptante.getFechaRegistro()));
        System.out.println("Preferencias:");
        System.out.println("  Especies: " + String.join(", ", adoptante.getEspeciesPreferidas()));
        System.out.println("  Edad maxima del animal: " + adoptante.getEdadMaximaPreferida() + " anios");

        // Consulta cruzada: se buscan en la coleccion adopciones las que apuntan a este DNI
        List<Adopcion> adopciones = adopcionDao.listarPorAdoptante(adoptante.getDni());

        System.out.println("Solicitudes pendientes:");
        boolean hayPendientes = false;
        for (Adopcion adopcion : adopciones) {
            if (adopcion.getEstado().equals("pendiente")) {
                System.out.println("  - adopcion " + adopcion.getId() + " | " + nombreAnimal(adopcion.getIdAnimal())
                        + " | solicitada el " + FechaUtils.formatear(adopcion.getFechaSolicitud()));
                hayPendientes = true;
            }
        }
        if (!hayPendientes) {
            System.out.println("  (ninguna)");
        }

        System.out.println("Adopciones resueltas:");
        boolean hayResueltas = false;
        for (Adopcion adopcion : adopciones) {
            if (!adopcion.getEstado().equals("pendiente")) {
                System.out.println("  - adopcion " + adopcion.getId() + " | " + nombreAnimal(adopcion.getIdAnimal())
                        + " | " + adopcion.getEstado()
                        + " el " + FechaUtils.formatear(adopcion.getFechaResolucion()));
                hayResueltas = true;
            }
        }
        if (!hayResueltas) {
            System.out.println("  (ninguna)");
        }
    }

    private void altaAdoptante() {
        System.out.println("Alta de un adoptante");

        String dni = "";
        boolean correcto = false;
        while (!correcto) {
            System.out.println("DNI/NIE:");
            String entrada = sc.nextLine().trim().toUpperCase();
            if (!Validaciones.esDniNieValido(entrada)) {
                System.out.println("Error: DNI/NIE no valido, revisa los numeros y la letra");
            } else if (adoptanteDao.existeDni(entrada)) {
                System.out.println("Error: ya existe un adoptante con ese DNI/NIE (puede estar dado de baja)");
            } else {
                dni = entrada;
                correcto = true;
            }
        }

        String nombre = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Nombre:");
            nombre = sc.nextLine().trim();
            if (Validaciones.esTextoValido(nombre)) {
                correcto = true;
            } else {
                System.out.println("Error: el nombre no puede estar vacio ni superar los 100 caracteres");
            }
        }

        String apellidos = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Apellidos:");
            apellidos = sc.nextLine().trim();
            if (Validaciones.esTextoValido(apellidos)) {
                correcto = true;
            } else {
                System.out.println("Error: los apellidos no pueden estar vacios ni superar los 100 caracteres");
            }
        }

        String telefono = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Telefono:");
            telefono = sc.nextLine().trim();
            if (Validaciones.esTelefonoValido(telefono)) {
                correcto = true;
            } else {
                System.out.println("Error: el telefono debe tener 9 numeros");
            }
        }

        String direccion = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Direccion:");
            direccion = sc.nextLine().trim();
            if (Validaciones.esTextoValido(direccion)) {
                correcto = true;
            } else {
                System.out.println("Error: la direccion no puede estar vacia ni superar los 100 caracteres");
            }
        }

        String email = "";
        correcto = false;
        while (!correcto) {
            System.out.println("Email:");
            email = sc.nextLine().trim();
            if (Validaciones.esEmailValido(email)) {
                correcto = true;
            } else {
                System.out.println("Error: el email no tiene un formato valido");
            }
        }

        List<String> especies = new ArrayList<>();
        correcto = false;
        while (!correcto) {
            System.out.println("Especies que le interesan, separadas por comas (ejemplo: Perro, Gato):");
            String entrada = sc.nextLine().trim();
            String[] partes = entrada.split(",");
            List<String> lista = new ArrayList<>();
            boolean partesValidas = true;
            for (String parte : partes) {
                String especie = parte.trim();
                if (!especie.isEmpty()) {
                    if (Validaciones.esTextoValido(especie)) {
                        lista.add(especie);
                    } else {
                        partesValidas = false;
                    }
                }
            }
            if (lista.isEmpty() || !partesValidas) {
                System.out.println("Error: escribe al menos una especie, sin superar los 100 caracteres cada una");
            } else {
                especies = lista;
                correcto = true;
            }
        }

        int edadMaxima = 0;
        correcto = false;
        while (!correcto) {
            System.out.println("Edad maxima del animal que le interesa (en anios):");
            String entrada = sc.nextLine().trim();
            try {
                edadMaxima = Integer.parseInt(entrada);
                if (Validaciones.esEdadValida(edadMaxima)) {
                    correcto = true;
                } else {
                    System.out.println("Error: la edad debe estar entre 0 y 40");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: la edad debe ser un numero entero");
            }
        }

        Adoptante adoptante = new Adoptante();
        adoptante.setDni(dni);
        adoptante.setNombre(nombre);
        adoptante.setApellidos(apellidos);
        adoptante.setTelefono(telefono);
        adoptante.setDireccion(direccion);
        adoptante.setEmail(email);
        // La fecha de registro es la del dia del alta
        adoptante.setFechaRegistro(LocalDate.now());
        adoptante.setEspeciesPreferidas(especies);
        adoptante.setEdadMaximaPreferida(edadMaxima);
        adoptante.setEliminado(false);

        boolean guardado = adoptanteDao.insertar(adoptante);
        if (guardado) {
            System.out.println("Adoptante dado de alta correctamente");
        } else {
            System.out.println("No se ha podido dar de alta el adoptante");
        }
    }

    private void modificarAdoptante() {
        System.out.println("DNI/NIE del adoptante a modificar:");
        String dni = sc.nextLine().trim().toUpperCase();

        Adoptante adoptante = adoptanteDao.buscarPorDni(dni);
        if (adoptante == null) {
            System.out.println("Error: no existe ningun adoptante con ese DNI/NIE");
            return;
        }

        System.out.println("Modificar adoptante (pulsa Enter para dejar un dato igual)");

        String nombre = adoptante.getNombre();
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Nombre actual: " + adoptante.getNombre());
            System.out.println("Nombre:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                nombre = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String apellidos = adoptante.getApellidos();
        correcto = false;
        while (!correcto) {
            System.out.println("Apellidos actuales: " + adoptante.getApellidos());
            System.out.println("Apellidos:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                apellidos = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String telefono = adoptante.getTelefono();
        correcto = false;
        while (!correcto) {
            System.out.println("Telefono actual: " + adoptante.getTelefono());
            System.out.println("Telefono:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTelefonoValido(entrada)) {
                telefono = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el telefono debe tener 9 numeros");
            }
        }

        String direccion = adoptante.getDireccion();
        correcto = false;
        while (!correcto) {
            System.out.println("Direccion actual: " + adoptante.getDireccion());
            System.out.println("Direccion:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                direccion = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String email = adoptante.getEmail();
        correcto = false;
        while (!correcto) {
            System.out.println("Email actual: " + adoptante.getEmail());
            System.out.println("Email:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esEmailValido(entrada)) {
                email = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el email no tiene un formato valido");
            }
        }

        List<String> especies = adoptante.getEspeciesPreferidas();
        correcto = false;
        while (!correcto) {
            System.out.println("Especies actuales: " + String.join(", ", adoptante.getEspeciesPreferidas()));
            System.out.println("Especies separadas por comas:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else {
                String[] partes = entrada.split(",");
                List<String> lista = new ArrayList<>();
                boolean partesValidas = true;
                for (String parte : partes) {
                    String especie = parte.trim();
                    if (!especie.isEmpty()) {
                        if (Validaciones.esTextoValido(especie)) {
                            lista.add(especie);
                        } else {
                            partesValidas = false;
                        }
                    }
                }
                if (lista.isEmpty() || !partesValidas) {
                    System.out.println("Error: escribe al menos una especie, sin superar los 100 caracteres cada una");
                } else {
                    especies = lista;
                    correcto = true;
                }
            }
        }

        int edadMaxima = adoptante.getEdadMaximaPreferida();
        correcto = false;
        while (!correcto) {
            System.out.println("Edad maxima actual: " + adoptante.getEdadMaximaPreferida());
            System.out.println("Edad maxima del animal (en anios):");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else {
                try {
                    int edadLeida = Integer.parseInt(entrada);
                    if (Validaciones.esEdadValida(edadLeida)) {
                        edadMaxima = edadLeida;
                        correcto = true;
                    } else {
                        System.out.println("Error: la edad debe estar entre 0 y 40");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Error: la edad debe ser un numero entero");
                }
            }
        }

        adoptante.setNombre(nombre);
        adoptante.setApellidos(apellidos);
        adoptante.setTelefono(telefono);
        adoptante.setDireccion(direccion);
        adoptante.setEmail(email);
        adoptante.setEspeciesPreferidas(especies);
        adoptante.setEdadMaximaPreferida(edadMaxima);

        boolean guardado = adoptanteDao.modificar(adoptante);
        if (guardado) {
            System.out.println("Adoptante modificado correctamente");
        } else {
            System.out.println("No se ha podido modificar el adoptante");
        }
    }

    private void bajaAdoptante() {
        System.out.println("DNI/NIE del adoptante a dar de baja:");
        String dni = sc.nextLine().trim().toUpperCase();

        Adoptante adoptante = adoptanteDao.buscarPorDni(dni);
        if (adoptante == null) {
            System.out.println("Error: no existe ningun adoptante con ese DNI/NIE");
            return;
        }

        if (adoptanteDao.tieneAdopcionesActivas(dni)) {
            System.out.println("Error: " + adoptante.getNombre()
                    + " tiene adopciones pendientes o aprobadas y no se puede dar de baja");
            return;
        }

        System.out.println("Seguro que quieres dar de baja a " + adoptante.getNombre() + " "
                + adoptante.getApellidos() + "? (s/n)");
        String respuesta = sc.nextLine().trim();

        if (!respuesta.equalsIgnoreCase("s")) {
            System.out.println("Baja cancelada");
            return;
        }

        boolean baja = adoptanteDao.darDeBaja(dni);
        if (baja) {
            System.out.println("Adoptante dado de baja correctamente");
        } else {
            System.out.println("No se ha podido dar de baja el adoptante");
        }
    }
}