package model;

public class Product {

    public int id;
    public String barcode;
    public String name;
    public double price;
    public int quantity;

    public Product(int id, String barcode, String name, double price, int quantity) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;   
        this.price = price;
        this.quantity = quantity;
    }
}