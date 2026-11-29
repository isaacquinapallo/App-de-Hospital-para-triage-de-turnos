package ec.udla.triage.excepciones;

/** Se busco un paciente o turno que no existe. */
public class RecursoNoEncontradoException extends TriageException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
