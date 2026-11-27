package br.com.fiap.smartjourney.service;

// Transforma a direção de cada trecho da rota em instrução: siga em frente, vire à direita ou à esquerda.
// As coordenadas são as da planta (y cresce para baixo).
public final class Directions {

    public static final String START = "START";
    public static final String STRAIGHT = "STRAIGHT";
    public static final String LEFT = "LEFT";
    public static final String RIGHT = "RIGHT";

    // Menos que isso de mudança de direção conta como "siga em frente"
    static final double STRAIGHT_DEGREES = 20;

    private Directions() {
    }

    // heading: direção em que a pessoa está andando (null = ainda não sabemos, ex.: parada num setor)
    public static String turn(double[] heading, double[] next) {
        if (heading == null) {
            return START;
        }
        double cross = heading[0] * next[1] - heading[1] * next[0];
        double dot = heading[0] * next[0] + heading[1] * next[1];
        double degrees = Math.toDegrees(Math.atan2(cross, dot));
        if (Math.abs(degrees) < STRAIGHT_DEGREES) {
            return STRAIGHT;
        }
        // Com y para baixo, giro no sentido horário (cross > 0) é para a direita
        return degrees > 0 ? RIGHT : LEFT;
    }

    public static double[] vector(int fromX, int fromY, int toX, int toY) {
        return new double[]{toX - fromX, toY - fromY};
    }
}
