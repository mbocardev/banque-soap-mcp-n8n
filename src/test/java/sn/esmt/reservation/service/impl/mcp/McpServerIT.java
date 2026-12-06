package sn.esmt.reservation.service.impl.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import sn.esmt.reservation.IntegrationTest;
import sn.esmt.reservation.domain.Salle;
import sn.esmt.reservation.domain.enumeration.TypeSalle;
import sn.esmt.reservation.repository.SalleRepository;

@IntegrationTest
@Transactional
class McpServerIT {

    @Autowired
    private McpServer mcpServer;

    @Autowired
    private SalleRepository salleRepository;

    private Salle newSalle(String code) {
        return salleRepository.save(new Salle().code(code).nom("Salle test").capacite(10).type(TypeSalle.COURS).reservee(false));
    }

    @Test
    void reserverSalleCreatesReservationAndListsIt() {
        newSalle("MCP-1");

        var info = mcpServer.reserverSalle("mcp-1", "2030-01-15", "etudiant@esmt.sn");

        assertThat(info.salleCode()).isEqualTo("MCP-1");
        assertThat(mcpServer.getListReservations()).anyMatch(r -> r.id().equals(info.id()));
        assertThat(mcpServer.getListSalles()).anyMatch(s -> s.code().equals("MCP-1") && s.reservee());
    }

    @Test
    void reserverSalleRejectsDuplicateDayAndBadInput() {
        newSalle("MCP-2");
        mcpServer.reserverSalle("MCP-2", "2030-01-15", "a@esmt.sn");

        assertThatThrownBy(() -> mcpServer.reserverSalle("MCP-2", "2030-01-15", "b@esmt.sn")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> mcpServer.reserverSalle("MCP-2", "15/01/2030", "b@esmt.sn")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> mcpServer.reserverSalle("INCONNUE", "2030-01-16", "b@esmt.sn")).isInstanceOf(IllegalArgumentException.class);
    }
}
