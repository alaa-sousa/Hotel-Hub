package command;

import java.util.ArrayDeque;
import java.util.Deque;

import exception.NothingToRedoException;
import exception.NothingToUndoException;
import exception.UndoNotAllowedException;
import notification.AuditLog;

public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLog.record("EXECUTE: " + command.getDescription());
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new NothingToUndoException();
        }
        Command command = undoStack.peek();
        try {
            command.undo();
        } catch (UndoNotAllowedException e) {
            auditLog.record("UNDO REFUSED: " + command.getDescription() + " - " + e.getMessage());
            throw e;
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
