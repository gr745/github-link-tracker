package backend.academy.linktracker.bot.restclient;

import backend.academy.linktracker.bot.errors.ApiErrorResponse;

public class ScrapperClientException extends RuntimeException {
    private final ApiErrorResponse errorResponse;

    public ScrapperClientException(ApiErrorResponse errorResponse) {
        this.errorResponse = errorResponse;
    }

    public ApiErrorResponse getErrorResponse() {
        return errorResponse;
    }
}
