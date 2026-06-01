package org.example.dataBaseUtility;

import org.example.workers.DumpWorker;
import java.security.MessageDigest;
import java.util.concurrent.ConcurrentLinkedDeque;

public class UserService {

    private final DumpWorker dumpWorker;
    private final ConcurrentLinkedDeque<User> users = new ConcurrentLinkedDeque<>();

    public UserService(DumpWorker dumpWorker) {
        this.dumpWorker = dumpWorker;
    }

    public boolean init() {
        users.clear();
        for (var user : dumpWorker.selectAllUsers()) {
            users.addLast(user);
        }
        return true;
    }

    public User getUser(String login) {
        for (var user : users) {
            if (user.getLogin().equals(login)) {
                return user;
            }
        }
        return null;
    }

    public User[] getUsers() {
        return users.toArray(new User[0]);
    }

    public boolean canEval(User u, String func) {
        if (u == null) return false;
        if (func.equals("DEFAULT")) return true;

        for (var f : dumpWorker.selectFunctionsByRole(u.getRole())) {
            if (f.equals(func)) {
                return true;
            }
        }
        return false;
    }

    public boolean addUser(String login, String password) {
        if (login == null || password == null || login.trim().isEmpty()) {
            return false;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(password.getBytes());
            String passHash = java.util.HexFormat.of().formatHex(md.digest());

            User newUser = new User(0, login.trim(), passHash, "defrole");

            if (dumpWorker.insertUser(newUser)) {
                users.addLast(newUser);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean loginUser(String login, String password) {
        if (login == null || password == null || login.trim().isEmpty()) {
            return false;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(password.getBytes());
            String passHash = java.util.HexFormat.of().formatHex(md.digest());

            User user = getUser(login);
            if (user == null) {
                System.out.println("DEBUG: User not found: " + login);
                return false;
            }

//            System.out.println("DEBUG: Found user - ID: " + user.getId() + ", Login: " + user.getLogin());
//            System.out.println("DEBUG: Stored hash: " + user.getPassword());
//            System.out.println("DEBUG: Input hash: " + passHash);

            if (user.getPassword().equals(passHash)) {
                // System.out.println("DEBUG: Login SUCCESS for user ID: " + user.getId());
                return true;
            } else {
                System.out.println("DEBUG: Password mismatch!");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addFunctionality(String role, String funcs) {
        if (role == null || funcs == null || funcs.isBlank()) return false;
        return dumpWorker.insertFunctionality(role, funcs.split(","));
    }

    public boolean removeFunctionality(String role, String funcs) {
        if (role == null || funcs == null || funcs.isBlank()) return false;
        return dumpWorker.removeFunctionality(role, funcs.split(","));
    }

    public String getFunctionality(String role) {
        if (role == null) return "";
        return String.join(",", dumpWorker.selectFunctionsByRole(role));
    }

    public boolean setRole(User u, String role) {
        if (u == null || role == null || role.isBlank()) return false;
        u.setRole(role);
        return dumpWorker.updateUser(u);
    }
}