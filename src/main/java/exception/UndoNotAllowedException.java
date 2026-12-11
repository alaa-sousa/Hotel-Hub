package exception;

public class UndoNotAllowedException extends HotelException {
    public UndoNotAllowedException(String reason) {
        super(reason);
    }
}
