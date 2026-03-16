package model;
public class ProductNode {

    public Product product;
    public ProductNode next;

    public ProductNode(Product product) {
        this.product = product;
        this.next = null;
    }
}