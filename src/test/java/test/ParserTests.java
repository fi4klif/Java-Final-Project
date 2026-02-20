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
import main.exceptions.ParseException;
import main.parsers.CsvParser;
import main.parsers.JsonParser;
import main.parsers.XmlParser;

/**
 * Tests for all parser implementations
 */
@DisplayName("Parser Tests")
public class ParserTests {

    private JsonParser jsonParser;
    private CsvParser csvParser;
    private XmlParser xmlParser;

    @TempDir
    Path tempDir;

    @BeforeEach
    public void setUp() {
        jsonParser = new JsonParser();
        csvParser = new CsvParser();
        xmlParser = new XmlParser();
    }

    @Test
    @DisplayName("Should parse valid JSON array")
    void testJsonParseArray() throws Exception {
        String json = """
                [
                  {"id": "1", "name": "John", "email": "john@example.com"},
                  {"id": "2", "name": "Jane", "email": "jane@example.com"}
                ]
                """;

        Path jsonFile = tempDir.resolve("test.json");
        Path ignoredJson = Files.writeString(jsonFile, json);

        List<Record> records = jsonParser.parse(jsonFile.toString());

        assertEquals(2, records.size());
        assertEquals("John", records.get(0).getName());
        assertEquals("jane@example.com", records.get(1).getEmail());
    }

    @Test
    @DisplayName("Should parse valid CSV file")
    void testCsvParse() throws Exception {
        String csv = """
                id,name,email,phone,address
                1,John,john@example.com,123-456,123 Main St
                2,Jane,jane@example.com,789-012,456 Oak Ave
                """;

        Path csvFile = tempDir.resolve("test.csv");
        Path ignoredCsv = Files.writeString(csvFile, csv);

        List<Record> records = csvParser.parse(csvFile.toString());

        assertEquals(2, records.size());
        assertEquals("John", records.get(0).getName());
        assertEquals("456 Oak Ave", records.get(1).getAddress());
    }

    @Test
    @DisplayName("Should parse valid XML file")
    void testXmlParse() throws Exception {
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <records>
                  <record>
                    <id>1</id>
                    <name>John</name>
                    <email>john@example.com</email>
                  </record>
                </records>
                """;

        Path xmlFile = tempDir.resolve("test.xml");
        Path ignoredXml = Files.writeString(xmlFile, xml);

        List<Record> records = xmlParser.parse(xmlFile.toString());

        assertEquals(1, records.size());
        assertEquals("John", records.get(0).getName());
    }

    @Test
    @DisplayName("Should throw exception for non-existent file")
    void testParseNonExistentFile() {
        assertThrows(ParseException.class, () ->
            jsonParser.parse("/non/existent/file.json")
        );
    }

    @Test
    @DisplayName("Should write JSON file correctly")
    void testJsonWrite() throws Exception {
        List<Record> records = List.of(
            new Record("1", "John", "john@example.com")
        );

        Path outputPath = tempDir.resolve("output.json");
        jsonParser.write(records, outputPath.toString());

        assertTrue(Files.exists(outputPath));
        String content = Files.readString(outputPath);
        assertTrue(content.contains("John"));
    }
}
