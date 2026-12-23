package br.dev.raul.alertevent.alerting.domain;

public record GeoOrigin(String country, String city) {
    public GeoOrigin {
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("country is required");
        }
        // city may be null
    }
}