package com.enginex.error;

public class EvaluationServiceException extends EngineException {
    public EvaluationServiceException(String message) {
        super(message);
    }

    public EvaluationServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
