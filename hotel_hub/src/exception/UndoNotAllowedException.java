package exception;

/** Thrown when a business rule forbids undoing a command (example: refund already paid). */
public class UndoNotAllowedException extends RuntimeException {
    public UndoNotAllowedException(String reason) {
        super(reason);
    }
}
