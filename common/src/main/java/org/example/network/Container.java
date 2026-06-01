package org.example.network;

import org.example.dataBaseUtility.User;

import java.io.Serializable;
import java.net.InetAddress;

public class Container implements Serializable {
    private static final long serialVersionUID = 6487958568902823228L;

    private final CommandTypes command;
    private final String message;
    private final String login;
    private final String password;
    private final User user;
    private Answer answer;
    private transient InetAddress clientAddress;
    private transient int clientPort;

    public Container(CommandTypes command, String message, String login, String password) {
        this.command = command;
        this.message = message;
        this.login = login;
        this.password = password;
        this.user = null;
    }

    public Container(CommandTypes command, String login, String password) {
        this(command, null, login, password);
    }

    public Container(CommandTypes command, String message, User user) {
        this.command = command;
        this.message = message;
        this.login = user != null ? user.getLogin() : null;
        this.password = null;
        this.user = user;
    }

    public Container(Answer answer) {
        this.command = null;
        this.message = null;
        this.login = null;
        this.password = null;
        this.user = null;
        this.answer = answer;
    }

    public CommandTypes getCommand() { return command; }
    public String getMessage() { return message; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public User getUser() { return user; }
    public Answer getAnswer() { return answer; }
    public InetAddress getClientAddress() { return clientAddress; }
    public int getClientPort() { return clientPort; }

    public void setClientAddress(InetAddress clientAddress) { this.clientAddress = clientAddress; }
    public void setClientPort(int clientPort) { this.clientPort = clientPort; }
}