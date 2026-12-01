package menu;

import java.util.Scanner;

public class MenuGestion {

    private Scanner sc;
    private MenuAnimales menuAnimales;
    private MenuAdoptantes menuAdoptantes;
    private MenuAdopciones menuAdopciones;

    // Se comparte el mismo Scanner entre todos los menus
    public MenuGestion(Scanner sc) {
        this.sc = sc;
        menuAnimales = new MenuAnimales(sc);
        menuAdoptantes = new MenuAdoptantes(sc);
        menuAdopciones = new MenuAdopciones(sc);
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== GESTION =====");
            System.out.println("1. Animales");
            System.out.println("2. Adoptantes");
            System.out.println("3. Adopciones");
            System.out.println("4. Metadatos de la base de datos");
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
                    System.out.println("Los metadatos estaran disponibles en un paso posterior");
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