package modelo;

public abstract class Viaje {
    private final String codigoViaje;
    protected double distanciaKm;
    protected int capacidadPasajeros;
    protected double tarifaBaseKm;
    protected EstadoViaje estado;
    protected Conductor conductor;

    public Viaje(String codigoViaje, double distanciaKm, int capacidadPasajeros, double tarifaBaseKm, Conductor conductor) {
        if (codigoViaje == null || !codigoViaje.matches("^VJ-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato VJ-XXXX (ej: VJ-0001).");
        }
        if (conductor == null) {
            throw new IllegalArgumentException("El viaje debe tener un conductor asignado.");
        }
        this.codigoViaje = codigoViaje;
        this.distanciaKm = distanciaKm;
        this.capacidadPasajeros = capacidadPasajeros;
        this.tarifaBaseKm = tarifaBaseKm;
        this.conductor = conductor;
        this.estado = EstadoViaje.SOLICITADO;
    }

    public abstract double calcularValorEstimado();
    public abstract String getTipoVehiculo();

    public void avanzarEstado() {
        EstadoViaje[] estados = EstadoViaje.values();
        int indiceActual = this.estado.ordinal();
        if (indiceActual < estados.length - 1) {
            this.estado = estados[indiceActual + 1];
        }
    }

    public String getCodigoViaje() { return codigoViaje; }
    public double getDistanciaKm() { return distanciaKm; }
    public int getCapacidadPasajeros() { return capacidadPasajeros; }
    public double getTarifaBaseKm() { return tarifaBaseKm; }
    public EstadoViaje getEstado() { return estado; }
    public void setEstado(EstadoViaje estado) { this.estado = estado; }
    public Conductor getConductor() { return conductor; }
    public double getValorEstimado() { return calcularValorEstimado(); }
}