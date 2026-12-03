package vn.rikkei.helpdesk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vn.rikkei.helpdesk.ticket.Ticket;
import vn.rikkei.helpdesk.ticket.TicketRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Real HTTP/controller/service/database integration; no outer test transaction.
 * A separate database protects TuKiemTraTest's seed data. Each case starts empty.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ticket-feature-tests;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "llm.base-url=http://127.0.0.1:1", "llm.api-key="
})
@AutoConfigureMockMvc
class TicketFeatureTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 12, 0);
    @Autowired MockMvc mvc;
    @Autowired TicketRepository tickets;
    @Autowired ObjectMapper json;

    @BeforeEach
    void startEmpty() { tickets.deleteAllInBatch(); }

    @AfterEach
    void cleanUp() { tickets.deleteAllInBatch(); }

    private Ticket ticket(String priority, String status, LocalDateTime createdAt) {
        Ticket t = new Ticket();
        t.setCustomerEmail("customer@example.com");
        t.setSubject("Ticket " + priority + " " + status);
        t.setBody("Integration test");
        t.setPriority(priority);
        t.setStatus(status);
        t.setCreatedAt(createdAt);
        t.setAssignee("old@example.com");
        return tickets.saveAndFlush(t);
    }

    private JsonNode read(String path) throws Exception {
        return json.readTree(mvc.perform(get(path)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private JsonNode breaches() throws Exception {
        // Freeze only the request thread; timestamps are constructed before this scope.
        try (MockedStatic<LocalDateTime> time = Mockito.mockStatic(
                LocalDateTime.class, Mockito.CALLS_REAL_METHODS)) {
            time.when(LocalDateTime::now).thenReturn(NOW);
            return read("/api/tickets/sla-breaches");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"OPEN", "IN_PROGRESS"})
    void assignNormalizesEmailAndCommitsToDatabase(String initialStatus) throws Exception {
        Ticket t = ticket("HIGH", initialStatus, NOW);
        mvc.perform(post("/api/tickets/{id}/assign", t.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignee\":\"New.Agent@EXAMPLE.COM\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(t.getId()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.assignee").value("new.agent@example.com"));
        // Repository calls use fresh transactions, so this cannot pass via an unflushed entity.
        Ticket saved = tickets.findById(t.getId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo("IN_PROGRESS");
        assertThat(saved.getAssignee()).isEqualTo("new.agent@example.com");
        assertThat(saved.getPriority()).isEqualTo("HIGH");
        assertThat(saved.getCreatedAt()).isEqualTo(NOW);
        assertThat(tickets.count()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"assignee\":null}", "{\"assignee\":\"\"}",
            "{\"assignee\":\"   \"}", "{\"assignee\":\"invalid\"}",
            "{\"assignee\":\"a@@example.com\"}", "{\"assignee\":\"a b@example.com\"}"})
    void invalidAssigneeReturnsValidationAndDoesNotMutate(String body) throws Exception {
        Ticket t = ticket("LOW", "OPEN", NOW);
        mvc.perform(post("/api/tickets/{id}/assign", t.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
        Ticket saved = tickets.findById(t.getId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo("OPEN");
        assertThat(saved.getAssignee()).isEqualTo("old@example.com");
    }

    @Test
    void assignMissingTicketReturnsNotFound() throws Exception {
        mvc.perform(post("/api/tickets/{id}/assign", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignee\":\"agent@example.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
        assertThat(tickets.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"RESOLVED", "CLOSED"})
    void assignFinishedTicketReturnsConflictAndPreservesData(String state) throws Exception {
        Ticket t = ticket("MEDIUM", state, NOW);
        t.setResolvedAt(NOW.minusHours(1));
        tickets.saveAndFlush(t);
        mvc.perform(post("/api/tickets/{id}/assign", t.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"assignee\":\"agent@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATE"));
        Ticket saved = tickets.findById(t.getId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(state);
        assertThat(saved.getAssignee()).isEqualTo("old@example.com");
        assertThat(saved.getResolvedAt()).isEqualTo(NOW.minusHours(1));
    }

    @ParameterizedTest
    @CsvSource({"URGENT,4", "HIGH,24", "MEDIUM,72", "LOW,168"})
    void slaThresholdAndFlooringForEveryPriority(String priority, int sla) throws Exception {
        ticket(priority, "OPEN", NOW.minusHours(sla).plusSeconds(1));
        ticket(priority, "OPEN", NOW.minusHours(sla));
        ticket(priority, "IN_PROGRESS", NOW.minusHours(sla).minusMinutes(59).minusSeconds(59));
        Ticket late = ticket(priority, "OPEN", NOW.minusHours(sla + 1));
        Ticket fractional = ticket(priority, "IN_PROGRESS", NOW.minusHours(sla + 1).minusMinutes(30));
        JsonNode rows = breaches();
        assertThat(rows.size()).isEqualTo(2);
        assertThat(rows.get(0).get("id").asLong()).isEqualTo(late.getId());
        assertThat(rows.get(1).get("id").asLong()).isEqualTo(fractional.getId());
        for (JsonNode row : rows) {
            assertThat(row.size()).isEqualTo(7);
            assertThat(row.get("priority").asText()).isEqualTo(priority);
            assertThat(row.get("hoursOpen").asLong()).isEqualTo(sla + 1);
            assertThat(row.get("slaHours").asInt()).isEqualTo(sla);
        }
        assertThat(rows.get(0).get("subject").asText()).isEqualTo(late.getSubject());
        assertThat(rows.get(0).get("status").asText()).isEqualTo("OPEN");
        assertThat(LocalDateTime.parse(rows.get(0).get("createdAt").asText()))
                .isEqualTo(late.getCreatedAt());
        assertThat(rows.get(1).get("status").asText()).isEqualTo("IN_PROGRESS");
    }

    @Test
    void slaSortsByExcessHoursThenAscendingId() throws Exception {
        Ticket firstTie = ticket("URGENT", "OPEN", NOW.minusHours(9)); // excess 5
        Ticket biggest = ticket("HIGH", "IN_PROGRESS", NOW.minusHours(34)); // excess 10
        Ticket secondTie = ticket("LOW", "OPEN", NOW.minusHours(173)); // excess 5
        Ticket smallest = ticket("MEDIUM", "OPEN", NOW.minusHours(73)); // excess 1
        JsonNode rows = breaches();
        assertThat(rows.findValuesAsText("id")).containsExactly(
                biggest.getId().toString(), firstTie.getId().toString(),
                secondTie.getId().toString(), smallest.getId().toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"RESOLVED", "CLOSED"})
    void slaExcludesFinishedTickets(String state) throws Exception {
        ticket("URGENT", state, NOW.minusHours(1000));
        assertThat(breaches().size()).isZero();
    }

    @Test
    void slaEmptyDatabaseReturnsEmptyArray() throws Exception {
        assertThat(breaches().isArray()).isTrue();
        assertThat(breaches().size()).isZero();
    }

    private void assertStats(long total, Map<String, Long> statuses, Map<String, Long> priorities)
            throws Exception {
        JsonNode stats = read("/api/tickets/stats");
        assertThat(stats.get("total").asLong()).isEqualTo(total);
        assertThat(json.convertValue(stats.get("byStatus"), new com.fasterxml.jackson.core.type.TypeReference<Map<String, Long>>() {}))
                .isEqualTo(statuses);
        assertThat(json.convertValue(stats.get("byPriority"), new com.fasterxml.jackson.core.type.TypeReference<Map<String, Long>>() {}))
                .isEqualTo(priorities);
    }

    @Test
    void statsEmptyDatabaseIncludesAllZeroKeys() throws Exception {
        assertStats(0, Map.of("OPEN", 0L, "IN_PROGRESS", 0L, "RESOLVED", 0L, "CLOSED", 0L),
                Map.of("LOW", 0L, "MEDIUM", 0L, "HIGH", 0L, "URGENT", 0L));
    }

    @Test
    void statsCountsDatabaseAndReflectsAssignmentAndDeletion() throws Exception {
        Ticket open = ticket("HIGH", "OPEN", NOW);
        ticket("HIGH", "OPEN", NOW);
        ticket("LOW", "IN_PROGRESS", NOW);
        ticket("URGENT", "RESOLVED", NOW);
        Ticket closed = ticket("LOW", "CLOSED", NOW);
        Map<String, Long> priorities = Map.of("LOW", 2L, "MEDIUM", 0L, "HIGH", 2L, "URGENT", 1L);
        assertStats(5, Map.of("OPEN", 2L, "IN_PROGRESS", 1L, "RESOLVED", 1L, "CLOSED", 1L), priorities);
        mvc.perform(post("/api/tickets/{id}/assign", open.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"assignee\":\"agent@example.com\"}"))
                .andExpect(status().isOk());
        assertStats(5, Map.of("OPEN", 1L, "IN_PROGRESS", 2L, "RESOLVED", 1L, "CLOSED", 1L), priorities);
        tickets.deleteById(closed.getId());
        assertStats(4, Map.of("OPEN", 1L, "IN_PROGRESS", 2L, "RESOLVED", 1L, "CLOSED", 0L),
                Map.of("LOW", 1L, "MEDIUM", 0L, "HIGH", 2L, "URGENT", 1L));
    }

    @Test
    void b1SearchOrdersCreatedAtDescendingThenIdDescending() throws Exception {
        Ticket older = ticket("LOW", "OPEN", NOW.minusHours(1));
        Ticket first = ticket("LOW", "OPEN", NOW);
        Ticket second = ticket("LOW", "OPEN", NOW);
        assertThat(read("/api/tickets").get("content").findValuesAsText("id"))
                .containsExactly(second.getId().toString(), first.getId().toString(), older.getId().toString());
    }

    @Test
    void b2OpenCannotCloseDirectly() throws Exception {
        Ticket t = ticket("LOW", "OPEN", NOW);
        mvc.perform(patch("/api/tickets/{id}/status", t.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_TRANSITION"));
        assertThat(tickets.findById(t.getId()).orElseThrow().getStatus()).isEqualTo("OPEN");
    }

    private void changeStatus(Long id, String state) throws Exception {
        mvc.perform(patch("/api/tickets/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("status", state))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(state));
    }

    @Test
    void b3ResolvedTimeIsSetClearedOnReopenAndPreservedOnClose() throws Exception {
        Ticket t = ticket("LOW", "OPEN", NOW);
        changeStatus(t.getId(), "IN_PROGRESS");
        LocalDateTime before = LocalDateTime.now().withNano(0);
        changeStatus(t.getId(), "RESOLVED");
        LocalDateTime resolved = tickets.findById(t.getId()).orElseThrow().getResolvedAt();
        assertThat(resolved).isBetween(before, LocalDateTime.now());
        changeStatus(t.getId(), "IN_PROGRESS");
        assertThat(tickets.findById(t.getId()).orElseThrow().getResolvedAt()).isNull();
        changeStatus(t.getId(), "RESOLVED");
        // Use a distinct historical timestamp to detect accidental overwrite even within one second.
        Ticket saved = tickets.findById(t.getId()).orElseThrow();
        saved.setResolvedAt(NOW.minusDays(2));
        tickets.saveAndFlush(saved);
        changeStatus(t.getId(), "CLOSED");
        assertThat(tickets.findById(t.getId()).orElseThrow().getResolvedAt()).isEqualTo(NOW.minusDays(2));
    }
}
