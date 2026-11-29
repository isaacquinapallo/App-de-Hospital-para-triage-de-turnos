package ec.udla.triage.servicio;

import java.time.LocalDateTime;

public class Reloj {
    private final LocalDateTime base;
    private long minutosSimulados;

    public Reloj() {
        this(null);
    }

    public Reloj(LocalDateTime base) {
        this.base = base;
    }

    public LocalDateTime ahora() {
        LocalDateTime t = base != null ? base : LocalDateTime.now();
        return t.plusMinutes(minutosSimulados);
    }

    public void avanzar(long minutos) {
        if (minutos < 0) throw new IllegalArgumentException("No se puede retroceder el reloj.");
        minutosSimulados += minutos;
    }

    public long getMinutosSimulados() {
        return minutosSimulados;
    }
}
