package ec.udla.triage.servicio;

import ec.udla.triage.excepciones.DatoInvalidoException;
import ec.udla.triage.excepciones.RecursoNoEncontradoException;
import ec.udla.triage.modelo.Paciente;
import ec.udla.triage.util.Validador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro de pacientes. Usa un HashMap con la cédula como clave:
 * buscar, registrar y verificar duplicados cuesta O(1) en promedio.
 */
public class GestorPacientes {
    private final Map<String, Paciente> pacientesPorCedula = new HashMap<>();

    public Paciente registrar(String cedula, String nombre, String apellido, LocalDate fechaNacimiento,
                              Paciente.Sexo sexo, String telefono, String alergias)
            throws DatoInvalidoException {
        String ced = cedula == null ? null : cedula.trim();
        Validador.validarCedula(ced);
        Validador.validarTexto(nombre, "nombre");
        Validador.validarTexto(apellido, "apellido");
        Validador.validarFechaNacimiento(fechaNacimiento);
        Validador.validarTelefono(telefono);
        Validador.validarAlergias(alergias);
        if (sexo == null) {
            throw new DatoInvalidoException("Debe seleccionar el sexo del paciente.");
        }
        if (pacientesPorCedula.containsKey(ced)) {
            throw new DatoInvalidoException("Ya existe un paciente registrado con la cedula " + ced + ".");
        }
        Paciente p = new Paciente(ced, nombre.trim(), apellido.trim(), fechaNacimiento,
                sexo, telefono == null ? "" : telefono.trim(), alergias);
        pacientesPorCedula.put(ced, p);
        return p;
    }

    public Paciente buscar(String cedula) throws RecursoNoEncontradoException {
        Paciente p = pacientesPorCedula.get(cedula == null ? null : cedula.trim());
        if (p == null) {
            throw new RecursoNoEncontradoException("No existe un paciente con cedula " + cedula + ".");
        }
        return p;
    }

    public boolean existe(String cedula) {
        return cedula != null && pacientesPorCedula.containsKey(cedula.trim());
    }

    public void actualizarContacto(String cedula, String telefono, String alergias)
            throws DatoInvalidoException, RecursoNoEncontradoException {
        Paciente p = buscar(cedula);
        Validador.validarTelefono(telefono);
        Validador.validarAlergias(alergias);
        p.setTelefono(telefono == null ? "" : telefono.trim());
        p.setAlergias(alergias);
    }

    public Paciente eliminar(String cedula) throws RecursoNoEncontradoException {
        Paciente p = pacientesPorCedula.remove(cedula == null ? null : cedula.trim());
        if (p == null) {
            throw new RecursoNoEncontradoException("No existe un paciente con cedula " + cedula + ".");
        }
        return p;
    }

    /** Lista de pacientes ordenada por apellido y nombre, sin permitir modificarla desde afuera. */
    public List<Paciente> listar() {
        List<Paciente> lista = new ArrayList<>(pacientesPorCedula.values());
        lista.sort(Comparator.comparing(Paciente::getApellido, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Paciente::getNombre, String.CASE_INSENSITIVE_ORDER));
        return Collections.unmodifiableList(lista);
    }

    public int cantidad() {
        return pacientesPorCedula.size();
    }
}
