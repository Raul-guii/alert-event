package br.dev.raul.alertevent.ingestion.domain;

public record RequestInfo(String method, String path) {
    public RequestInfo {
        if (method == null || method.isBlank() || path == null || path.isBlank()) {
            throw new IllegalArgumentException("method and path are required");
        }
        if (path.contains("?")) {
            throw new IllegalArgumentException("path cannot have query string");
        }
    }
}