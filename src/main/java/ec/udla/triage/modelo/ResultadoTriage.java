package ec.udla.triage.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoTriage {
    private final NivelTriage nivel;
    private final List<String> motivos;

    public ResultadoTriage(NivelTriage nivel, List<String> motivos) {
        if (nivel == null) {
            throw new IllegalArgumentException("El nivel de triage es obligatorio.");
        }
        if (motivos == null || motivos.isEmpty()) {
            throw new IllegalArgumentException("Debe incluirse al menos un motivo.");
        }
        this.nivel = nivel;
        this.motivos = Collections.unmodifiableList(new ArrayList<>(motivos));
    }

    public NivelTriage getNivel() {
        return nivel;
    }

    public List<String> getMotivos() {
        return motivos;
    }
}
