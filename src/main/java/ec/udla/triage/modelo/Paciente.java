package ec.udla.triage.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Paciente que llega a emergencias. Hereda los datos personales de Persona
 * y agrega la información clínica básica del registro.
 */
public class Paciente extends Persona {
    public enum Sexo { MASCULINO, FEMENINO, OTRO }

    private Sexo sexo;
    private String telefono;
    private String alergias;
    private final LocalDateTime fechaRegistro;

    public Paciente(String cedula, String nombre, String apellido, LocalDate fechaNacimiento,
                    Sexo sexo, String telefono, String alergias) {
        super(cedula, nombre, apellido, fechaNacimiento);
        this.sexo = sexo;
        this.telefono = telefono;
        this.alergias = (alergias == null || alergias.isBlank()) ? "Ninguna" : alergias.trim();
        this.fechaRegistro = LocalDateTime.now();
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = (alergias == null || alergias.isBlank()) ? "Ninguna" : alergias.trim();
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    /** Menores de 18 o mayores de 65 se consideran grupo vulnerable. */
    public boolean esGrupoVulnerable() {
        int edad = getEdad();
        return edad < 18 || edad >= 65;
    }

    @Override
    public String getRol() {
        return "Paciente";
    }
}
