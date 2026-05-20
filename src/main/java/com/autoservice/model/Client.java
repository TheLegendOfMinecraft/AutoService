package com.autoservice.model;

// Mostenire: Client extinde BaseEntity
public class Client extends BaseEntity implements Exportable {
    private String name;
    private String phone;
    private String email;

    public Client() {}

    public Client(int id, String name, String phone, String email) {
        super(id);
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public Client(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Polimorfism
    @Override
    public String getDisplayName() {
        return name;
    }

    @Override
    public String toCsvRow() {
        return id + "," + name + "," + phone + "," + email;
    }

    @Override
    public String toReportLine() {
        return String.format("%-5d %-25s %-15s %-30s", id, name, phone, email);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
