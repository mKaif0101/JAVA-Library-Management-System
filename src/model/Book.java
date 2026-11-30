package model;

// One book (one row of the addbook table)
public class Book {
    private int id;
    private String name;
    private double price;
    private int count;

    public Book(int id, String name, double price, int count) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.count = count;
    }

    // The tables read the values through these getters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getCount() { return count; }
}
