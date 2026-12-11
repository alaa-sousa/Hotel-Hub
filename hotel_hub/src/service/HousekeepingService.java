package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.HousekeepingTask;
import model.Room;
import model.RoomStatus;
import repository.Repository;

/**
 * Creates cleaning tasks on check-out and lets housekeeping mark rooms as cleaned.
 */
public class HousekeepingService {

    private final Repository<HousekeepingTask, String> taskRepository;
    private int nextId = 1;

    public HousekeepingService(Repository<HousekeepingTask, String> taskRepository) {
        this.taskRepository = taskRepository;
    }

    /** Called on check-out. Returns the task so CheckOutCommand can remove it on undo. */
    public HousekeepingTask createTask(Room room) {
        HousekeepingTask task = new HousekeepingTask("T" + nextId, room);
        nextId++;
        taskRepository.save(task);
        return task;
    }

    /** Used by undo of check-out. */
    public void removeTask(String taskId) {
        taskRepository.deleteById(taskId);
    }

    public List<HousekeepingTask> getOpenTasks() {
        List<HousekeepingTask> open = new ArrayList<>();
        for (HousekeepingTask task : taskRepository.findAll()) {
            if (!task.isCompleted()) {
                open.add(task);
            }
        }
        return Collections.unmodifiableList(open);
    }

    /** Scenario L6: room becomes AVAILABLE and its task is completed. */
    public void markRoomCleaned(int roomNumber) {
        for (HousekeepingTask task : getOpenTasks()) {
            if (task.getRoom().getNumber() == roomNumber) {
                task.complete();
                task.getRoom().setStatus(RoomStatus.AVAILABLE);
                return;
            }
        }
        throw new IllegalArgumentException("No open cleaning task for room " + roomNumber + ".");
    }
}
