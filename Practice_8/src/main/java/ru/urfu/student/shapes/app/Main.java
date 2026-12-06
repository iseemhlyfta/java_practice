package ru.urfu.student.shapes.app;

import ru.urfu.student.shapes.exception.EmptyCatalogException;
import ru.urfu.student.shapes.exception.InvalidTriangleException;
import ru.urfu.student.shapes.model.ShapeMeasurement;
import ru.urfu.student.shapes.model.ShapeType;
import ru.urfu.student.shapes.service.ShapeCatalog;
import ru.urfu.student.shapes.service.ShapeFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        ShapeFile file = new ShapeFile(Path.of("shapes.json"));

        try {
            ShapeCatalog catalog = file.load();

            if (args.length > 0) {
                ShapeType type = ShapeType.valueOf(args[0].toUpperCase(Locale.ROOT));
                double[] sizes = new double[args.length - 1];
                for (int i = 0; i < sizes.length; i++) {
                    sizes[i] = Double.parseDouble(args[i + 1]);
                }
                catalog.add(type, sizes);
                file.save(catalog);
            }

            if (catalog.getShapes().isEmpty()) {
                System.out.println("Каталог пуст. Для добавления укажите вид и размеры фигуры, например CIRCLE 2.");
                return;
            }

            printCatalog(catalog);
            printLargest(catalog);
        } catch (IOException e) {
            System.err.println("Ошибка файла shapes.json: " + e.getMessage());
        } catch (InvalidTriangleException | IllegalArgumentException e) {
            System.err.println("Ошибка фигуры: " + e.getMessage());
        }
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
