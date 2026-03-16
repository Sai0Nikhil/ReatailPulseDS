package model;

public class Customer {

    public int id;
    public String name;
    public int loyaltyPoints;

    public Customer(int id, String name) {
        this.id = id;
        this.name = name;
        this.loyaltyPoints = 0;
    }

    public String getTier() {
        if (loyaltyPoints >= 500) return "Gold";
        if (loyaltyPoints >= 200) return "Silver";
        return "Bronze";
    }
}