public class Ticket {
    private final int numero;
    private final TipoAtencion tipo;

    public Ticket(int numero, TipoAtencion tipo) {
        this.numero = numero;
        this.tipo = tipo;
    }

    public int getNumero() {
        return numero;
    }

    public TipoAtencion getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return "Ticket #" + numero + " - " + tipo;
    }
}
