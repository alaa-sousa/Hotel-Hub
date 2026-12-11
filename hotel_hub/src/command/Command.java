package command;

/**
 * COMMAND pattern: every receptionist action is an object that can be done and undone.
 * undo() throws UndoNotAllowedException when a business rule forbids it
 * (example: a cancellation whose refund was already paid).
 */
public interface Command {
    void execute();
    void undo();
    String getDescription();
}
