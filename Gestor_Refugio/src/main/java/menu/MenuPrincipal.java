package menu;

import dao.RefugioDao;
import idao.IRefugioDao;
import models.Refugio;
import utils.FechaUtils;
import utils.Validaciones;

import java.util.Scanner;

public class MenuPrincipal {

    private Scanner sc;
    private IRefugioDao refugioDao;

    public MenuPrincipal() {
        sc = new Scanner(System.in);
        refugioDao = new RefugioDao();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            mostrarDatosRefugio();

            System.out.println("1. Gestionar animales, adoptantes y adopciones");
            System.out.println("2. Modificar datos del refugio");
            System.out.println("0. Salir");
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
                    MenuGestion menuGestion = new MenuGestion(sc);
                    menuGestion.iniciar();
                    break;
                case 2:
                    modificarDatosRefugio();
                    break;
                case 0:
                    System.out.println("Hasta pronto");
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }

    private void mostrarDatosRefugio() {
        Refugio refugio = refugioDao.obtener();

        System.out.println();
        System.out.println("===== REFUGIO =====");

        if (refugio == null) {
            System.out.println("No se han podido cargar los datos del refugio");
        } else {
            System.out.println("Nombre: " + refugio.getNombre());
            System.out.println("Razon social: " + refugio.getRazonSocial());
            System.out.println("CIF: " + refugio.getCif());
            System.out.println("Fecha de apertura: " + FechaUtils.formatear(refugio.getFechaApertura()));
            System.out.println("Direccion: " + refugio.getCalle() + ", " + refugio.getCodigoPostal()
                    + " " + refugio.getCiudad() + " (" + refugio.getProvincia() + ")");
            System.out.println("Telefono: " + refugio.getTelefono());
            System.out.println("Email: " + refugio.getEmail());
        }

        System.out.println("===================");
    }

    private void modificarDatosRefugio() {
        Refugio refugio = refugioDao.obtener();
        if (refugio == null) {
            System.out.println("No se pueden modificar los datos porque no se han podido leer");
            return;
        }

        System.out.println("Modificar datos del refugio (pulsa Enter para dejar un dato igual)");

        String razonSocial = refugio.getRazonSocial();
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Razon social actual: " + refugio.getRazonSocial());
            System.out.println("Nueva razon social:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                razonSocial = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String cif = refugio.getCif();
        correcto = false;
        while (!correcto) {
            System.out.println("CIF actual: " + refugio.getCif());
            System.out.println("Nuevo CIF:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esCifValido(entrada)) {
                cif = entrada.toUpperCase();
                correcto = true;
            } else {
                System.out.println("Error: el CIF debe tener una letra, siete numeros y un caracter de control");
            }
        }

        String calle = refugio.getCalle();
        correcto = false;
        while (!correcto) {
            System.out.println("Calle actual: " + refugio.getCalle());
            System.out.println("Nueva calle:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                calle = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String codigoPostal = refugio.getCodigoPostal();
        correcto = false;
        while (!correcto) {
            System.out.println("Codigo postal actual: " + refugio.getCodigoPostal());
            System.out.println("Nuevo codigo postal:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esCodigoPostalValido(entrada)) {
                codigoPostal = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el codigo postal debe tener 5 numeros");
            }
        }

        String ciudad = refugio.getCiudad();
        correcto = false;
        while (!correcto) {
            System.out.println("Ciudad actual: " + refugio.getCiudad());
            System.out.println("Nueva ciudad:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                ciudad = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String provincia = refugio.getProvincia();
        correcto = false;
        while (!correcto) {
            System.out.println("Provincia actual: " + refugio.getProvincia());
            System.out.println("Nueva provincia:");
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                correcto = true;
            } else if (Validaciones.esTextoValido(entrada)) {
                provincia = entrada;
                correcto = true;
            } else {
                System.out.println("Error: el texto no puede superar los 100 caracteres");
            }
        }

        String telefono = refugio.getTelefono();
        correcto = false;
        while (!correcto) {
            System.out.println("Telefono actual: " + refugio.getTelefono());
            System.out.println("Nuevo telefono:");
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

        String email = refugio.getEmail();
        correcto = false;
        while (!correcto) {
            System.out.println("Email actual: " + refugio.getEmail());
            System.out.println("Nuevo email:");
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

        refugio.setRazonSocial(razonSocial);
        refugio.setCif(cif);
        refugio.setCalle(calle);
        refugio.setCodigoPostal(codigoPostal);
        refugio.setCiudad(ciudad);
        refugio.setProvincia(provincia);
        refugio.setTelefono(telefono);
        refugio.setEmail(email);

        boolean guardado = refugioDao.modificar(refugio);
        if (guardado) {
            System.out.println("Datos del refugio actualizados correctamente");
        } else {
            System.out.println("No se han podido guardar los cambios");
        }
    }
}