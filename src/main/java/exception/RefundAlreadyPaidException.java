package exception;

public class RefundAlreadyPaidException extends UndoNotAllowedException {
    public RefundAlreadyPaidException(String reason) {
        super(reason);
    }
}
