import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.*;

public class Ejemplo03_Sesion4Redes_Grabada {

    static final int MAXIMO = 1024;

    // Representacion de la peticion dentro de Java
    record Peticion3(int id, String operacion, int a, int b){}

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

    static void validar(Peticion3 peticion){
        if (peticion.id() < 1 || peticion.a() < -10000 || peticion.b() < -10000 || peticion.operacion() == null || !peticion.operacion().matches("[A-Z]{1,16}")){
            throw new IllegalArgumentException("Datos fuera del contrato");
        }
    }

    static String serializar(Peticion3 peticion){
        validar(peticion);

        return "<peticion id=\"" + peticion.id()+"\" operacion=\"" + peticion.operacion() + "\" a=\"" + peticion.a()   + "\" b=\"" + peticion.b() + "\"/>";
    }

    static Peticion3 reconstruir(String xml) throws Exception{
        Element elemento = analizar(xml);

        if (!elemento.getTagName().equals("peticion") || elemento.getAttributes().getLength()!=4|| elemento.hasChildNodes()){
            throw new IllegalArgumentException("Estructura no admitida");
        }

        int id = Integer.parseInt(elemento.getAttribute("id"));
        int a = Integer.parseInt(elemento.getAttribute("a"));
        int b = Integer.parseInt(elemento.getAttribute("b"));

        String operacion = elemento.getAttribute("operacion");
        Peticion3 peticion = new Peticion3(id, operacion, a, b);
        validar(peticion);
        return peticion;
    }

    static String respuesta(int id, String estado, long resultado){
        return "<respuesta id=\"" + id+"\" estado=\"" + estado + "\" resultado=\""+ resultado + "\"/>";
    }

    static String procesar(String xml) throws Exception{

        Peticion3 peticion = reconstruir(xml);
        if (!peticion.operacion().equals("SUMA")){
            return respuesta(peticion.id(), "ERROR_OPERACION", 0);
        }

        long resultado = (long) peticion.a() + peticion.b();

        return respuesta(peticion.id(),  "OK", resultado);

    }

    static String leer(Reader entrada) throws IOException {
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

    static void atender(Socket conexion){
        // Este se responsabiliza de cerrar la conexion
        try(conexion) {
            conexion.setSoTimeout(3000);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(
                    conexion.getInputStream(), StandardCharsets.UTF_8
            ));

            BufferedWriter salida = new BufferedWriter(new OutputStreamWriter(
                    conexion.getOutputStream(), StandardCharsets.UTF_8
            ));

            // Una peticion por conexion
            String xml = leer(entrada);

            if (xml == null){
                return;
            }

            System.out.println(
                    Thread.currentThread().getName() + " atiende " + conexion.getRemoteSocketAddress()
            );

            String respuesta = procesar(xml);

            enviar(salida, respuesta);
        }catch (Exception e){
            System.err.println("Conexión cerrada: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception{
        int puerto = 5003;

        ThreadPoolExecutor pool = new ThreadPoolExecutor(2, 2, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(4));

        // Incluye conexiones en ejecuciencion y pendientes
        Set<Socket> conexiones = ConcurrentHashMap.newKeySet();

        try(
                ServerSocket escucha = new ServerSocket()
                ) {
            escucha.bind(new InetSocketAddress("127.0.0.1", puerto));

            escucha.setSoTimeout(30_000);

            for (int numero = 0; numero < 6; numero++){
                Socket conexion;

                try {
                    conexion = escucha.accept();
                }catch (SocketTimeoutException e){
                    System.out.println("Fin de espera de conexiones");
                    break;
                }

                conexiones.add(conexion);

                try {
                    pool.execute(()->{
                        try {
                            atender(conexion);
                        }finally {
                            conexiones.remove(conexion);
                        }
                    });
                }catch (RejectedExecutionException e){
                    conexiones.remove(conexion);
                    conexion.close();
                    System.out.println("Conexion rechazada");
                }
            }
        }finally {
            // No aceptamos nuevas tareas
            pool.shutdown();

            try {
                pool.awaitTermination(12, TimeUnit.SECONDS);
            }finally {
                for (Socket conexion:conexiones){
                    try {
                        conexion.close();
                    }catch (IOException e){
                        // Siga cerrando las demas
                    }
                }
                pool.shutdownNow();

                if (!pool.awaitTermination(3, TimeUnit.SECONDS)){
                    System.out.println("El ejecutor continua activo");
                }
            }
        }
    }
}
