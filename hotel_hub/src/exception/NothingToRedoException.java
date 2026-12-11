package exception;

public class NothingToRedoException extends RuntimeException {
    public NothingToRedoException() {
        super("There is nothing to redo.");
    }
}
