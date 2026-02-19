package com.justmaxiz.figmaproject;

public class User {
    private String name;
    private int points;

    public User() {}

    public User(String name, int points) {
        this.name = name;
        this.points = points;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }
}
