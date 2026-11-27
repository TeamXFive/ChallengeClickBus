package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.service.Locator;
import br.com.fiap.smartjourney.service.TerminalService;
import br.com.fiap.smartjourney.service.TerminalSnapshot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Usa a planta do Terminal Tietê da carga inicial
class LocatorTest {

    private static TerminalSnapshot terminal;

    @BeforeAll
    static void load() throws Exception {
        Database.init("locator");
        terminal = new TerminalService().snapshot();
    }

    @Test
    void sixHundredMetersSouthOfTheMetroAccessIsOutside() {
        Position p = Locator.locate(terminal, 1, -23.522355, -46.625400);
        assertFalse(p.inTerminal());
        assertEquals(600, p.distanceToTerminalM(), 2);
    }

    @Test
    void insideTheTerminalPicksTheNearestSector() {
        Position hall = Locator.locate(terminal, 1, -23.516480, -46.625410);
        assertTrue(hall.inTerminal());
        assertEquals("B", terminal.sector(hall.sectorId()).code());

        Position west = Locator.locate(terminal, 1, -23.516300, -46.626400);
        assertEquals("D", terminal.sector(west.sectorId()).code());
    }
}
