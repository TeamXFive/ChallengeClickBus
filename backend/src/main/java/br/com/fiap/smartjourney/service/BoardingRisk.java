package br.com.fiap.smartjourney.service;

// Regras do Boarding Risk: o risco de o passageiro perder o embarque.
// Classe pura (sem banco), fácil de testar e de explicar.
public final class BoardingRisk {

    public static final double WALK_METERS_PER_MINUTE = 75;
    public static final double BOARDING_MINUTES = 2;
    // Abaixo de 60% de lotação a plataforma não forma fila
    public static final double QUEUE_START = 0.6;

    private BoardingRisk() {
    }

    public static double walkMinutes(int meters) {
        return meters / WALK_METERS_PER_MINUTE;
    }

    // Cada 10 pontos percentuais acima de 60% somam 1,5 min de fila
    public static double queueMinutes(double occupancy) {
        return occupancy <= QUEUE_START ? 0 : (occupancy - QUEUE_START) * 15;
    }

    // folga = tempo que falta − tempo que o passageiro ainda precisa.
    // Curva logística: folga 0 → 50%; 3 min de folga a menos → ~77%; 5 min a mais → ~12%.
    public static int score(double minutesLeft, double minutesNeeded) {
        if (minutesLeft <= 0) {
            return 100;
        }
        double slack = minutesLeft - minutesNeeded;
        return (int) Math.round(100 / (1 + Math.exp(slack / 2.5)));
    }

    public static String level(int score) {
        if (score >= 70) return "HIGH";
        if (score >= 40) return "MEDIUM";
        return "LOW";
    }
}
