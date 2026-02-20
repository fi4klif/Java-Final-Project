package test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import main.converter.Record;
import main.exceptions.ValidationException;
import main.services.ConverterService;

/**
 * Tests for ConverterService functionality
 */
@DisplayName("Converter Service Tests")
public class ConverterTests {

    private ConverterService converterService;

    @TempDir
    Path tempDir;

    @BeforeEach
    public void setUp() {
        converterService = new ConverterService();
    }

    @Test
    @DisplayName("Should convert CSV to JSON successfully")
    void testCsvToJsonConversion() throws Exception {
        String csv = """
                id,name,email,phone,address
                1,John Doe,john@example.com,123-456,Main St
                2,Jane Smith,jane@example.com,789-012,Oak Ave
                """;

        Path csvFile = tempDir.resolve("input.csv");
        Path ignoredCsv = Files.writeString(csvFile, csv);

        Path jsonFile = tempDir.resolve("output.json");

        converterService.convert(csvFile.toString(), jsonFile.toString());

        assertTrue(Files.exists(jsonFile));
        String jsonContent = Files.readString(jsonFile);
        assertTrue(jsonContent.contains("John Doe"));
    }

    @Test
    @DisplayName("Should convert JSON to CSV successfully")
    void testJsonToCsvConversion() throws Exception {
        String json = """
                [
                  {"id": "1", "name": "John", "email": "john@example.com"}
                ]
                """;

        Path jsonFile = tempDir.resolve("input.json");
        Path ignoredJson = Files.writeString(jsonFile, json);

        Path csvFile = tempDir.resolve("output.csv");

        converterService.convert(jsonFile.toString(), csvFile.toString());

        assertTrue(Files.exists(csvFile));
        String csvContent = Files.readString(csvFile);
        assertTrue(csvContent.contains("John"));
    }

    @Test
    @DisplayName("Should filter records by field")
    void testFilterRecords() {
        List<Record> records = List.of(
            new Record("1", "John", "john@example.com"),
            new Record("2", "Jane", "jane@example.com")
        );

        List<Record> filtered = converterService.filterRecords(records, "name", "John");

        assertEquals(1, filtered.size());
        assertEquals("John", filtered.get(0).getName());
    }

    @Test
    @DisplayName("Should search records by name")
    void testSearchByName() {
        List<Record> records = List.of(
            new Record("1", "John Doe", "john@example.com"),
            new Record("2", "Jane Smith", "jane@example.com")
        );

        List<Record> results = converterService.search(records, "john");

        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Should throw exception for non-existent input file")
    void testConversionNonExistentFile() {
        Path outputPath = tempDir.resolve("output.csv");

        assertThrows(ValidationException.class, () ->
            converterService.convert("/non/existent/file.csv", outputPath.toString())
        );
    }
}
