package com.vvitu.resumebuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;

/** Stores one resume in a local CSV file. No database is used. */
public class ResumeFileHandler {
    private final Path path = Path.of("data", "resumes.csv");
    private static final String HEADER = "name,email,phone,address,objective,education,skills,projects,experience,certifications";

    public void save(Resume r) throws IOException {
        Files.createDirectories(path.getParent());
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            if (i > 0) row.append(',');
            row.append(Base64.getEncoder().encodeToString(r.get(i).getBytes(StandardCharsets.UTF_8)));
        }
        Files.writeString(path, HEADER + System.lineSeparator() + row + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    public Resume load() throws IOException {
        if (!Files.exists(path)) return null;
        var lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.size() < 2 || lines.get(1).isBlank()) return null;
        String[] cols = lines.get(1).split(",", -1);
        if (cols.length != 10) throw new IOException("Invalid resume CSV format.");
        String[] values = new String[10];
        try {
            for (int i = 0; i < 10; i++)
                values[i] = new String(Base64.getDecoder().decode(cols[i]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) { throw new IOException("Saved resume data is corrupted.", ex); }
        return new Resume(values);
    }
}
