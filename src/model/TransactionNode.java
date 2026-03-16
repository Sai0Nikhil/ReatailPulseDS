package model;

public class TransactionNode {

    public String productName;   
    public double price;         
    public TransactionNode next; 

    public TransactionNode(String productName, double price) {
        this.productName = productName;
        this.price = price;
        this.next = null;
    }
}
