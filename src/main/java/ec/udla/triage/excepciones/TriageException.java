package ec.udla.triage.excepciones;

/** Excepcion base de las reglas del negocio del sistema de turnos. */
public class TriageException extends Exception {
    public TriageException(String mensaje) {
        super(mensaje);
    }
}
