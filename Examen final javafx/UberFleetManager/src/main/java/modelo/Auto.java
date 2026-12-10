package modelo;

public class Auto extends Viaje {
    private String aireAcondicionado;
    private int cantidadMaletas;

    public Auto(String codigoViaje, double distanciaKm, int capacidadPasajeros, double tarifaBaseKm,
                Conductor conductor, String aireAcondicionado, int cantidadMaletas) {
        super(codigoViaje, distanciaKm, capacidadPasajeros, tarifaBaseKm, conductor);
        this.aireAcondicionado = aireAcondicionado;
        this.cantidadMaletas = cantidadMaletas;
    }

    @Override
    public double calcularValorEstimado() {
        double bonoAire = (aireAcondicionado != null && aireAcondicionado.equalsIgnoreCase("si")) ? 15000 : 0;
        return (distanciaKm * tarifaBaseKm) + bonoAire + (cantidadMaletas * 2000);
    }

    @Override
    public String getTipoVehiculo() {
        return "Auto";
    }

    public String getAireAcondicionado() { return aireAcondicionado; }
    public int getCantidadMaletas() { return cantidadMaletas; }
}