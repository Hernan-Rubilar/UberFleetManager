package modelo;

public class Van extends Viaje implements ConCargaAdicional {
    private String portaequipaje;
    private int sillaInfantil;

    public Van(String codigoViaje, double distanciaKm, int capacidadPasajeros, double tarifaBaseKm,
               Conductor conductor, String portaequipaje, int sillaInfantil) {
        super(codigoViaje, distanciaKm, capacidadPasajeros, tarifaBaseKm, conductor);
        this.portaequipaje = portaequipaje;
        this.sillaInfantil = sillaInfantil;
    }

    @Override
    public boolean tieneCargaExtra() {
        boolean tienePorta = (portaequipaje != null && portaequipaje.equalsIgnoreCase("si"));
        return tienePorta || sillaInfantil > 0;
    }

    @Override
    public double calcularCargoCarga() {
        double cargoPorta = (portaequipaje != null && portaequipaje.equalsIgnoreCase("si")) ? 12000 : 0;
        return cargoPorta + (sillaInfantil * 4000);
    }

    @Override
    public double calcularValorEstimado() {
        return (distanciaKm * tarifaBaseKm) + 25000 + calcularCargoCarga();
    }

    @Override
    public String getTipoVehiculo() {
        return "Van";
    }

    public String getPortaequipaje() { return portaequipaje; }
    public int getSillaInfantil() { return sillaInfantil; }
}