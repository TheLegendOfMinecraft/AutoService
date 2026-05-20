package com.autoservice.model;

// Mostenire: Automobile extinde BaseEntity
public class Automobile extends BaseEntity implements Exportable {
    private int clientId;
    private String clientName; // pentru afisare
    private String brand;
    private String model;
    private int year;
    private String plate;

    public Automobile() {}

    public Automobile(int id, int clientId, String clientName, String brand, String model, int year, String plate) {
        super(id);
        this.clientId = clientId;
        this.clientName = clientName;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.plate = plate;
    }

    public Automobile(int clientId, String brand, String model, int year, String plate) {
        this.clientId = clientId;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.plate = plate;
    }

    // Polimorfism
    @Override
    public String getDisplayName() {
        return brand + " " + model + " (" + plate + ")";
    }

    @Override
    public String toCsvRow() {
        return id + "," + clientId + "," + brand + "," + model + "," + year + "," + plate;
    }

    @Override
    public String toReportLine() {
        return String.format("%-5d %-20s %-15s %-10d %-12s", id, brand + " " + model, plate, year, clientName != null ? clientName : "");
    }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
}
