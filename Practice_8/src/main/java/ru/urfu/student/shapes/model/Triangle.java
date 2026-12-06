package ru.urfu.student.shapes.model;

import ru.urfu.student.shapes.exception.InvalidTriangleException;

public class Triangle extends Shape {
    private final double a;
    private final double b;
    private final double c;

    public Triangle(double a, double b, double c) {
        super(ShapeType.TRIANGLE);
        checkSize(a);
        checkSize(b);
        checkSize(c);
        if (a + b <= c || a + c <= b || b + c <= a) {
            throw new InvalidTriangleException("Сумма любых двух сторон должна быть больше третьей");
        }
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public double[] getSizes() {
        return new double[]{a, b, c};
    }

    public double area() {
        double p = perimeter() / 2;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    public double perimeter() {
        return a + b + c;
    }
}
