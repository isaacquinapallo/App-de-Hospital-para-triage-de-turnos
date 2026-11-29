package ec.udla.triage.excepciones;

/** Se intento consultar o atender un turno sin pacientes en espera. */
public class ColaVaciaException extends TriageException {
    public ColaVaciaException() {
        super("No hay pacientes en espera.");
    }
}
