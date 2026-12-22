package br.dev.raul.alertevent.shared.domain;

public record Actor(String ip, String accountId) {
    public Actor {
        if (ip == null || ip.isBlank()) {
            throw new IllegalArgumentException("ip is required");
        }
    }
}