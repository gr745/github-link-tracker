package backend.academy.linktracker.scrapper.errors;

public class UnexistedException extends RuntimeException {
    public UnexistedException(String message) {
        super(message);
    }
}
