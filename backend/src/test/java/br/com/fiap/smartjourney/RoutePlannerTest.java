package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Sector;
import br.com.fiap.smartjourney.model.SectorLink;
import br.com.fiap.smartjourney.model.Terminal;
import br.com.fiap.smartjourney.service.RoutePlanner;
import br.com.fiap.smartjourney.service.TerminalSnapshot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Terminal de teste: entrada (1) liga a dois corredores (2 e 3), que levam ao setor da plataforma (4).
// Pelo setor 2 são 100 m; pelo setor 3, 120 m.
class RoutePlannerTest {

    private static final Platform PLATFORM = new Platform(1, 12, 4, 40, 50, 0, 0);

    private TerminalSnapshot terminal(Map<String, Integer> counts) {
        List<Sector> sectors = List.of(
                new Sector(1, "A", "Entrada", 100, true, 0, 0, 0, 0),
                new Sector(2, "B", "Curto", 100, false, 0, 0, 0, 0),
                new Sector(3, "C", "Longo", 100, false, 0, 0, 0, 0),
                new Sector(4, "D", "Plataformas", 100, false, 0, 0, 0, 0));
        List<SectorLink> links = new ArrayList<>();
        both(links, 1, 2, 50);
        both(links, 2, 4, 50);
        both(links, 1, 3, 60);
        both(links, 3, 4, 60);
        return TerminalSnapshot.of(new Terminal(1, "Teste", "São Paulo", "SP", 0, 0, 100), sectors,
                List.of(PLATFORM), links, counts);
    }

    private void both(List<SectorLink> links, int a, int b, int meters) {
        links.add(new SectorLink(a, b, meters));
        links.add(new SectorLink(b, a, meters));
    }

    @Test
    void takesShortestPathWhenTerminalIsEmpty() {
        RoutePlanner.Route route = RoutePlanner.plan(terminal(Map.of()), 1, PLATFORM);
        assertEquals(List.of(1, 2, 4), route.sectorIds());
        assertEquals(140, route.distanceM()); // 100 m de corredor + 40 m até a plataforma
    }

    @Test
    void avoidsCrowdedSector() {
        // Setor B com 100% de lotação: o caminho por C fica mais "barato" mesmo sendo mais longo
        RoutePlanner.Route route = RoutePlanner.plan(terminal(Map.of("S2", 100)), 1, PLATFORM);
        assertEquals(List.of(1, 3, 4), route.sectorIds());
        assertEquals(160, route.distanceM());
    }

    @Test
    void passengerAlreadyInPlatformSector() {
        RoutePlanner.Route route = RoutePlanner.plan(terminal(Map.of()), 4, PLATFORM);
        assertEquals(List.of(4), route.sectorIds());
        assertEquals(40, route.distanceM());
    }
}
