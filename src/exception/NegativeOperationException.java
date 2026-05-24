package exception;

public class NegativeOperationException extends RuntimeException {
    public NegativeOperationException(String message) {
        super(message);
    }
}
