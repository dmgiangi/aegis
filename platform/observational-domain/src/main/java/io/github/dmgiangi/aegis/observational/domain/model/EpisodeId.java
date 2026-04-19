package io.github.dmgiangi.aegis.observational.domain.model;

public record EpisodeId(String value) {

    public EpisodeId {
        value = ModelSupport.requireNonBlank(value, "episodeId");
    }
}
