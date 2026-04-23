package io.github.dmgiangi.aegis.observational.domain.model;

public record ObservedEpisode(
        EpisodeId episodeId,
        OccurrenceTimeframe timeframe,
        ObservedTopologySlice observedTopologySlice,
        SignalSignature signature,
        String signatureGenerationVersion) {

    public ObservedEpisode {
        ModelSupport.requireNonNull(episodeId, "episodeId");
        ModelSupport.requireNonNull(timeframe, "timeframe");
        ModelSupport.requireNonNull(observedTopologySlice, "observedTopologySlice");
        ModelSupport.requireNonNull(signature, "signature");
        signatureGenerationVersion =
                ModelSupport.requireNonBlank(signatureGenerationVersion, "signatureGenerationVersion");
    }
}
