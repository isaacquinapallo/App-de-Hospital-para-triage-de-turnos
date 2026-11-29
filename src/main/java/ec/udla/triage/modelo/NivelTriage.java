package ec.udla.triage.modelo;

public enum NivelTriage {
    RESUCITACION(1, "Nivel 1 - Resucitacion"),
    EMERGENCIA(2, "Nivel 2 - Emergencia"),
    URGENCIA(3, "Nivel 3 - Urgencia"),
    MENOR(4, "Nivel 4 - Menor"),
    NO_URGENTE(5, "Nivel 5 - No urgente");

    private final int codigo;
    private final String descripcion;

    NivelTriage(int codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public NivelTriage subir() {
        return codigo == 1 ? this : values()[ordinal() - 1];
    }
}
