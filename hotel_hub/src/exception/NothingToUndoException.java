package exception;

public class NothingToUndoException extends RuntimeException {
    public NothingToUndoException() {
        super("There is nothing to undo.");
    }
}
