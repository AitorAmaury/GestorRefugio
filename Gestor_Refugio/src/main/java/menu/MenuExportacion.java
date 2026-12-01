package menu;

import dao.ExportacionDao;
import exportacion.ExportadorJson;
import exportacion.ExportadorXml;
import idao.IExportacionDao;
import org.bson.Document;

import java.util.List;
import java.util.Scanner;

public class MenuExportacion {

    private static final String CARPETA = "exportaciones/";

    private Scanner sc;
    private IExportacionDao exportacionDao;
    private ExportadorJson exportadorJson;
    private ExportadorXml exportadorXml;

    public MenuExportacion(Scanner sc) {
        this.sc = sc;
        exportacionDao = new ExportacionDao();
        exportadorJson = new ExportadorJson();
        exportadorXml = new ExportadorXml();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== EXPORTAR DATOS =====");
            System.out.println("1. Exportar animales");
            System.out.println("2. Exportar adoptantes");
            System.out.println("3. Exportar adopciones");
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
                    exportar("animales", "animal");
                    break;
                case 2:
                    exportar("adoptantes", "adoptante");
                    break;
                case 3:
                    exportar("adopciones", "adopcion");
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }

    private void exportar(String coleccion, String nombreElemento) {
        String formato = "";
        boolean correcto = false;
        while (!correcto) {
            System.out.println("Formato de exportacion:");
            System.out.println("1. JSON");
            System.out.println("2. XML");
            System.out.println("3. Los dos");
            formato = sc.nextLine().trim();
            if (formato.equals("1") || formato.equals("2") || formato.equals("3")) {
                correcto = true;
            } else {
                System.out.println("Error: elige 1, 2 o 3");
            }
        }

        List<Document> documentos = exportacionDao.obtenerDocumentos(coleccion);
        if (documentos == null) {
            System.out.println("No se han podido leer los datos de " + coleccion);
            return;
        }
        if (documentos.isEmpty()) {
            System.out.println("No hay datos en " + coleccion + " para exportar");
            return;
        }

        if (formato.equals("1") || formato.equals("3")) {
            String rutaJson = CARPETA + coleccion + ".json";
            boolean jsonCorrecto = exportadorJson.exportar(rutaJson, coleccion, documentos);
            if (jsonCorrecto) {
                System.out.println("Exportados " + documentos.size() + " documentos a " + rutaJson);
            }
        }

        if (formato.equals("2") || formato.equals("3")) {
            String rutaXml = CARPETA + coleccion + ".xml";
            boolean xmlCorrecto = exportadorXml.exportar(rutaXml, coleccion, nombreElemento, documentos);
            if (xmlCorrecto) {
                System.out.println("Exportados " + documentos.size() + " documentos a " + rutaXml);
            }
        }
    }
}