package ru.urfu.student.shapes.model;

public enum ShapeType {
    CIRCLE("Круг", 1),
    RECTANGLE("Прямоугольник", 2),
    TRIANGLE("Треугольник", 3);

    private final String name;
    private final int sizeCount;

    ShapeType(String name, int sizeCount) {
        this.name = name;
        this.sizeCount = sizeCount;
    }

    public String getName() {
        return name;
    }

    public int getSizeCount() {
        return sizeCount;
    }
}
