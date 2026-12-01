package exportacion;

import org.bson.Document;
import org.w3c.dom.Element;
import utils.FechaUtils;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ExportadorXml {

    public boolean exportar(String rutaFichero, String nombreRaiz, String nombreElemento, List<Document> documentos) {
        try {
            Path ruta = Paths.get(rutaFichero);
            if (ruta.getParent() != null) {
                Files.createDirectories(ruta.getParent());
            }

            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            org.w3c.dom.Document xml = constructor.newDocument();

            Element raiz = xml.createElement(nombreRaiz);
            xml.appendChild(raiz);

            for (Document doc : documentos) {
                Element elemento = xml.createElement(nombreElemento);
                rellenarElemento(xml, elemento, doc);
                raiz.appendChild(elemento);
            }

            Transformer transformador = TransformerFactory.newInstance().newTransformer();
            transformador.setOutputProperty(OutputKeys.INDENT, "yes");
            transformador.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformador.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformador.transform(new DOMSource(xml), new StreamResult(new File(rutaFichero)));

            return true;

        } catch (IOException e) {
            System.out.println("Error al crear la carpeta o el fichero XML: " + e.getMessage());
            return false;
        } catch (ParserConfigurationException e) {
            System.out.println("Error al preparar el XML: " + e.getMessage());
            return false;
        } catch (TransformerException e) {
            System.out.println("Error al escribir el XML: " + e.getMessage());
            return false;
        } catch (RuntimeException e) {
            System.out.println("Error al generar el XML: " + e.getMessage());
            return false;
        }
    }

    // Convierte cada campo del documento en un elemento XML hijo.
    // Si el valor es un subdocumento o una lista, se vuelve a llamar a si mismo.
    private void rellenarElemento(org.w3c.dom.Document xml, Element padre, Document doc) {
        for (Map.Entry<String, Object> campo : doc.entrySet()) {
            Element hijo = xml.createElement(campo.getKey());
            Object valor = campo.getValue();

            if (valor instanceof Document) {
                rellenarElemento(xml, hijo, (Document) valor);
            } else if (valor instanceof List) {
                for (Object item : (List<?>) valor) {
                    Element elementoLista = xml.createElement("elemento");
                    if (item instanceof Document) {
                        rellenarElemento(xml, elementoLista, (Document) item);
                    } else {
                        elementoLista.setTextContent(textoDelValor(item));
                    }
                    hijo.appendChild(elementoLista);
                }
            } else {
                hijo.setTextContent(textoDelValor(valor));
            }

            padre.appendChild(hijo);
        }
    }

    private String textoDelValor(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof Date) {
            return FechaUtils.formatear(FechaUtils.aLocalDate((Date) valor));
        }
        return String.valueOf(valor);
    }
}