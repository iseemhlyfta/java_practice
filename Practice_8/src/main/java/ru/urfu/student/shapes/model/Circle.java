package ru.urfu.student.shapes.model;

public class Circle extends Shape {
    private final double radius;

    public Circle(double radius) {
        super(ShapeType.CIRCLE);
        checkSize(radius);
        this.radius = radius;
    }

    public double[] getSizes() {
        return new double[]{radius};
    }

    public double area() {
        return Math.PI * radius * radius;
    }

    public double perimeter() {
        return 2 * Math.PI * radius;
    }
}
