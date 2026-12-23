package br.dev.raul.alertevent.alerting.domain;

public enum AlertStatus {
    OPEN, INVESTIGATING, RESOLVED;

    public boolean canTransitionTo(AlertStatus next) {
        return switch (this) {
            case OPEN -> next == INVESTIGATING;
            case INVESTIGATING -> next == RESOLVED;
            case RESOLVED -> false;
        };
    }
}