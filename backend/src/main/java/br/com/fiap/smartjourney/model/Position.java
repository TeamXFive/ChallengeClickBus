package br.com.fiap.smartjourney.model;

// Onde o passageiro está: dentro do terminal (sectorId) ou fora (distanceToTerminalM)
public record Position(int ticketId, boolean inTerminal, Integer sectorId, Integer distanceToTerminalM, String source) {
}
