package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.service.Directions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Planta com y para baixo: andando para a direita da planta (1, 0), descer é virar à direita
class DirectionsTest {

    private static final double[] EAST = {1, 0};

    @Test
    void keepsStraight() {
        assertEquals(Directions.STRAIGHT, Directions.turn(EAST, new double[]{10, 1}));
    }

    @Test
    void turnsRightWhenGoingDownThePlan() {
        assertEquals(Directions.RIGHT, Directions.turn(EAST, new double[]{30, 30}));
    }

    @Test
    void turnsLeftWhenGoingUpThePlan() {
        assertEquals(Directions.LEFT, Directions.turn(EAST, new double[]{0, -15}));
    }

    @Test
    void unknownHeadingStartsWithoutTurn() {
        assertEquals(Directions.START, Directions.turn(null, EAST));
    }
}
