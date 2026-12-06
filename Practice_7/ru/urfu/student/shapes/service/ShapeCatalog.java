package ru.urfu.student.shapes.service;

import ru.urfu.student.shapes.exception.EmptyCatalogException;
import ru.urfu.student.shapes.model.Circle;
import ru.urfu.student.shapes.model.Rectangle;
import ru.urfu.student.shapes.model.Shape;
import ru.urfu.student.shapes.model.ShapeMeasurement;
import ru.urfu.student.shapes.model.ShapeType;
import ru.urfu.student.shapes.model.Triangle;

import java.util.ArrayList;
import java.util.Collections;

public class ShapeCatalog {
    private final ArrayList<Shape> shapes = new ArrayList<>();

    public void add(ShapeType type, double... sizes) {
        if (sizes.length != type.getSizeCount()) {
            throw new IllegalArgumentException("Для фигуры «" + type.getName()
                    + "» нужно размеров: " + type.getSizeCount());
        }

        Shape shape = switch (type) {
            case CIRCLE -> new Circle(sizes[0]);
            case RECTANGLE -> new Rectangle(sizes[0], sizes[1]);
            case TRIANGLE -> new Triangle(sizes[0], sizes[1], sizes[2]);
        };
        shapes.add(shape);
    }

    public ShapeMeasurement measurementAt(int index) {
        return shapes.get(index).measure();
    }

    public ShapeMeasurement largestMeasurement() throws EmptyCatalogException {
        if (shapes.isEmpty()) {
            throw new EmptyCatalogException("Каталог пуст, самую большую фигуру найти нельзя");
        }
        return Collections.max(measurements());
    }

    public ArrayList<ShapeMeasurement> measurements() {
        ArrayList<ShapeMeasurement> results = new ArrayList<>();
        for (Shape shape : shapes) {
            results.add(shape.measure());
        }
        return results;
    }
}
