package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportWriterTest {

    @Test
    @DisplayName("raport zapisuje każdą pozycję w osobnej linii")
    void writesLines() throws Exception {
        new ReportWriter().write(Path.of("target\\raporty"), "grudzien.txt", List.of("Hobbit: 1,50", "Solaris: 0,00"));

        String content = Files.readString(Path.of("target\\raporty\\grudzien.txt"));
        assertThat(content).isEqualTo("Hobbit: 1,50\nSolaris: 0,00\n");
    }
}
