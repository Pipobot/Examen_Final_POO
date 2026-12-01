package cl.luzescena.model;

public enum Montaje {
    BASICO("Básico", 50),
    REFORZADO("Reforzado", 150);

    private final String etiqueta;
    private final int tarifa;

    Montaje(String etiqueta, int tarifa) {
        this.etiqueta = etiqueta;
        this.tarifa = tarifa;
    }

    public int getTarifa() {
        return tarifa;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
