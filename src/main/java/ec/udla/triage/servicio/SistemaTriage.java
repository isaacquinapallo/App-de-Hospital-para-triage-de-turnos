package ec.udla.triage.servicio;

import ec.udla.triage.excepciones.DatoInvalidoException;
import ec.udla.triage.modelo.Paciente;
import ec.udla.triage.modelo.ResultadoTriage;
import ec.udla.triage.modelo.SignosVitales;
import ec.udla.triage.modelo.Turno;

public class SistemaTriage {
    private final ClasificadorTriage clasificador;
    private final ColaAtencion colaAtencion;

    public SistemaTriage(ColaAtencion colaAtencion) {
        if (colaAtencion == null) {
            throw new IllegalArgumentException("La cola de atencion es obligatoria.");
        }
        this.clasificador = new ClasificadorTriage();
        this.colaAtencion = colaAtencion;
    }

    public ResultadoTriage clasificar(SignosVitales signos) {
        return clasificador.clasificar(signos);
    }

    public Turno registrarTurno(Paciente paciente, SignosVitales signos)
            throws DatoInvalidoException {
        if (paciente == null || signos == null) {
            throw new DatoInvalidoException("Paciente y signos vitales son obligatorios.");
        }
        ResultadoTriage resultado = clasificador.clasificar(signos);
        return colaAtencion.encolar(paciente, signos, resultado.getNivel());
    }

    public ColaAtencion getColaAtencion() {
        return colaAtencion;
    }
}
