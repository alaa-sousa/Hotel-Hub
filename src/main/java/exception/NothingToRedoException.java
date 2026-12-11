package exception;

public class NothingToRedoException extends HotelException {
    public NothingToRedoException() {
        super("There is nothing to redo.");
    }
}
