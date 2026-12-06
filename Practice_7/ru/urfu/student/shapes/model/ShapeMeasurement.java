package ru.urfu.student.shapes.model;

public record ShapeMeasurement(ShapeType type, double area, double perimeter)
        implements Comparable<ShapeMeasurement> {
    public int compareTo(ShapeMeasurement other) {
        return Double.compare(area, other.area());
    }

    public String toString() {
        return String.format("%s: площадь = %.2f, периметр = %.2f",
                type.getName(), area, perimeter);
    }
}
