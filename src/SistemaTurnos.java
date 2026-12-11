public class SistemaTurnos {
    private final ColaPrioridad cola = new ColaPrioridad();
    private final ArbolTickets pendientes = new ArbolTickets();
    private int siguienteNumero = 1;

    public Ticket registrar(TipoAtencion tipo) {
        Ticket ticket = new Ticket(siguienteNumero, tipo);
        cola.encolar(ticket);
        pendientes.insertar(ticket);
        siguienteNumero++;
        return ticket;
    }

    public Ticket atender() {
        Ticket ticket = cola.desencolar();
        if (ticket != null) {
            pendientes.eliminar(ticket.getNumero());
        }
        return ticket;
    }

    public String mostrarFila() {
        return cola.listarOrdenAtencion();
    }

    public Ticket retirar(int numero) {
        Ticket ticket = pendientes.buscar(numero);
        if (ticket != null) {
            cola.eliminar(ticket);
            pendientes.eliminar(numero);
        }
        return ticket;
    }
}
