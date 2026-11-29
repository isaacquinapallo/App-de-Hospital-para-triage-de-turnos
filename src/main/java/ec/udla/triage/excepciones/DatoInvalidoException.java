package ec.udla.triage.excepciones;

/** Un dato ingresado no cumple las validaciones. */
public class DatoInvalidoException extends TriageException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
