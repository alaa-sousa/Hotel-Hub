package command;

import java.util.ArrayDeque;
import java.util.Deque;

import exception.NothingToRedoException;
import exception.NothingToUndoException;
import exception.UndoNotAllowedException;
import notification.AuditLog;

/**
 * COMMAND pattern - the INVOKER.
 * Runs commands and remembers them so they can be undone and redone (many levels).
 * Every execute / undo / redo is written to the audit log.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void run(Command command) {
        command.execute();          // if this throws, nothing is saved in the history
        undoStack.push(command);
        redoStack.clear();          // a new action deletes the old redo history
        auditLog.record("EXECUTE: " + command.getDescription());
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new NothingToUndoException();
        }
        Command command = undoStack.peek();   // look first, remove only if undo works
        try {
            command.undo();
        } catch (UndoNotAllowedException e) {
            auditLog.record("UNDO REFUSED: " + command.getDescription() + " - " + e.getMessage());
            throw e;                           // the command stays on the undo stack
        }
        undoStack.pop();
        redoStack.push(command);
        auditLog.record("UNDO: " + command.getDescription());
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new NothingToRedoException();
        }
        Command command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        auditLog.record("REDO: " + command.getDescription());
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
