package ec.udla.triage.servicio;

import ec.udla.triage.modelo.NivelTriage;
import ec.udla.triage.modelo.ResultadoTriage;
import ec.udla.triage.modelo.SignosVitales;

import java.util.ArrayList;
import java.util.List;

public class ClasificadorTriage {
    public ResultadoTriage clasificar(SignosVitales signos) {
        if (signos == null) {
            throw new IllegalArgumentException("Los signos vitales son obligatorios.");
        }

        int fc = signos.getFrecuenciaCardiaca();
        int pas = signos.getPresionSistolica();
        double temperatura = signos.getTemperatura();
        int spo2 = signos.getSaturacionOxigeno();
        Acumulador resultado = new Acumulador();

        if (spo2 < 85) resultado.agregar(NivelTriage.RESUCITACION, "Hipoxemia critica (SpO2 < 85%).");
        if (fc < 40) resultado.agregar(NivelTriage.RESUCITACION, "Bradicardia critica (FC < 40 lpm).");
        if (pas < 70) resultado.agregar(NivelTriage.RESUCITACION, "Hipotension severa o shock (PAS < 70 mmHg).");
        if (fc > 180) resultado.agregar(NivelTriage.RESUCITACION, "Taquicardia extrema (FC > 180 lpm).");

        if (spo2 >= 85 && spo2 < 90) resultado.agregar(NivelTriage.EMERGENCIA, "Hipoxemia moderada-grave (SpO2 de 85% a menos de 90%).");
        if (pas >= 70 && pas < 90) resultado.agregar(NivelTriage.EMERGENCIA, "Hipotension (PAS de 70 a menos de 90 mmHg).");
        if (fc > 130 && fc <= 180) resultado.agregar(NivelTriage.EMERGENCIA, "Taquicardia marcada (FC > 130 y <= 180 lpm).");
        if (temperatura >= 40.0) resultado.agregar(NivelTriage.EMERGENCIA, "Hiperpirexia (temperatura >= 40.0 C).");

        if (spo2 >= 90 && spo2 < 94) resultado.agregar(NivelTriage.URGENCIA, "Saturacion limítrofe baja (SpO2 de 90% a menos de 94%).");
        if (fc > 100 && fc <= 130) resultado.agregar(NivelTriage.URGENCIA, "Taquicardia leve-moderada (FC > 100 y <= 130 lpm).");
        if (fc >= 40 && fc < 50) resultado.agregar(NivelTriage.URGENCIA, "Bradicardia (FC de 40 a menos de 50 lpm).");
        if (pas >= 160) resultado.agregar(NivelTriage.URGENCIA, "Presion sistolica elevada (PAS >= 160 mmHg).");
        if (temperatura >= 38.5 && temperatura < 40.0) resultado.agregar(NivelTriage.URGENCIA, "Fiebre alta (temperatura de 38.5 a menos de 40.0 C).");

        if (temperatura >= 37.5 && temperatura < 38.5) resultado.agregar(NivelTriage.MENOR, "Febricula o estado febril leve (temperatura de 37.5 a menos de 38.5 C).");
        if (pas >= 140 && pas < 160) resultado.agregar(NivelTriage.MENOR, "Presion sistolica elevada (PAS de 140 a menos de 160 mmHg).");
        if (fc >= 50 && fc < 60) resultado.agregar(NivelTriage.MENOR, "Frecuencia cardiaca baja leve (FC de 50 a menos de 60 lpm).");

        return new ResultadoTriage(resultado.nivel, resultado.motivos);
    }

    private static class Acumulador {
        private NivelTriage nivel = NivelTriage.NO_URGENTE;
        private final List<String> motivos = new ArrayList<>();

        private Acumulador() {
            motivos.add("Signos vitales dentro de parametros basales.");
        }

        private void agregar(NivelTriage nivelRegla, String motivo) {
            if (nivelRegla.getCodigo() < nivel.getCodigo()) {
                nivel = nivelRegla;
                motivos.clear();
                motivos.add(motivo);
            } else if (nivelRegla == nivel) {
                motivos.add(motivo);
            }
        }
    }
}
