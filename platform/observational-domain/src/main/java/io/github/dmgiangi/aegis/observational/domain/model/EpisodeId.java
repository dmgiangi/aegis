package io.github.dmgiangi.aegis.observational.domain.model;

public record EpisodeId(String value) {

    public EpisodeId {
        ModelSupport.requireNonBlank(value, "episodeId");
    }
}
