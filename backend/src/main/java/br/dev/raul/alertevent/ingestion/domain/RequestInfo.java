package br.dev.raul.alertevent.ingestion.domain;

public record RequestInfo(String method, String path) {
    public RequestInfo {
        if (method == null || method.isBlank() || path == null || path.isBlank()) {
            throw new IllegalArgumentException("method e path são obrigatórios");
        }
        if (path.contains("?")) {
            throw new IllegalArgumentException("path não pode ter query string");
        }
    }
}