package br.dev.raul.alertevent.ingestion.domain;

import br.dev.raul.alertevent.shared.domain.Actor;
import br.dev.raul.alertevent.shared.domain.EventId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventTest {

    private static final Instant NOW = Instant.parse("2026-12-22T14:00:00Z");

    private Event event(EventId id, int schemaVersion, String source, Map<String, Object> attributes) {
        return new Event(id, schemaVersion, EventType.LOGIN_FAILED, NOW, NOW, source,
                new Actor("203.0.113.42", "u_8f31"), null, attributes);
    }

    private EventId newId() {
        return new EventId(UUID.randomUUID());
    }

    @Test
    void createsValidEvent() {
        Event event = event(newId(), 1, "button-security", Map.of());

        assertThat(event.source()).isEqualTo("button-security");
    }

    @Test
    void rejectsMissingId() {
        assertThatThrownBy(() -> event(null, 1, "button-security", Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsInvalidSchemaVersion() {
        assertThatThrownBy(() -> event(newId(), 0, "button-security", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsBlankSource() {
        assertThatThrownBy(() -> event(newId(), 1, "  ", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void usesEmptyMapWhenAttributesAreNull() {
        assertThat(event(newId(), 1, "button-security", null).attributes()).isEmpty();
    }

    @Test
    void keepsAttributesImmutable() {
        Map<String, Object> original = new HashMap<>();
        original.put("reason", "bad_password");

        Event event = event(newId(), 1, "button-security", original);
        original.put("reason", "changed");

        assertThat(event.attributes()).containsEntry("reason", "bad_password");
        assertThatThrownBy(() -> event.attributes().put("x", "y"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsPathWithQueryString() {
        assertThatThrownBy(() -> new RequestInfo("POST", "/auth/login?token=abc"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}