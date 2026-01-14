package kz.practice.library;

import java.util.Objects;

public class Student {
    private final String id;
    private final String name;

    public Student(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Student id cannot be empty");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Student name cannot be empty");
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return id.equals(student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
