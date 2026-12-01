package menu;

import dao.MetadatosDao;
import exportacion.ExportadorJson;
import exportacion.ExportadorXml;
import idao.IMetadatosDao;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuMetadatos {

    private static final String CARPETA = "exportaciones/";

    private Scanner sc;
    private IMetadatosDao metadatosDao;
    private ExportadorJson exportadorJson;
    private ExportadorXml exportadorXml;

    public MenuMetadatos(Scanner sc) {
        this.sc = sc;
        metadatosDao = new MetadatosDao();
        exportadorJson = new ExportadorJson();
        exportadorXml = new ExportadorXml();
    }

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println();
            System.out.println("===== METADATOS =====");
            System.out.println("1. Ver base de datos y colecciones");
            System.out.println("2. Ver indices");
            System.out.println("3. Exportar metadatos");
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
                    verColecciones();
                    break;
                case 2:
                    verIndices();
                    break;
                case 3:
                    exportarMetadatos();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Error: opcion no valida");
                    break;
            }
        }
    }

    private void verColecciones() {
        Document metadatos = metadatosDao.obtenerMetadatos();
        if (metadatos == null) {
            System.out.println("No se han podido leer los metadatos");
            return;
        }

        System.out.println();
        System.out.println("===== BASE DE DATOS Y COLECCIONES =====");
        System.out.println("Base de datos: " + metadatos.getString("baseDatos"));
        System.out.println("Colecciones:");

        List<Document> colecciones = metadatos.getList("colecciones", Document.class);
        for (Document coleccion : colecciones) {
            List<Document> indices = coleccion.getList("indices", Document.class);
            System.out.println("  - " + coleccion.getString("nombre")
                    + " | " + coleccion.getLong("numeroDocumentos") + " documentos"
                    + " | " + indices.size() + " indices");
        }
    }

    private void verIndices() {
        Document metadatos = metadatosDao.obtenerMetadatos();
        if (metadatos == null) {
            System.out.println("No se han podido leer los metadatos");
            return;
        }

        System.out.println();
        System.out.println("===== INDICES =====");

        List<Document> colecciones = metadatos.getList("colecciones", Document.class);
        for (Document coleccion : colecciones) {
            System.out.println("Coleccion " + coleccion.getString("nombre") + ":");

            List<Document> indices = coleccion.getList("indices", Document.class);
            for (Document indice : indices) {
                String unico = "no";
                if (indice.getBoolean("unico")) {
                    unico = "si";
                }
                System.out.println("  - " + indice.getString("nombre")
                        + " | campos: " + indice.getString("campos")
                        + " | tipo: " + indice.getString("tipo")
                        + " | unico: " + unico);
            }
        }
    }

    private void exportarMetadatos() {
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

        Document metadatos = metadatosDao.obtenerMetadatos();
        if (metadatos == null) {
            System.out.println("No se han podido leer los metadatos");
            return;
        }

        List<Document> lista = new ArrayList<>();
        lista.add(metadatos);

        if (formato.equals("1") || formato.equals("3")) {
            String rutaJson = CARPETA + "metadatos.json";
            boolean jsonCorrecto = exportadorJson.exportar(rutaJson, "metadatos", lista);
            if (jsonCorrecto) {
                System.out.println("Metadatos exportados a " + rutaJson);
            }
        }

        if (formato.equals("2") || formato.equals("3")) {
            String rutaXml = CARPETA + "metadatos.xml";
            boolean xmlCorrecto = exportadorXml.exportar(rutaXml, "metadatos", "metadato", lista);
            if (xmlCorrecto) {
                System.out.println("Metadatos exportados a " + rutaXml);
            }
        }
    }
}