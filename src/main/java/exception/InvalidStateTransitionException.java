package exception;

public class InvalidStateTransitionException extends HotelException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }

    public InvalidStateTransitionException(String currentState, String action) {
        super("Invalid state transition: cannot " + action + " a booking that is " + currentState + ".");
    }
}
