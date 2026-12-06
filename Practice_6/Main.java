import java.util.ArrayList;
import java.util.Collections;

enum ShapeType {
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

record ShapeMeasurement(ShapeType type, double area, double perimeter)
        implements Comparable<ShapeMeasurement> {
    public int compareTo(ShapeMeasurement other) {
        return Double.compare(area, other.area());
    }

    public String toString() {
        return String.format("%s: площадь = %.2f, периметр = %.2f",
                type.getName(), area, perimeter);
    }
}

abstract class Shape {
    private final ShapeType type;

    public Shape(ShapeType type) {
        this.type = type;
    }

    public abstract double area();

    public abstract double perimeter();

    public ShapeMeasurement measure() {
        return new ShapeMeasurement(type, area(), perimeter());
    }
}

class Circle extends Shape {
    private final double radius;

    public Circle(double radius) {
        super(ShapeType.CIRCLE);
        this.radius = radius;
    }

    public double area() {
        return Math.PI * radius * radius;
    }

    public double perimeter() {
        return 2 * Math.PI * radius;
    }
}

class Rectangle extends Shape {
    private final double a;
    private final double b;

    public Rectangle(double a, double b) {
        super(ShapeType.RECTANGLE);
        this.a = a;
        this.b = b;
    }

    public double area() {
        return a * b;
    }

    public double perimeter() {
        return 2 * (a + b);
    }
}

class Triangle extends Shape {
    private final double a;
    private final double b;
    private final double c;

    public Triangle(double a, double b, double c) {
        super(ShapeType.TRIANGLE);
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public double area() {
        double p = perimeter() / 2;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    public double perimeter() {
        return a + b + c;
    }
}

class ShapeCatalog {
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

    public ArrayList<ShapeMeasurement> measurements() {
        ArrayList<ShapeMeasurement> results = new ArrayList<>();
        for (Shape shape : shapes) {
            results.add(shape.measure());
        }
        return results;
    }
}

public class Main {
    public static void main(String[] args) {
        ShapeCatalog catalog = new ShapeCatalog();
        catalog.add(ShapeType.CIRCLE, 2);
        catalog.add(ShapeType.RECTANGLE, 3, 5);
        catalog.add(ShapeType.TRIANGLE, 3, 4, 5);
        catalog.add(ShapeType.CIRCLE, 1);
        catalog.add(ShapeType.RECTANGLE, 2, 2);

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
