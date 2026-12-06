package ru.urfu.student.shapes.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.urfu.student.shapes.model.Shape;
import ru.urfu.student.shapes.model.ShapeType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class ShapeFile {
    private final Path path;
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);

    public ShapeFile(Path path) {
        this.path = path.toAbsolutePath();
    }

    public ShapeCatalog load() throws IOException {
        ShapeCatalog catalog = new ShapeCatalog();
        try (InputStream input = Files.newInputStream(path)) {
            SavedShape[] shapes = mapper.readValue(input, SavedShape[].class);
            if (shapes == null) {
                throw new IOException("Ожидался список фигур");
            }

            for (SavedShape shape : shapes) {
                if (shape == null || shape.type() == null || shape.sizes() == null) {
                    throw new IOException("В файле есть фигура без вида или размеров");
                }
                catalog.add(shape.type(), shape.sizes());
            }
        } catch (NoSuchFileException e) {
            return catalog;
        }
        return catalog;
    }

    public void save(ShapeCatalog catalog) throws IOException {
        ArrayList<SavedShape> shapes = new ArrayList<>();
        for (Shape shape : catalog.getShapes()) {
            shapes.add(new SavedShape(shape.getType(), shape.getSizes()));
        }

        Path temp = Files.createTempFile(path.getParent(), "shapes-", ".tmp");
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), shapes);
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private record SavedShape(ShapeType type, double[] sizes) {
    }
}
