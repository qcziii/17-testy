package pl.kurs.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReportWriter {

    /** Writes the lines to dir/fileName (one line per line, system line separator) and returns the file path. */
    public Path write(Path dir, String fileName, List<String> lines) throws IOException {
        Files.createDirectories(dir);
        return Files.write(dir.resolve(fileName), lines);
    }
}
