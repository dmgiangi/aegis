package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record ObservedResource(
    ResourceId resourceId,
    String resourceType,
    @Nullable String displayName,
    Map<String, Object> attributes,
    List<RelationId> adjacentRelationIds,
    List<MetricReference> metricReferences,
    List<SpanReference> spanReferences,
    List<LogReference> logReferences) {

  public ObservedResource {
    resourceId = ModelSupport.requireNonNull(resourceId, "resourceId");
    resourceType = ModelSupport.requireNonBlank(resourceType, "resourceType");
    attributes = ModelSupport.immutableMap(attributes);
    adjacentRelationIds = ModelSupport.immutableList(adjacentRelationIds);
    metricReferences = ModelSupport.immutableList(metricReferences);
    spanReferences = ModelSupport.immutableList(spanReferences);
    logReferences = ModelSupport.immutableList(logReferences);
  }

  @Override
  public Map<String, Object> attributes() {
    return Collections.unmodifiableMap(attributes);
  }

  @Override
  public List<RelationId> adjacentRelationIds() {
    return Collections.unmodifiableList(adjacentRelationIds);
  }

  @Override
  public List<MetricReference> metricReferences() {
    return Collections.unmodifiableList(metricReferences);
  }

  @Override
  public List<SpanReference> spanReferences() {
    return Collections.unmodifiableList(spanReferences);
  }

  @Override
  public List<LogReference> logReferences() {
    return Collections.unmodifiableList(logReferences);
  }
}
