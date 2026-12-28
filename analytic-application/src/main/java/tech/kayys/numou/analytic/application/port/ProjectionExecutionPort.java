package tech.kayys.numou.analytic.application.port;

import tech.kayys.numou.analytic.domain.projection.ProjectionDefinition;
import tech.kayys.numou.analytic.domain.projection.ProjectionRequest;
import tech.kayys.numou.analytic.domain.projection.ProjectionResult;

/** Executes a versioned projection against an immutable input snapshot. */
public interface ProjectionExecutionPort {
    ProjectionResult execute(ProjectionDefinition definition, ProjectionRequest request);
}
