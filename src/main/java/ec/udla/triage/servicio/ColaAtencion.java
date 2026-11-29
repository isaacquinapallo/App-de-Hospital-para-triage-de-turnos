package ec.udla.triage.servicio;

import ec.udla.triage.excepciones.ColaVaciaException;
import ec.udla.triage.excepciones.DatoInvalidoException;
import ec.udla.triage.excepciones.RecursoNoEncontradoException;
import ec.udla.triage.modelo.NivelTriage;
import ec.udla.triage.modelo.Paciente;
import ec.udla.triage.modelo.SignosVitales;
import ec.udla.triage.modelo.Turno;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class ColaAtencion {
    public static final Comparator<Turno> COMPARADOR =
            Comparator.comparingInt((Turno t) -> t.getNivel().getCodigo())
                      .thenComparingLong(Turno::getOrdenLlegada);

    public static final NivelTriage TOPE_ENVEJECIMIENTO = NivelTriage.EMERGENCIA;

    private PriorityQueue<Turno> cola = new PriorityQueue<>(COMPARADOR);
    private final Map<String, Turno> enEsperaPorId = new HashMap<>();
    private final Map<String, Turno> enEsperaPorCedula = new HashMap<>();
    private final List<Turno> atendidos = new ArrayList<>();
    private long contadorLlegada = 0;
    private final Reloj reloj;

    public ColaAtencion(Reloj reloj) {
        this.reloj = reloj;
    }

    public Turno encolar(Paciente paciente, SignosVitales signos, NivelTriage nivel)
            throws DatoInvalidoException {
        if (paciente == null || signos == null || nivel == null) {
            throw new DatoInvalidoException("Paciente, signos vitales y nivel son obligatorios para generar un turno.");
        }
        Turno existente = enEsperaPorCedula.get(paciente.getCedula());
        if (existente != null) {
            throw new DatoInvalidoException("El paciente " + paciente.getNombre()
                    + " ya tiene el turno " + existente.getId() + " en espera. Use 'Reclasificar' si su estado cambió.");
        }
        contadorLlegada++;
        String id = String.format("T-%03d", contadorLlegada);
        Turno t = new Turno(id, paciente, signos, nivel, reloj.ahora(), contadorLlegada);
        cola.offer(t);
        enEsperaPorId.put(id, t);
        enEsperaPorCedula.put(paciente.getCedula(), t);
        return t;
    }

    public Turno verSiguiente() throws ColaVaciaException {
        Turno t = cola.peek();
        if (t == null) throw new ColaVaciaException();
        return t;
    }

    public Turno atenderSiguiente() throws ColaVaciaException {
        Turno t = cola.poll();
        if (t == null) throw new ColaVaciaException();
        enEsperaPorId.remove(t.getId());
        enEsperaPorCedula.remove(t.getPaciente().getCedula());
        t.marcarAtendido(reloj.ahora());
        atendidos.add(t);
        return t;
    }

    public Turno reclasificar(String idTurno, NivelTriage nuevoNivel)
            throws RecursoNoEncontradoException, DatoInvalidoException {
        if (nuevoNivel == null) throw new DatoInvalidoException("Debe seleccionar el nuevo nivel de triage.");
        Turno t = enEsperaPorId.get(idTurno);
        if (t == null) {
            throw new RecursoNoEncontradoException("No existe un turno en espera con id " + idTurno + ".");
        }
        if (t.getNivel() == nuevoNivel) {
            throw new DatoInvalidoException("El turno " + idTurno + " ya tiene el nivel " + nuevoNivel + ".");
        }
        cola.remove(t);
        t.cambiarNivel(nuevoNivel, reloj.ahora());
        cola.offer(t);
        return t;
    }

    public List<Turno> aplicarEnvejecimiento(int umbralMinutos) throws DatoInvalidoException {
        if (umbralMinutos <= 0) {
            throw new DatoInvalidoException("El umbral de envejecimiento debe ser mayor a 0 minutos.");
        }
        LocalDateTime ahora = reloj.ahora();
        List<Turno> todos = new ArrayList<>(cola);
        List<Turno> ascendidos = new ArrayList<>();
        for (Turno t : todos) {
            boolean puedeSubir = t.getNivel().getCodigo() > TOPE_ENVEJECIMIENTO.getCodigo();
            if (puedeSubir && t.minutosDesdeUltimoCambio(ahora) >= umbralMinutos) {
                t.registrarAscenso(ahora);
                ascendidos.add(t);
            }
        }
        if (!ascendidos.isEmpty()) {
            PriorityQueue<Turno> nueva = new PriorityQueue<>(Math.max(1, todos.size()), COMPARADOR);
            nueva.addAll(todos);
            cola = nueva;
        }
        return ascendidos;
    }

    public List<Turno> listarEnOrden() {
        List<Turno> lista = new ArrayList<>(cola);
        lista.sort(COMPARADOR);
        return lista;
    }

    public Map<NivelTriage, Integer> conteoPorNivel() {
        Map<NivelTriage, Integer> conteo = new EnumMap<>(NivelTriage.class);
        for (NivelTriage n : NivelTriage.values()) conteo.put(n, 0);
        for (Turno t : cola) conteo.merge(t.getNivel(), 1, Integer::sum);
        return conteo;
    }

    public double promedioEsperaAtendidos() {
        if (atendidos.isEmpty()) return 0;
        long suma = 0;
        for (Turno t : atendidos) suma += t.minutosEspera(t.getHoraAtencion());
        return (double) suma / atendidos.size();
    }

    public boolean tieneTurnoEnEspera(String cedula) {
        return enEsperaPorCedula.containsKey(cedula);
    }

    public Turno buscarEnEspera(String idTurno) throws RecursoNoEncontradoException {
        Turno t = enEsperaPorId.get(idTurno);
        if (t == null) throw new RecursoNoEncontradoException("No existe un turno en espera con id " + idTurno + ".");
        return t;
    }

    public List<Turno> getAtendidos() { return Collections.unmodifiableList(atendidos); }
    public int tamanio() { return cola.size(); }
    public boolean estaVacia() { return cola.isEmpty(); }
    public Reloj getReloj() { return reloj; }
}
