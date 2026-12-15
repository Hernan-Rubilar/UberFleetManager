package modelo;

public class Moto extends Viaje {
    private boolean incluyeCascoExtra;
    private int cilindrada;

    public Moto(String codigoViaje, double distanciaKm, double tarifaBaseKm,
                Conductor conductor, boolean incluyeCascoExtra, int cilindrada) {
        // Una moto admite 1 pasajero base (o 2 si lleva casco extra)
        super(codigoViaje, distanciaKm, incluyeCascoExtra ? 2 : 1, tarifaBaseKm, conductor);
        this.incluyeCascoExtra = incluyeCascoExtra;
        this.cilindrada = cilindrada;
    }

    public boolean isIncluyeCascoExtra() {
        return incluyeCascoExtra;
    }

    public void setIncluyeCascoExtra(boolean incluyeCascoExtra) {
        this.incluyeCascoExtra = incluyeCascoExtra;
        this.capacidadPasajeros = incluyeCascoExtra ? 2 : 1;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = cilindrada;
    }

    @Override
    public double calcularValorEstimado() {
        double subtotal = distanciaKm * tarifaBaseKm;
        double recargoCasco = incluyeCascoExtra ? 1000.0 : 0.0;
        return subtotal + recargoCasco;
    }

    @Override
    public String getTipoVehiculo() {
        return "Moto " + cilindrada + "cc" + (incluyeCascoExtra ? " (Con casco extra)" : "");
    }
}