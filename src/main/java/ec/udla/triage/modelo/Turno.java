package ec.udla.triage.modelo;

import java.time.Duration;
import java.time.LocalDateTime;

public class Turno {
    private final String id;
    private final Paciente paciente;
    private final SignosVitales signos;
    private final NivelTriage nivelInicial;
    private NivelTriage nivel;
    private final LocalDateTime horaIngreso;
    private final long ordenLlegada;
    private EstadoTurno estado;
    private LocalDateTime horaUltimoCambio;
    private LocalDateTime horaAtencion;
    private int ascensos;

    public Turno(String id, Paciente paciente, SignosVitales signos, NivelTriage nivel,
                 LocalDateTime horaIngreso, long ordenLlegada) {
        this.id = id;
        this.paciente = paciente;
        this.signos = signos;
        this.nivelInicial = nivel;
        this.nivel = nivel;
        this.horaIngreso = horaIngreso;
        this.horaUltimoCambio = horaIngreso;
        this.ordenLlegada = ordenLlegada;
        this.estado = EstadoTurno.EN_ESPERA;
    }

    public long minutosEspera(LocalDateTime ahora) {
        LocalDateTime fin = horaAtencion != null ? horaAtencion : ahora;
        return Duration.between(horaIngreso, fin).toMinutes();
    }

    public long minutosDesdeUltimoCambio(LocalDateTime ahora) {
        return Duration.between(horaUltimoCambio, ahora).toMinutes();
    }

    public void cambiarNivel(NivelTriage nuevo, LocalDateTime ahora) {
        this.nivel = nuevo;
        this.horaUltimoCambio = ahora;
    }

    public void registrarAscenso(LocalDateTime ahora) {
        this.nivel = nivel.subir();
        this.horaUltimoCambio = ahora;
        this.ascensos++;
    }

    public void marcarAtendido(LocalDateTime ahora) {
        this.estado = EstadoTurno.ATENDIDO;
        this.horaAtencion = ahora;
    }

    public String getId() { return id; }
    public Paciente getPaciente() { return paciente; }
    public SignosVitales getSignos() { return signos; }
    public NivelTriage getNivel() { return nivel; }
    public NivelTriage getNivelInicial() { return nivelInicial; }
    public LocalDateTime getHoraIngreso() { return horaIngreso; }
    public long getOrdenLlegada() { return ordenLlegada; }
    public EstadoTurno getEstado() { return estado; }
    public LocalDateTime getHoraAtencion() { return horaAtencion; }
    public int getAscensos() { return ascensos; }

    @Override
    public String toString() {
        return id + " " + paciente.getNombre() + " [" + nivel + "]";
    }
}
