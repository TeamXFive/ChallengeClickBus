package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.GateResult;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.repository.PositionRepository;
import br.com.fiap.smartjourney.service.IotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Usa o banco H2 com a carga inicial: a passagem CB-26-0001 (Ana) embarca na plataforma 12
class IotServiceTest {

    private final IotService service = new IotService();

    @BeforeEach
    void resetDatabase() {
        Database.init("test");
    }

    private GateResult gate(String sensor, String ticket) throws Exception {
        Requests.GateEvent req = new Requests.GateEvent();
        req.sensorCode = sensor;
        req.ticketCode = ticket;
        return service.gateEvent(req);
    }

    @Test
    void entryGatePutsPassengerInsideTheTerminal() throws Exception {
        GateResult result = gate("GATE-A-01", "CB-26-0001");
        assertTrue(result.ok());
        assertTrue(result.line2().startsWith("Plat 12"));
        Position position = new PositionRepository().findByTicket(1);
        assertTrue(position.inTerminal());
        assertEquals("GATE", position.source());
    }

    @Test
    void boardingGateConfirmsOnlyOnce() throws Exception {
        assertTrue(gate("BRD-P12-01", "CB-26-0001").ok());
        GateResult again = gate("BRD-P12-01", "CB-26-0001");
        assertFalse(again.ok());
        assertEquals("ALREADY_USED", again.event());
    }

    @Test
    void boardingGateRefusesWrongPlatform() throws Exception {
        GateResult result = gate("BRD-P31-01", "CB-26-0001");
        assertFalse(result.ok());
        assertEquals("WRONG_PLATFORM", result.event());
        assertEquals("Va para a 12", result.line2());
    }

    @Test
    void unknownTicketIsRefused() throws Exception {
        assertEquals("NOT_FOUND", gate("GATE-A-01", "CB-00-9999").event());
    }

    @Test
    void counterRejectsNegativeCount() {
        Requests.FlowReading req = new Requests.FlowReading();
        req.sensorCode = "CNT-P12-01";
        req.peopleCount = -1;
        ApiException e = assertThrows(ApiException.class, () -> service.flowReading(req));
        assertEquals(400, e.getStatus());
    }

    @Test
    void counterUpdatesOccupancy() throws Exception {
        Requests.FlowReading req = new Requests.FlowReading();
        req.sensorCode = "CNT-P12-01";
        req.peopleCount = 25;
        assertEquals(50, service.flowReading(req).occupancyPct());
    }
}
