package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.SectorLink;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Melhor rota a pé entre setores do terminal (algoritmo de Dijkstra).
// Setores cheios "pesam" mais, então a rota desvia deles quando existe outro caminho.
public final class RoutePlanner {

    public record Route(List<Integer> sectorIds, int distanceM) {
    }

    private RoutePlanner() {
    }

    // Acima de 60% de lotação, cada 10 pontos percentuais deixam o trecho 20% mais "caro"
    static double crowdPenalty(double occupancy) {
        return Math.max(0, occupancy - 0.6) * 2;
    }

    public static Route plan(TerminalSnapshot terminal, int fromSectorId, Platform platform) {
        int target = platform.sectorId();
        Map<Integer, Double> cost = new HashMap<>();
        Map<Integer, Integer> meters = new HashMap<>();
        Map<Integer, Integer> previous = new HashMap<>();
        Set<Integer> done = new HashSet<>();
        cost.put(fromSectorId, 0.0);
        meters.put(fromSectorId, 0);

        while (true) {
            Integer current = null;
            for (Map.Entry<Integer, Double> e : cost.entrySet()) {
                if (!done.contains(e.getKey()) && (current == null || e.getValue() < cost.get(current))) {
                    current = e.getKey();
                }
            }
            if (current == null) {
                throw new IllegalStateException("Plataforma sem caminho a partir do setor " + fromSectorId);
            }
            if (current == target) {
                break;
            }
            done.add(current);
            for (SectorLink link : terminal.links()) {
                if (link.fromSectorId() != current || done.contains(link.toSectorId())) {
                    continue;
                }
                int next = link.toSectorId();
                double weighted = cost.get(current)
                        + link.distanceM() * (1 + crowdPenalty(terminal.sectorOccupancy(next)));
                if (weighted < cost.getOrDefault(next, Double.MAX_VALUE)) {
                    cost.put(next, weighted);
                    meters.put(next, meters.get(current) + link.distanceM());
                    previous.put(next, current);
                }
            }
        }

        List<Integer> path = new ArrayList<>();
        for (Integer s = target; s != null; s = previous.get(s)) {
            path.add(s);
        }
        Collections.reverse(path);
        return new Route(path, meters.get(target) + platform.distanceFromSectorM());
    }
}
