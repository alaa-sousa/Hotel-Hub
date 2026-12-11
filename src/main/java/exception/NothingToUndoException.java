package exception;

public class NothingToUndoException extends HotelException {
    public NothingToUndoException() {
        super("There is nothing to undo.");
    }
}
