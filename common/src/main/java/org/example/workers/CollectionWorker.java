package org.example.workers;

import org.example.dataBaseUtility.User;
import org.example.dataBaseUtility.UserService;
import org.example.models.Coordinates;
import org.example.models.Worker;
import org.example.network.Answer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

public class CollectionWorker {
    private final ConcurrentLinkedDeque<Worker> collection = new ConcurrentLinkedDeque<>();
    private final ConcurrentHashMap<Worker, Long> userIdMap = new ConcurrentHashMap<>();

    private LocalDateTime lastInitTime;
    private LocalDateTime lastSaveTime;

    private final DumpWorker dumpWorker;
    private final UserService userService;

    public boolean isAscendingSort = false;

    public CollectionWorker(DumpWorker dumpWorker, UserService userService) {
        this.dumpWorker = dumpWorker;
        this.userService = userService;
        this.lastInitTime = null;
        this.lastSaveTime = null;
    }

    public ConcurrentLinkedDeque<Worker> getCollection() {
        return collection;
    }

    public Vector<Worker> getCollectionAsVector() {
        return new Vector<>(collection);
    }

    public LocalDateTime getLastInitTime() {
        return lastInitTime;
    }

    public LocalDateTime getLastSaveTime() {
        return lastSaveTime;
    }

    public Worker byId(Long id) {
        for (var e : collection.toArray()) {
            if (((Worker) e).getId().equals(id)) return (Worker) e;
        }
        return null;
    }

    /**
     * Добавление с проверкой успеха в БД
     */
    public synchronized boolean add(Worker worker, User user) {
        if (worker == null || user == null) return false;

        if (!dumpWorker.insertWorker(worker, user.getId())) {
            return false;
        }

        collection.addLast(worker);
        userIdMap.put(worker, user.getId());
        update();
        return true;
    }

    /**
     * Обновление (только владелец или админ)
     */
    public synchronized boolean update(Worker worker, User user) {
        if (worker == null || user == null) return false;

        var oldWorker = byId(worker.getId());
        if (oldWorker == null) return false;

        Long ownerId = userIdMap.get(oldWorker);
        if (ownerId == null) {
            System.out.println("DEBUG: ownerId is null for worker " + worker.getId());
            return false;
        }

        if (!(userService.canEval(user, "REMOVEALL") || ownerId.equals(user.getId()))) {
            System.out.println("DEBUG: No permission. User ID: " + user.getId() + ", Owner ID: " + ownerId);
            return false;
        }

        if (!dumpWorker.updateWorker(worker)) return false;

        collection.remove(oldWorker);
        collection.addLast(worker);
        userIdMap.put(worker, user.getId());
        update();
        return true;
    }

    /**
     * Удаление (только владелец или админ)
     */
    public synchronized boolean remove(Long id, User user) {
        if (user == null) return false;

        var worker = byId(id);
        if (worker == null) return false;

        if (!(userService.canEval(user, "REMOVEALL") ||
                userIdMap.get(worker).equals(user.getId()))) {
            return false;
        }

        if (!dumpWorker.removeWorker(id)) return false;

        collection.remove(worker);
        userIdMap.remove(worker);
        update();
        return true;
    }

    public synchronized boolean clear(User user) {
        if (user == null || !userService.canEval(user, "REMOVEALL")) return false;

        if (dumpWorker.clearAllWorkers()) {
            collection.clear();
            userIdMap.clear();
            update();
            return true;
        }
        return false;
    }

    public void update() {
        Worker[] a = collection.toArray(new Worker[0]);
        Arrays.sort(a, Comparator.comparing(Worker::getId, Comparator.nullsLast(Long::compareTo)));

        collection.clear();
        for (Worker w : a) {
            if (!isAscendingSort)
                collection.addLast(w);
            else
                collection.addFirst(w);
        }
    }

    public void init() {
        synchronized (this) {
            collection.clear();
            userIdMap.clear();

            for (var entry : dumpWorker.selectWorkersWithUsers()) {
                collection.addLast(entry.w);
                userIdMap.put(entry.w, entry.u);
            }
            lastInitTime = LocalDateTime.now();
            update();
        }
    }

    public Answer saveCollection() {
        lastSaveTime = LocalDateTime.now();
        return new Answer("Данные уже сохранены в базе данных", true);
    }

    @Override
    public String toString() {
        if (collection.isEmpty()) return "Коллекция пуста!";
        StringBuilder sb = new StringBuilder();
        for (Worker w : collection) {
            sb.append(w).append("\n\n");
        }
        return sb.toString().trim();
    }
}