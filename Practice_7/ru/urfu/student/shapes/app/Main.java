package ru.urfu.student.shapes.app;

import ru.urfu.student.shapes.exception.EmptyCatalogException;
import ru.urfu.student.shapes.exception.InvalidTriangleException;
import ru.urfu.student.shapes.model.ShapeMeasurement;
import ru.urfu.student.shapes.model.ShapeType;
import ru.urfu.student.shapes.service.ShapeCatalog;

import java.util.ArrayList;
import java.util.Collections;

public class Main {
    public static void main(String[] args) {
        ShapeCatalog catalog = new ShapeCatalog();
        catalog.add(ShapeType.CIRCLE, 2);
        catalog.add(ShapeType.RECTANGLE, 3, 5);
        catalog.add(ShapeType.TRIANGLE, 3, 4, 5);
        catalog.add(ShapeType.CIRCLE, 1);
        catalog.add(ShapeType.RECTANGLE, 2, 2);

        printCatalog(catalog);
        printLargest(catalog);

        System.out.println();
        System.out.println("Примеры обработки ошибок");

        try {
            catalog.add(ShapeType.CIRCLE, -2);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка размера: " + e.getMessage());
        }

        try {
            catalog.measurementAt(9);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка номера: фигуры № 10 нет в каталоге");
        }

        try {
            catalog.add(ShapeType.TRIANGLE, 1, 2, 4);
        } catch (InvalidTriangleException e) {
            System.out.println("Ошибка треугольника: " + e.getMessage());
        }

        printLargest(new ShapeCatalog());
    }

    private static void printLargest(ShapeCatalog catalog) {
        try {
            System.out.println("Самая большая фигура: " + catalog.largestMeasurement());
        } catch (EmptyCatalogException e) {
            System.out.println("Ошибка каталога: " + e.getMessage());
        }
    }

    private static void printCatalog(ShapeCatalog catalog) {
        ArrayList<ShapeMeasurement> results = catalog.measurements();
        System.out.println("До сортировки:");
        double sum = 0;
        for (ShapeMeasurement result : results) {
            System.out.println(result);
            sum += result.area();
        }
        System.out.printf("Общая площадь: %.2f%n", sum);

        Collections.sort(results);
        System.out.println();
        System.out.println("После сортировки по площади:");
        for (ShapeMeasurement result : results) {
            System.out.println(result);
        }
    }
}
