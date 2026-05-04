package backend.academy.linktracker.scrapper.errors;

public class ResourceErrorException extends RuntimeException {
    public ResourceErrorException(String message) {
        super(message);
    }
}
