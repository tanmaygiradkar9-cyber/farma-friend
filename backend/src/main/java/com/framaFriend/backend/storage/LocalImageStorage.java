package com.framaFriend.backend.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocalImageStorage implements ImageStorage {

    // Only names we generate ourselves are accepted: this blocks "../" path tricks
    private static final Pattern SAFE_NAME = Pattern.compile("^[a-f0-9\\-]{36}\\.(jpg|png)$");

    private final Path root;

    public LocalImageStorage(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    @Override
    public void save(String filename, byte[] data) {
        requireSafe(filename);
        try {
            Files.write(root.resolve(filename), data);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save image " + filename, e);
        }
    }

    @Override
    public Optional<byte[]> load(String filename) {
        if (!SAFE_NAME.matcher(filename).matches()) {
            return Optional.empty();
        }
        Path file = root.resolve(filename);
        try {
            return Files.exists(file) ? Optional.of(Files.readAllBytes(file)) : Optional.empty();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read image " + filename, e);
        }
    }

    @Override
    public void delete(String filename) {
        if (!SAFE_NAME.matcher(filename).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(filename));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete image " + filename, e);
        }
    }

    private void requireSafe(String filename) {
        if (!SAFE_NAME.matcher(filename).matches()) {
            throw new IllegalArgumentException("Unsafe file name");
        }
    }
}