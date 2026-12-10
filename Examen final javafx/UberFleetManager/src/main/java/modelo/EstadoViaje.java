package modelo;

public enum EstadoViaje {
    SOLICITADO,
    EN_CURSO,
    FINALIZADO,
    CANCELADO;

    public static EstadoViaje getUltimoEstado() {
        EstadoViaje[] valores = values();
        return valores[valores.length - 1];
    }
}