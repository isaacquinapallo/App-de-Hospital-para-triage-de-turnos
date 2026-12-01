package ec.udla.triage.util;

import ec.udla.triage.excepciones.DatoInvalidoException;

import java.time.LocalDate;

/**
 * Validaciones de los datos del registro de pacientes.
 * Incluye la validación de cédula ecuatoriana con el algoritmo módulo 10.
 */
public final class Validador {
    private static final int[] COEFICIENTES = {2, 1, 2, 1, 2, 1, 2, 1, 2};

    private Validador() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Valida una cédula ecuatoriana de 10 dígitos:
     * 1. Solo números y exactamente 10 dígitos.
     * 2. Provincia (dos primeros dígitos) entre 01 y 24.
     * 3. Tercer dígito menor que 6 (persona natural).
     * 4. Dígito verificador con módulo 10.
     */
    public static boolean esCedulaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return false;
        }
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || provincia > 24) {
            return false;
        }
        if (cedula.charAt(2) - '0' >= 6) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int producto = (cedula.charAt(i) - '0') * COEFICIENTES[i];
            if (producto > 9) {
                producto -= 9;
            }
            suma += producto;
        }
        int verificadorCalculado = (10 - (suma % 10)) % 10;
        int verificadorReal = cedula.charAt(9) - '0';
        return verificadorCalculado == verificadorReal;
    }

    public static void validarCedula(String cedula) throws DatoInvalidoException {
        if (!esCedulaValida(cedula)) {
            throw new DatoInvalidoException("La cedula '" + cedula + "' no es valida.");
        }
    }

    /** Nombres y apellidos: letras, marcas diacríticas y separadores habituales, 2 a 50 caracteres. */
    public static void validarTexto(String valor, String campo) throws DatoInvalidoException {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo " + campo + " es obligatorio.");
        }
        String limpio = valor.trim();
        int longitud = limpio.codePointCount(0, limpio.length());
        if (longitud < 2 || longitud > 50) {
            throw new DatoInvalidoException("El campo " + campo + " debe tener entre 2 y 50 caracteres.");
        }
        if (!limpio.matches("[\\p{L}\\p{M}]+(?:(?: +|['\\u2019-])[\\p{L}\\p{M}]+)*")) {
            throw new DatoInvalidoException("El campo " + campo
                    + " solo puede contener letras, espacios, apostrofes y guiones.");
        }
    }

    /** Alergias opcionales: texto legible de hasta 250 caracteres, sin símbolos ni controles. */
    public static void validarAlergias(String alergias) throws DatoInvalidoException {
        if (alergias == null || alergias.isBlank()) {
            return;
        }
        String limpio = alergias.trim();
        int longitud = limpio.codePointCount(0, limpio.length());
        if (longitud > 250) {
            throw new DatoInvalidoException("El campo alergias no puede superar los 250 caracteres.");
        }
        if (!limpio.matches("[\\p{L}\\p{M}\\p{N} .,;:()/'\\u2019\"\\-+%]+")) {
            throw new DatoInvalidoException(
                    "El campo alergias contiene caracteres no permitidos.");
        }
    }

    /** Teléfono opcional; si se ingresa debe tener 10 dígitos y empezar con 0. */
    public static void validarTelefono(String telefono) throws DatoInvalidoException {
        if (telefono == null || telefono.isBlank()) {
            return;
        }
        if (!telefono.trim().matches("0\\d{9}")) {
            throw new DatoInvalidoException("El telefono debe tener 10 digitos y empezar con 0.");
        }
    }

    /** La fecha de nacimiento no puede ser futura ni de hace más de 120 años. */
    public static void validarFechaNacimiento(LocalDate fecha) throws DatoInvalidoException {
        if (fecha == null) {
            throw new DatoInvalidoException("La fecha de nacimiento es obligatoria.");
        }
        LocalDate hoy = LocalDate.now();
        if (fecha.isAfter(hoy)) {
            throw new DatoInvalidoException("La fecha de nacimiento no puede ser futura.");
        }
        if (fecha.isBefore(hoy.minusYears(120))) {
            throw new DatoInvalidoException("La fecha de nacimiento no es valida.");
        }
    }
}
