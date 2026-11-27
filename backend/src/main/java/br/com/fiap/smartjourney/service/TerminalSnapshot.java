package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Sector;
import br.com.fiap.smartjourney.model.SectorLink;
import br.com.fiap.smartjourney.model.Terminal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Foto do terminal num instante: planta + lotação medida pelos contadores.
// Carregada uma vez por requisição e usada pelos cálculos de risco e rota.
public record TerminalSnapshot(Terminal terminal, Map<Integer, Sector> sectors, Map<Integer, Platform> platforms,
                               List<SectorLink> links, Map<String, Integer> counts) {

    public static TerminalSnapshot of(Terminal terminal, List<Sector> sectors, List<Platform> platforms,
                                      List<SectorLink> links, Map<String, Integer> counts) {
        Map<Integer, Sector> s = new LinkedHashMap<>();
        sectors.forEach(x -> s.put(x.id(), x));
        Map<Integer, Platform> p = new LinkedHashMap<>();
        platforms.forEach(x -> p.put(x.id(), x));
        return new TerminalSnapshot(terminal, s, p, links, counts);
    }

    public Sector sector(int id) {
        return sectors.get(id);
    }

    public Platform platform(int id) {
        return platforms.get(id);
    }

    public Sector entrance() {
        return sectors.values().stream().filter(Sector::entrance).findFirst()
                .orElseThrow(() -> new IllegalStateException("Terminal sem entrada cadastrada"));
    }

    public int sectorPeople(int sectorId) {
        return counts.getOrDefault("S" + sectorId, 0);
    }

    public int platformPeople(int platformId) {
        return counts.getOrDefault("P" + platformId, 0);
    }

    public double sectorOccupancy(int sectorId) {
        return (double) sectorPeople(sectorId) / sector(sectorId).capacity();
    }

    public double platformOccupancy(int platformId) {
        return (double) platformPeople(platformId) / platform(platformId).capacity();
    }

    // Soma das últimas contagens de todos os contadores
    public int peopleInTerminal() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }
}
