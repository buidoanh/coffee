package com.example.appadminapp.models;

public class TableModel {
    private int id;
    private String name;
    private String status; // "free" or "occupied"

    public TableModel() {
        this.name = "";
        this.status = "free";
    }

    public TableModel(String name) {
        this.name = name;
        this.status = "free";
    }

    public TableModel(int id, String name) {
        this.id = id;
        this.name = name;
        this.status = "free";
    }

    public TableModel(int id, String name, String status) {
        this.id = id;
        this.name = name;
        this.status = status != null ? status : "free";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStatus(String status) {
        this.status = status != null ? status : "free";
    }
}