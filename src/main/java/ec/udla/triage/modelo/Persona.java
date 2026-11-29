package ec.udla.triage.modelo;

import java.time.LocalDate;
import java.time.Period;

/**
 * Clase base con los datos comunes de cualquier persona del sistema.
 * Paciente hereda de esta clase.
 */
public abstract class Persona {
    private final String cedula;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    protected Persona(String cedula, String nombre, String apellido, LocalDate fechaNacimiento) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /** Edad en años cumplidos a la fecha actual. */
    public int getEdad() {
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    /** Cada subclase describe su rol dentro del sistema. */
    public abstract String getRol();

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + cedula + ")";
    }
}
