package ru.urfu.student.shapes.model;

public class Rectangle extends Shape {
    private final double a;
    private final double b;

    public Rectangle(double a, double b) {
        super(ShapeType.RECTANGLE);
        checkSize(a);
        checkSize(b);
        this.a = a;
        this.b = b;
    }

    public double[] getSizes() {
        return new double[]{a, b};
    }

    public double area() {
        return a * b;
    }

    public double perimeter() {
        return 2 * (a + b);
    }
}
