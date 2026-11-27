package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.service.BoardingRisk;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardingRiskTest {

    @Test
    void noSlackIsFiftyPercent() {
        assertEquals(50, BoardingRisk.score(10, 10));
    }

    @Test
    void threeMinutesShortIsHighRisk() {
        int score = BoardingRisk.score(14, 17);
        assertTrue(score >= 75 && score <= 80, "score " + score);
        assertEquals("HIGH", BoardingRisk.level(score));
    }

    @Test
    void plentyOfTimeIsLowRisk() {
        int score = BoardingRisk.score(30, 5);
        assertTrue(score < 5, "score " + score);
        assertEquals("LOW", BoardingRisk.level(score));
    }

    @Test
    void departedBusIsFullRisk() {
        assertEquals(100, BoardingRisk.score(0, 1));
        assertEquals(100, BoardingRisk.score(-2, 1));
    }

    @Test
    void levelBoundaries() {
        assertEquals("LOW", BoardingRisk.level(39));
        assertEquals("MEDIUM", BoardingRisk.level(40));
        assertEquals("MEDIUM", BoardingRisk.level(69));
        assertEquals("HIGH", BoardingRisk.level(70));
    }

    @Test
    void queueStartsAboveSixtyPercent() {
        assertEquals(0, BoardingRisk.queueMinutes(0.6));
        assertEquals(3.0, BoardingRisk.queueMinutes(0.8), 0.001);
        assertEquals(6.0, BoardingRisk.queueMinutes(1.0), 0.001);
    }

    @Test
    void walkingSpeedIsSeventyFiveMetersPerMinute() {
        assertEquals(2.0, BoardingRisk.walkMinutes(150), 0.001);
    }
}
