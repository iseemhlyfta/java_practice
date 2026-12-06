package ru.urfu.student.shapes.model;

public abstract class Shape {
    private final ShapeType type;

    public Shape(ShapeType type) {
        this.type = type;
    }

    public ShapeType getType() {
        return type;
    }

    public abstract double[] getSizes();

    public abstract double area();

    public abstract double perimeter();

    protected static void checkSize(double size) {
        if (!Double.isFinite(size) || size <= 0) {
            throw new IllegalArgumentException("Размер фигуры должен быть положительным числом");
        }
    }

    public ShapeMeasurement measure() {
        return new ShapeMeasurement(type, area(), perimeter());
    }
}
