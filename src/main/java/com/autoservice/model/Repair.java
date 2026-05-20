package com.autoservice.model;

import java.time.LocalDate;

// Mostenire: Repair extinde BaseEntity
public class Repair extends BaseEntity implements Exportable {
    private int automobileId;
    private String automobileInfo; // pentru afisare
    private String clientName;    // pentru afisare
    private String description;
    private RepairStatus status;
    private double price;
    private LocalDate date;

    public Repair() {}

    public Repair(int id, int automobileId, String automobileInfo, String clientName,
                  String description, RepairStatus status, double price, LocalDate date) {
        super(id);
        this.automobileId = automobileId;
        this.automobileInfo = automobileInfo;
        this.clientName = clientName;
        this.description = description;
        this.status = status;
        this.price = price;
        this.date = date;
    }

    public Repair(int automobileId, String description, RepairStatus status, double price, LocalDate date) {
        this.automobileId = automobileId;
        this.description = description;
        this.status = status;
        this.price = price;
        this.date = date;
    }

    // Polimorfism
    @Override
    public String getDisplayName() {
        return description + " - " + (status != null ? status.getDisplayName() : "");
    }

    @Override
    public String toCsvRow() {
        return id + "," + automobileId + "," + description + "," + status + "," + price + "," + date;
    }

    @Override
    public String toReportLine() {
        return String.format("%-5d %-20s %-25s %-15s %10.2f  %s",
                id,
                automobileInfo != null ? automobileInfo : "",
                description.length() > 24 ? description.substring(0, 24) : description,
                status != null ? status.getDisplayName() : "",
                price,
                date != null ? date.toString() : "");
    }

    public int getAutomobileId() { return automobileId; }
    public void setAutomobileId(int automobileId) { this.automobileId = automobileId; }

    public String getAutomobileInfo() { return automobileInfo; }
    public void setAutomobileInfo(String automobileInfo) { this.automobileInfo = automobileInfo; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public RepairStatus getStatus() { return status; }
    public void setStatus(RepairStatus status) { this.status = status; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
