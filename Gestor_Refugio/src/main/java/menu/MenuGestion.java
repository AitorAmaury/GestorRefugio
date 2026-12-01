package menu;

import java.util.Scanner;

public class MenuGestion {

    private Scanner sc;
    private MenuAnimales menuAnimales;
    private MenuAdoptantes menuAdoptantes;
    private MenuAdopciones menuAdopciones;
    private MenuExportacion menuExportacion;
    private MenuMetadatos menuMetadatos;

    // Se comparte el mismo Scanner entre todos los menus
    public MenuGestion(Scanner sc) {
        this.sc = sc;
        menuAnimales = new MenuAnimales(sc);
        menuAdoptantes = new MenuAdoptantes(sc);
        menuAdopciones = new MenuAdopciones(sc);
        menuExportacion = new MenuExportacion(sc);
        menuMetadatos = new MenuMetadatos(sc);
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== GESTION =====");
            System.out.println("1. Animales");
            System.out.println("2. Adoptantes");
            System.out.println("3. Adopciones");
            System.out.println("4. Exportar datos (JSON / XML)");
            System.out.println("5. Metadatos de la base de datos");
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
                    menuAnimales.iniciar();
                    break;
                case 2:
                    menuAdoptantes.iniciar();
                    break;
                case 3:
                    menuAdopciones.iniciar();
                    break;
                case 4:
                    menuExportacion.iniciar();
                    break;
                case 5:
                    menuMetadatos.iniciar();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }
}