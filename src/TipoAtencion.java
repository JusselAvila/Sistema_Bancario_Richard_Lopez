public enum TipoAtencion {
    GENERAL("General"),
    PREFERENCIAL("Preferencial"),
    CAMBIO_MONEDA("Cambio de moneda");

    private final String nombre;

    TipoAtencion(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
