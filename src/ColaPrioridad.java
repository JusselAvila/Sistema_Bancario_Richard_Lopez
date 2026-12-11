public class ColaPrioridad {
    private final Cola<Ticket> generales = new Cola<>();
    private final Cola<Ticket> preferenciales = new Cola<>();
    private final Cola<Ticket> cambios = new Cola<>();
    private int generalesAtendidos;

    public void encolar(Ticket ticket) {
        colaDe(ticket.getTipo()).encolar(ticket);
    }

    public void eliminar(Ticket ticket) {
        colaDe(ticket.getTipo()).eliminar(ticket);
    }

    public Ticket desencolar() {
        if (!preferenciales.estaVacia()) {
            return preferenciales.desencolar();
        }
        if (!cambios.estaVacia() && (generalesAtendidos == 2 || generales.estaVacia())) {
            generalesAtendidos = 0;
            return cambios.desencolar();
        }
        if (generales.estaVacia()) {
            return null;
        }

        // Si no hay cambios, se siguen atendiendo generales y se conserva el cupo.
        generalesAtendidos = Math.min(2, generalesAtendidos + 1);
        return generales.desencolar();
    }

    public String listarOrdenAtencion() {
        ColaPrioridad copia = new ColaPrioridad();
        preferenciales.copiarEn(copia.preferenciales);
        generales.copiarEn(copia.generales);
        cambios.copiarEn(copia.cambios);
        copia.generalesAtendidos = generalesAtendidos;

        StringBuilder fila = new StringBuilder();
        Ticket ticket = copia.desencolar();
        while (ticket != null) {
            fila.append(ticket).append(System.lineSeparator());
            ticket = copia.desencolar();
        }
        return fila.toString();
    }

    private Cola<Ticket> colaDe(TipoAtencion tipo) {
        switch (tipo) {
            case GENERAL:
                return generales;
            case PREFERENCIAL:
                return preferenciales;
            case CAMBIO_MONEDA:
                return cambios;
            default:
                throw new IllegalArgumentException("Tipo de atención desconocido");
        }
    }
}
