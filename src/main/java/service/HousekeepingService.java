package service;

import java.util.ArrayList;
import java.util.List;

import exception.HousekeepingTaskNotFoundException;
import model.HousekeepingTask;
import model.Room;
import repository.Repository;

public class HousekeepingService {

    private final Repository<HousekeepingTask, String> taskRepository;
    private int nextId = 1;

    public HousekeepingService(Repository<HousekeepingTask, String> taskRepository) {
        this.taskRepository = taskRepository;
    }

    public HousekeepingTask createTask(Room room, String bookingId) {
        HousekeepingTask task = new HousekeepingTask("T" + nextId, room, bookingId);
        nextId++;
        taskRepository.save(task);
        return task;
    }

    public void removeTask(String taskId) {
        taskRepository.deleteById(taskId);
    }

    public boolean isCompleted(String taskId) {
        return taskRepository.findById(taskId).map(HousekeepingTask::isCompleted).orElse(false);
    }

    public List<HousekeepingTask> getOpenTasks() {
        List<HousekeepingTask> open = new ArrayList<>();
        for (HousekeepingTask task : taskRepository.findAll()) {
            if (!task.isCompleted()) {
                open.add(task);
            }
        }
        return List.copyOf(open);
    }

    public void markRoomCleaned(int roomNumber) {
        for (HousekeepingTask task : getOpenTasks()) {
            if (task.getRoom().getNumber() == roomNumber) {
                task.complete();
                task.getRoom().markCleaned();
                return;
            }
        }
        throw new HousekeepingTaskNotFoundException(roomNumber);
    }
}
