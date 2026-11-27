package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Responses.PlatformView;
import br.com.fiap.smartjourney.dto.Responses.SectorView;
import br.com.fiap.smartjourney.dto.Responses.TerminalView;
import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Sector;
import br.com.fiap.smartjourney.repository.TerminalRepository;

import java.sql.SQLException;
import java.util.List;

public class TerminalService {

    // O MVP roda em um terminal piloto
    public static final int TERMINAL_ID = 1;

    private final TerminalRepository repository = new TerminalRepository();

    public TerminalSnapshot snapshot() throws SQLException {
        return TerminalSnapshot.of(repository.findTerminal(TERMINAL_ID), repository.findSectors(TERMINAL_ID),
                repository.findPlatforms(TERMINAL_ID), repository.findLinks(TERMINAL_ID), repository.findLatestCounts());
    }

    public TerminalView view() throws SQLException {
        TerminalSnapshot t = snapshot();
        List<SectorView> sectors = t.sectors().values().stream().map(s -> sectorView(t, s)).toList();
        return new TerminalView(t.terminal(), sectors, t.links(), platformViews(t));
    }

    static List<PlatformView> platformViews(TerminalSnapshot t) {
        return t.platforms().values().stream().map(p -> platformView(t, p)).toList();
    }

    private static SectorView sectorView(TerminalSnapshot t, Sector s) {
        return new SectorView(s.id(), s.code(), s.name(), s.entrance(), s.mapX(), s.mapY(),
                t.sectorPeople(s.id()), s.capacity(), (int) Math.round(t.sectorOccupancy(s.id()) * 100));
    }

    private static PlatformView platformView(TerminalSnapshot t, Platform p) {
        return new PlatformView(p.id(), p.number(), p.sectorId(), p.mapX(), p.mapY(),
                t.platformPeople(p.id()), p.capacity(), (int) Math.round(t.platformOccupancy(p.id()) * 100));
    }
}
