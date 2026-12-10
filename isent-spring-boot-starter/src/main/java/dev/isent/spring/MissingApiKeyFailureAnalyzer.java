package dev.isent.spring;

import dev.isent.IsentException;
import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/** Explains a start-up that failed because no isent API key is configured. */
class MissingApiKeyFailureAnalyzer extends AbstractFailureAnalyzer<IsentException> {
  @Override
  protected FailureAnalysis analyze(Throwable rootFailure, IsentException cause) {
    if (!"missing_api_key".equals(cause.name())) {
      return null;
    }
    return new FailureAnalysis(
        "No isent API key is configured, so the IsentClient bean could not be created.",
        "Set the isent.api-key property (for example isent.api-key=${ISENT_API_KEY}) or the ISENT_API_KEY"
            + " environment variable.",
        cause);
  }
}
