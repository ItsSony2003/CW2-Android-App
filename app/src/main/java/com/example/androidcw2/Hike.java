package com.example.androidcw2;

public class Hike {
    int id;
    String name;
    String location;
    String date;
    String parking;
    String length;
    String difficulty;
    String description;
    String weather;
    String duration;

    public Hike(int id, String name, String location, String date,
                String parking, String length, String difficulty,
                String description, String weather, String duration) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.weather = weather;
        this.duration = duration;
    }
}