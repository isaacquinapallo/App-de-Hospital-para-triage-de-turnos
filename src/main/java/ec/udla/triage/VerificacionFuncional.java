package ec.udla.triage;

import ec.udla.triage.excepciones.ColaVaciaException;
import ec.udla.triage.excepciones.DatoInvalidoException;
import ec.udla.triage.excepciones.RecursoNoEncontradoException;
import ec.udla.triage.modelo.NivelTriage;
import ec.udla.triage.modelo.Paciente;
import ec.udla.triage.modelo.ResultadoTriage;
import ec.udla.triage.modelo.SignosVitales;
import ec.udla.triage.modelo.Turno;
import ec.udla.triage.servicio.ClasificadorTriage;
import ec.udla.triage.servicio.ColaAtencion;
import ec.udla.triage.servicio.GestorPacientes;
import ec.udla.triage.servicio.Reloj;
import ec.udla.triage.servicio.SistemaTriage;
import ec.udla.triage.util.Validador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Ejecuta los casos del registro de verificación funcional (VF01 a VF12)
 * e imprime el resultado obtenido de cada uno.
 * Ejecutar: clase ec.udla.triage.VerificacionFuncional
 */
public class VerificacionFuncional {
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 11, 30, 8, 0);
    private static int total = 0;
    private static int cumplen = 0;

    public static void main(String[] args) throws Exception {
        ClasificadorTriage c = new ClasificadorTriage();

        ResultadoTriage r1 = c.clasificar(new SignosVitales(76, 115, 36.6, 99));
        caso("VF01", "Clasificar signos normales", "FC 76, PAS 115, T 36.6, SpO2 99",
                "Nivel 5", "Nivel " + r1.getNivel().getCodigo(), r1.getNivel() == NivelTriage.NO_URGENTE);

        ResultadoTriage r2 = c.clasificar(new SignosVitales(136, 95, 37.8, 82));
        caso("VF02", "Clasificar paciente critico", "FC 136, PAS 95, T 37.8, SpO2 82",
                "Nivel 1 por hipoxemia critica", "Nivel " + r2.getNivel().getCodigo() + ": " + String.join(" ", r2.getMotivos()),
                r2.getNivel() == NivelTriage.RESUCITACION);

        NivelTriage a = c.clasificar(new SignosVitales(78, 118, 36.6, 94)).getNivel();
        NivelTriage b = c.clasificar(new SignosVitales(78, 118, 36.6, 93)).getNivel();
        caso("VF03", "Limite de umbral SpO2", "SpO2 94 y SpO2 93 (resto normal)",
                "94: Nivel 5; 93: Nivel 3", "94: Nivel " + a.getCodigo() + "; 93: Nivel " + b.getCodigo(),
                a == NivelTriage.NO_URGENTE && b == NivelTriage.URGENCIA);

        NivelTriage f1 = c.clasificar(new SignosVitales(180, 118, 36.6, 98)).getNivel();
        NivelTriage f2 = c.clasificar(new SignosVitales(181, 118, 36.6, 98)).getNivel();
        caso("VF04", "Limite de umbral FC", "FC 180 y FC 181 (resto normal)",
                "180: Nivel 2; 181: Nivel 1", "180: Nivel " + f1.getCodigo() + "; 181: Nivel " + f2.getCodigo(),
                f1 == NivelTriage.EMERGENCIA && f2 == NivelTriage.RESUCITACION);

        GestorPacientes g = new GestorPacientes();
        String e5 = excepcion(() -> registrar(g, "1722601811", "Carlos", "Prueba"));
        caso("VF05", "Validar cedula (modulo 10)", "Cedula 1722601811",
                "Rechazo: cedula no valida", e5, e5.startsWith("DatoInvalidoException"));

        String e6 = excepcion(() -> g.buscar("1708190937"));
        caso("VF06", "Buscar paciente por cedula (HashMap)", "Cedula 1708190937 no registrada",
                "RecursoNoEncontradoException", e6, e6.startsWith("RecursoNoEncontradoException"));

        SistemaTriage s7 = new SistemaTriage(new ColaAtencion(new Reloj(BASE)));
        GestorPacientes g7 = new GestorPacientes();
        s7.registrarTurno(registrar(g7, "1722601810", "Ana", "Leve"), new SignosVitales(78, 118, 36.6, 98));
        s7.registrarTurno(registrar(g7, "1729083012", "Beto", "Urgente"), new SignosVitales(115, 118, 36.6, 98));
        s7.registrarTurno(registrar(g7, "1736131861", "Carla", "Urgente"), new SignosVitales(78, 165, 36.6, 98));
        s7.registrarTurno(registrar(g7, "1709139099", "Diego", "Critico"), new SignosVitales(78, 118, 36.6, 80));
        List<String> orden = new ArrayList<>();
        while (!s7.getColaAtencion().estaVacia()) {
            orden.add(s7.getColaAtencion().atenderSiguiente().getPaciente().getNombre());
        }
        String o7 = String.join(", ", orden);
        caso("VF07", "Atender por prioridad (PriorityQueue)", "Llegan: Ana(5), Beto(3), Carla(3), Diego(1)",
                "Diego, Beto, Carla, Ana", o7, o7.equals("Diego, Beto, Carla, Ana"));

        String e8 = excepcion(() -> s7.getColaAtencion().atenderSiguiente());
        caso("VF08", "Atender con la cola vacia", "Cola sin turnos",
                "ColaVaciaException", e8, e8.startsWith("ColaVaciaException"));

        SistemaTriage s9 = new SistemaTriage(new ColaAtencion(new Reloj(BASE)));
        Paciente p9 = registrar(new GestorPacientes(), "1722601810", "Ana", "Leve");
        s9.registrarTurno(p9, normales());
        String e9 = excepcion(() -> s9.registrarTurno(p9, normales()));
        caso("VF09", "Evitar turno duplicado", "Mismo paciente con turno en espera",
                "Rechazo: ya tiene un turno en espera", e9, e9.startsWith("DatoInvalidoException"));

        Reloj reloj10 = new Reloj(BASE);
        SistemaTriage s10 = new SistemaTriage(new ColaAtencion(reloj10));
        GestorPacientes g10 = new GestorPacientes();
        s10.registrarTurno(registrar(g10, "1722601810", "Ana", "Uno"), new SignosVitales(115, 118, 36.6, 98));
        Turno leve = s10.registrarTurno(registrar(g10, "1729083012", "Beto", "Dos"), normales());
        s10.getColaAtencion().reclasificar(leve.getId(), NivelTriage.EMERGENCIA);
        Turno sig = s10.getColaAtencion().verSiguiente();
        caso("VF10", "Reclasificar turno en espera", "T-002 (nivel 5) pasa a nivel 2",
                "T-002 queda primero", sig.getId() + " queda primero (nivel " + sig.getNivel().getCodigo() + ")",
                sig.getId().equals(leve.getId()));

        Reloj reloj11 = new Reloj(BASE);
        SistemaTriage s11 = new SistemaTriage(new ColaAtencion(reloj11));
        Turno t11 = s11.registrarTurno(registrar(new GestorPacientes(), "1722601810", "Ana", "Leve"), normales());
        reloj11.avanzar(29);
        int x = s11.getColaAtencion().aplicarEnvejecimiento(30).size();
        reloj11.avanzar(1);
        int y = s11.getColaAtencion().aplicarEnvejecimiento(30).size();
        caso("VF11", "Envejecimiento (umbral 30 min)", "Turno nivel 5 a los 29 y 30 min",
                "29 min: no sube; 30 min: sube a nivel 4",
                "29 min: " + (x == 0 ? "no sube" : "sube") + "; 30 min: " + (y == 1 ? "sube a nivel " + t11.getNivel().getCodigo() : "no sube"),
                x == 0 && y == 1 && t11.getNivel() == NivelTriage.MENOR);

        Reloj reloj12 = new Reloj(BASE);
        SistemaTriage s12 = new SistemaTriage(new ColaAtencion(reloj12));
        Turno t12 = s12.registrarTurno(registrar(new GestorPacientes(), "1722601810", "Ana", "Leve"), normales());
        for (int i = 0; i < 6; i++) {
            reloj12.avanzar(30);
            s12.getColaAtencion().aplicarEnvejecimiento(30);
        }
        caso("VF12", "Tope del envejecimiento", "Nivel 5 esperando 180 min",
                "Nivel 2 con 3 ascensos (no llega a 1)",
                "Nivel " + t12.getNivel().getCodigo() + " con " + t12.getAscensos() + " ascensos",
                t12.getNivel() == NivelTriage.EMERGENCIA && t12.getAscensos() == 3);

        String e13 = excepcion(() -> Validador.validarTexto("José García-López", "nombre"));
        caso("VF13", "Aceptar nombres legítimos", "Tildes y guion",
                "Nombre válido", e13, e13.equals("No se lanzo excepcion"));

        String e14 = excepcion(() -> Validador.validarTexto("Ana<script>", "nombre"));
        caso("VF14", "Rechazar caracteres en nombres", "Nombre con etiquetas y símbolos",
                "DatoInvalidoException", e14, e14.startsWith("DatoInvalidoException"));

        String e15 = excepcion(() -> Validador.validarAlergias("Penicilina, mariscos; reacción: urticaria."));
        caso("VF15", "Aceptar descripción de alergias", "Texto clínico con puntuación",
                "Texto válido", e15, e15.equals("No se lanzo excepcion"));

        String e16 = excepcion(() -> Validador.validarAlergias("Polen\u0000y polvo"));
        caso("VF16", "Rechazar controles en alergias", "Descripción con carácter de control",
                "DatoInvalidoException", e16, e16.startsWith("DatoInvalidoException"));

        GestorPacientes g17 = new GestorPacientes();
        String e17 = excepcion(() -> g17.registrar("1722601810", "Ana", "Prueba",
                LocalDate.of(1990, 1, 15), Paciente.Sexo.FEMENINO, "", "Polen\u0000y polvo"));
        caso("VF17", "No registrar datos inválidos", "Alergia con carácter de control",
                "Rechazo sin crear paciente", e17 + "; pacientes: " + g17.cantidad(),
                e17.startsWith("DatoInvalidoException") && g17.cantidad() == 0);

        System.out.println();
        System.out.println("Resumen: " + cumplen + " de " + total + " casos cumplen.");
    }

    private static Paciente registrar(GestorPacientes g, String cedula, String nombre, String apellido)
            throws DatoInvalidoException {
        return g.registrar(cedula, nombre, apellido, LocalDate.of(1990, 1, 15),
                Paciente.Sexo.FEMENINO, "", "");
    }

    private static SignosVitales normales() {
        return new SignosVitales(78, 118, 36.6, 98);
    }

    private interface Accion {
        void ejecutar() throws Exception;
    }

    private static String excepcion(Accion a) {
        try {
            a.ejecutar();
            return "No se lanzo excepcion";
        } catch (DatoInvalidoException | RecursoNoEncontradoException | ColaVaciaException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        } catch (Exception e) {
            return "Excepcion inesperada: " + e;
        }
    }

    private static void caso(String id, String funcionalidad, String entrada, String esperado,
                             String obtenido, boolean ok) {
        total++;
        if (ok) {
            cumplen++;
        }
        System.out.println(id + " | " + funcionalidad + " | " + entrada + " | " + esperado + " | "
                + obtenido + " | " + (ok ? "Sí" : "No"));
    }
}
