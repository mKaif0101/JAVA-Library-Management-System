package model;

// One student (one row of the students table)
public class Student {
    private int id;        // roll no
    private String name;

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
}
