import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Servidor web: conecta la página React con SistemaTurnos.
 * No modifica ninguna clase del sistema: solo las usa.
 *
 *   POST   /api/tickets        {"tipo":"GENERAL"}  -> registra un ticket
 *   POST   /api/atender                            -> atiende al siguiente
 *   DELETE /api/tickets/{n}                        -> retira el ticket n
 *   GET    /api/fila                               -> fila de espera + último atendido
 *
 * Además entrega los archivos de la página (carpeta web/, que es el build de React).
 * El JSON se arma a mano.
 */
public class ServidorApi {
    private static final int PUERTO_LOCAL = 8080;
    private static final Path CARPETA_WEB = Path.of("web").toAbsolutePath().normalize();

    private final SistemaTurnos sistema = new SistemaTurnos();
    private Ticket ultimoAtendido; // SistemaTurnos no lo guarda, lo recuerda el servidor

    public static void main(String[] args) throws IOException {
        // En Render el puerto llega por la variable de entorno PORT; en tu PC se usa 8080.
        String puertoEntorno = System.getenv("PORT");
        int puerto = puertoEntorno != null ? Integer.parseInt(puertoEntorno) : PUERTO_LOCAL;

        HttpServer servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        ServidorApi api = new ServidorApi();
        servidor.createContext("/", api::manejar);
        servidor.start();
        System.out.println("Servidor listo en el puerto " + puerto);
    }

    // ------------------------------------------------------------ enrutado

    private void manejar(HttpExchange ex) throws IOException {
        try {
            String metodo = ex.getRequestMethod();
            String ruta = ex.getRequestURI().getPath();

            if (metodo.equals("OPTIONS")) {
                enviar(ex, 204, "text/plain", null);
            } else if (metodo.equals("GET") && !ruta.startsWith("/api/")) {
                enviarArchivo(ex, ruta);
            } else if (metodo.equals("POST") && ruta.equals("/api/tickets")) {
                registrar(ex);
            } else if (metodo.equals("POST") && ruta.equals("/api/atender")) {
                atender(ex);
            } else if (metodo.equals("DELETE") && ruta.startsWith("/api/tickets/")) {
                retirar(ex, ruta.substring("/api/tickets/".length()));
            } else if (metodo.equals("GET") && ruta.equals("/api/fila")) {
                enviarJson(ex, 200, jsonFila());
            } else {
                enviarJson(ex, 404, jsonMensaje(false, "Ruta no encontrada"));
            }
        } catch (Exception e) {
            enviarJson(ex, 500, jsonMensaje(false, "Error interno del servidor"));
        }
    }

    // ------------------------------------------------------------ acciones

    private void registrar(HttpExchange ex) throws IOException {
        String cuerpo = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        TipoAtencion tipo = leerTipo(cuerpo);
        if (tipo == null) {
            enviarJson(ex, 400, jsonMensaje(false, "Tipo de atención inválido"));
            return;
        }
        Ticket ticket = sistema.registrar(tipo);
        enviarJson(ex, 201, jsonTicket(ticket));
    }

    private void atender(HttpExchange ex) throws IOException {
        Ticket ticket = sistema.atender();
        if (ticket == null) {
            enviarJson(ex, 200, "{\"ticket\":null,\"mensaje\":\"No hay tickets en espera.\"}");
            return;
        }
        ultimoAtendido = ticket;
        enviarJson(ex, 200, "{\"ticket\":" + jsonTicket(ticket) + ",\"mensaje\":\"Atendiendo " + ticket + "\"}");
    }

    private void retirar(HttpExchange ex, String texto) throws IOException {
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            enviarJson(ex, 400, jsonMensaje(false, "El número de ticket debe ser un entero."));
            return;
        }
        Ticket ticket = sistema.retirar(numero);
        if (ticket == null) {
            enviarJson(ex, 404, jsonMensaje(false, "El ticket #" + numero + " no está en espera."));
        } else {
            enviarJson(ex, 200, jsonMensaje(true, "Retirado " + ticket));
        }
    }

    // ------------------------------------------------------------ JSON a mano

    private TipoAtencion leerTipo(String cuerpo) {
        for (TipoAtencion tipo : TipoAtencion.values()) {
            if (cuerpo.contains("\"" + tipo.name() + "\"")) {
                return tipo;
            }
        }
        return null;
    }

    private String jsonTicket(Ticket t) {
        return "{\"numero\":" + t.getNumero() + ",\"tipo\":\"" + t.getTipo().name()
                + "\",\"nombre\":\"" + t.getTipo() + "\"}";
    }

    private String jsonMensaje(boolean ok, String mensaje) {
        return "{\"ok\":" + ok + ",\"mensaje\":\"" + mensaje.replace("\"", "\\\"") + "\"}";
    }

    /**
     * sistema.mostrarFila() devuelve texto, una línea por ticket: "Ticket #5 - Preferencial".
     * Aquí cada línea se convierte en un objeto JSON (número y tipo).
     */
    private String jsonFila() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"actual\":").append(ultimoAtendido == null ? "null" : jsonTicket(ultimoAtendido));
        sb.append(",\"fila\":[");

        int posicion = 1;
        for (String linea : sistema.mostrarFila().split("\\R")) {
            int almohadilla = linea.indexOf('#');
            int guion = linea.indexOf(" - ");
            if (almohadilla < 0 || guion < 0) {
                continue; // línea vacía
            }
            int numero = Integer.parseInt(linea.substring(almohadilla + 1, guion).trim());
            String nombre = linea.substring(guion + 3).trim();

            if (posicion > 1) {
                sb.append(',');
            }
            sb.append("{\"posicion\":").append(posicion)
              .append(",\"numero\":").append(numero)
              .append(",\"tipo\":\"").append(tipoPorNombre(nombre))
              .append("\",\"nombre\":\"").append(nombre).append("\"}");
            posicion++;
        }
        return sb.append("]}").toString();
    }

    private String tipoPorNombre(String nombre) {
        for (TipoAtencion tipo : TipoAtencion.values()) {
            if (tipo.toString().equals(nombre)) {
                return tipo.name();
            }
        }
        return "GENERAL";
    }

    // ------------------------------------------------------------ archivos de la página

    private void enviarArchivo(HttpExchange ex, String ruta) throws IOException {
        String nombre = ruta.equals("/") ? "index.html" : ruta.substring(1);
        Path archivo = CARPETA_WEB.resolve(nombre).normalize();
        // Seguridad: solo archivos dentro de web/
        if (!archivo.startsWith(CARPETA_WEB) || !Files.isRegularFile(archivo)) {
            enviarJson(ex, 404, jsonMensaje(false, "No encontrado. ¿Existe la carpeta web/ con la página compilada?"));
            return;
        }
        enviar(ex, 200, tipoDeArchivo(nombre), Files.readAllBytes(archivo));
    }

    private String tipoDeArchivo(String nombre) {
        if (nombre.endsWith(".html")) return "text/html";
        if (nombre.endsWith(".js")) return "text/javascript";
        if (nombre.endsWith(".css")) return "text/css";
        if (nombre.endsWith(".svg")) return "image/svg+xml";
        if (nombre.endsWith(".png")) return "image/png";
        if (nombre.endsWith(".ico")) return "image/x-icon";
        if (nombre.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------ respuestas

    private void enviarJson(HttpExchange ex, int codigo, String json) throws IOException {
        enviar(ex, codigo, "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private void enviar(HttpExchange ex, int codigo, String tipo, byte[] cuerpo) throws IOException {
        // CORS abierto: permite que "npm run dev" (puerto 5173) hable con este servidor (8080)
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        if (cuerpo == null) {
            ex.sendResponseHeaders(codigo, -1);
            ex.close();
            return;
        }
        ex.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
        ex.sendResponseHeaders(codigo, cuerpo.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(cuerpo);
        }
    }
}
