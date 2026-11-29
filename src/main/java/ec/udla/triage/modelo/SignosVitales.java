package ec.udla.triage.modelo;

public class SignosVitales {
    private final int frecuenciaCardiaca;
    private final int presionSistolica;
    private final double temperatura;
    private final int saturacionOxigeno;

    public SignosVitales(int frecuenciaCardiaca, int presionSistolica,
                         double temperatura, int saturacionOxigeno) {
        if (frecuenciaCardiaca < 0) {
            throw new IllegalArgumentException("La frecuencia cardiaca no puede ser negativa.");
        }
        if (presionSistolica < 0) {
            throw new IllegalArgumentException("La presion sistolica no puede ser negativa.");
        }
        if (Double.isNaN(temperatura) || Double.isInfinite(temperatura)) {
            throw new IllegalArgumentException("La temperatura debe ser un numero finito.");
        }
        if (saturacionOxigeno < 0 || saturacionOxigeno > 100) {
            throw new IllegalArgumentException("La saturacion de oxigeno debe estar entre 0 y 100.");
        }
        this.frecuenciaCardiaca = frecuenciaCardiaca;
        this.presionSistolica = presionSistolica;
        this.temperatura = temperatura;
        this.saturacionOxigeno = saturacionOxigeno;
    }

    public int getFrecuenciaCardiaca() {
        return frecuenciaCardiaca;
    }

    public int getPresionSistolica() {
        return presionSistolica;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public int getSaturacionOxigeno() {
        return saturacionOxigeno;
    }
}
