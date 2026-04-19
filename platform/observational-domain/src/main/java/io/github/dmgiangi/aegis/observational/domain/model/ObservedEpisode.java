package io.github.dmgiangi.aegis.observational.domain.model;

public record ObservedEpisode(
    EpisodeId episodeId,
    OccurrenceTimeframe timeframe,
    ObservedTopologySlice observedTopologySlice,
    SignalSignature signature,
    String signatureGenerationVersion
) {

    public ObservedEpisode {
        episodeId = ModelSupport.requireNonNull(episodeId, "episodeId");
        timeframe = ModelSupport.requireNonNull(timeframe, "timeframe");
        observedTopologySlice = ModelSupport.requireNonNull(observedTopologySlice, "observedTopologySlice");
        signature = ModelSupport.requireNonNull(signature, "signature");
        signatureGenerationVersion = ModelSupport.requireNonBlank(
            signatureGenerationVersion,
            "signatureGenerationVersion"
        );
    }
}
