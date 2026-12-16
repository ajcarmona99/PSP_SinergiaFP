//record Peticion(int id, String operacion, int a, int b) {}
// Dentrro del programa queremos trabajar con datos Java, no buscar continuamente fragmentos dentro de un String.
// Este record agrupa los cuatro datos de una petición. Podemos consultar sus componentes con id(), operacion(), a(), b().

// Objetivo Peticion(casteamos a un objeto de tipo XML) - Texto XML(analizar y reconstruimos ese texto) - Objeto Peticion

// No vamos a interpretar XML con split() ni con búsquedas manuales. Utilizaremos un analizador XML del JDK.
// Como el texto procede de otro programa, configuramos el analizador y no permitimos acceso a recursos externos.

import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

public class Ejemplo01_Sesion4Redes_Grabada {
    // Limite del contenido de una linea
    static final int MAXIMO = 1024;

    // Representacion de la peticion dentro de Java
    record Peticion(int id, String operacion, int a, int b){}

    static Element analizar(String xml) throws Exception {

        DocumentBuilderFactory fabrica =
                DocumentBuilderFactory.newDefaultInstance();

        // Activamos restricciones de procesamiento.
        fabrica.setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING, true
        );

        // Este protocolo no necesita declaraciones DOCTYPE.
        fabrica.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        // No permitimos acceso a DTD o esquemas externos.
        fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        fabrica.setXIncludeAware(false);
        fabrica.setExpandEntityReferences(false);

        // Creamos un analizador para esta llamada.
        // No compartimos un DocumentBuilder entre trabajadores.
        DocumentBuilder parser = fabrica.newDocumentBuilder();

        // Propagamos los errores en lugar de imprimirlos automáticamente.
        parser.setErrorHandler(new DefaultHandler() {

            @Override
            public void error(SAXParseException e)
                    throws SAXException {
                throw e;
            }

            @Override
            public void fatalError(SAXParseException e)
                    throws SAXException {
                throw e;
            }
        });

        // Analizamos el texto y devolvemos su elemento raíz.
        return parser.parse(
                new InputSource(new StringReader(xml))
        ).getDocumentElement();
    }

    static void validar(Peticion peticion){
        if (peticion.id() < 1 || peticion.a() < -10000 || peticion.b() < -10000 || peticion.operacion() == null || !peticion.operacion().matches("[A-Z]{1,16}")){
            throw new IllegalArgumentException("Datos fuera del contrato");
        }
    }

    static String serializar(Peticion peticion){
        validar(peticion);

        return "<peticion id=\"" + peticion.id()+"\" operacion=\"" + peticion.operacion() + "\" a=\"" + peticion.a()   + "\" b=\"" + peticion.b() + "\"/>";
    }

    static Peticion reconstruir(String xml) throws Exception{
        Element elemento = analizar(xml);

        if (!elemento.getTagName().equals("peticion") || elemento.getAttributes().getLength()!=4|| elemento.hasChildNodes()){
            throw new IllegalArgumentException("Estructura no admitida");
        }

        int id = Integer.parseInt(elemento.getAttribute("id"));
        int a = Integer.parseInt(elemento.getAttribute("a"));
        int b = Integer.parseInt(elemento.getAttribute("b"));

        String operacion = elemento.getAttribute("operacion");
        Peticion peticion = new Peticion(id, operacion, a, b);
        validar(peticion);
        return peticion;
    }

    static String respuesta(int id, String estado, long resultado){
        return "<respuesta id=\"" + id+"\" estado=\"" + estado + "\" resultado=\""+ resultado + "\"/>";
    }

    static String procesar(String xml) throws Exception{

            Peticion peticion = reconstruir(xml);
            if (!peticion.operacion().equals("SUMA")){
                return respuesta(peticion.id(), "ERROR_OPERACION", 0);
            }

            long resultado = (long) peticion.a() + peticion.b();

            return respuesta(peticion.id(),  "OK", resultado);

    }

    static String leer(Reader entrada) throws IOException{
        StringBuilder texto = new StringBuilder();
        int caracter;

        while ((caracter = entrada.read()) != -1){
            if (caracter == '\n'){
                return texto.toString();
            }

            if (texto.length() >= MAXIMO){
                throw new IOException("Linea demasiado larga");
            }

            texto.append((char) caracter);
        }

        return null;
    }

    static void enviar(BufferedWriter salida, String xml) throws IOException{
        salida.write(xml);
        salida.write("\n");
        salida.flush();
    }

    public static void main(String[] args) throws Exception{
        Peticion original = new Peticion(1, "SUMA", 20, 22);

        String xml = serializar(original);

        System.out.println("XML = " + xml);

        Peticion reconstruida = reconstruir(xml);

        System.out.println("Objeto = " + reconstruida);
        System.out.println("Respuesta = " + procesar(xml));
    }
}
