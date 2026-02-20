package main.services;

import main.converter.Record;
import main.exceptions.ParseException;
import main.exceptions.ValidationException;
import main.parsers.CsvParser;
import main.parsers.DataParser;
import main.parsers.JsonParser;
import main.parsers.XmlParser;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for converting between different file formats
 */
public class ConverterService {
    private final Map<String, DataParser> parsers;

    public ConverterService() {
        this.parsers = new HashMap<>();
        this.parsers.put("json", new JsonParser());
        this.parsers.put("csv", new CsvParser());
        this.parsers.put("xml", new XmlParser());
    }

    /**
     * Convert file from one format to another
     */
    public void convert(String inputFile, String outputFile) throws ParseException, ValidationException {
        validateFile(inputFile);

        String inputExtension = getFileExtension(inputFile);
        String outputExtension = getFileExtension(outputFile);

        DataParser inputParser = parsers.get(inputExtension.toLowerCase());
        DataParser outputParser = parsers.get(outputExtension.toLowerCase());

        if (inputParser == null) {
            throw new ValidationException("Unsupported input format: " + inputExtension);
        }
        if (outputParser == null) {
            throw new ValidationException("Unsupported output format: " + outputExtension);
        }

        List<Record> records = inputParser.parse(inputFile);
        outputParser.write(records, outputFile);
    }

    /**
     * Get records from file
     */
    public List<Record> readFile(String filePath) throws ParseException, ValidationException {
        validateFile(filePath);
        String extension = getFileExtension(filePath).toLowerCase();

        DataParser parser = parsers.get(extension);
        if (parser == null) {
            throw new ValidationException("Unsupported file format: " + extension);
        }

        return parser.parse(filePath);
    }

    /**
     * Write records to file
     */
    public void writeFile(List<Record> records, String outputPath) throws ParseException, ValidationException {
        if (records == null || records.isEmpty()) {
            throw new ValidationException("No records to write");
        }

        String extension = getFileExtension(outputPath).toLowerCase();
        DataParser parser = parsers.get(extension);

        if (parser == null) {
            throw new ValidationException("Unsupported output format: " + extension);
        }

        parser.write(records, outputPath);
    }

    /**
     * Filter records by criteria
     */
    public List<Record> filterRecords(List<Record> records, String fieldName, String value) {
        return records.stream()
                .filter(record -> matchesFilter(record, fieldName, value))
                .collect(Collectors.toList());
    }

    /**
     * Search records by name or email
     */
    public List<Record> search(List<Record> records, String query) {
        String lowerQuery = query.toLowerCase();
        return records.stream()
                .filter(record ->
                    (record.getName() != null && record.getName().toLowerCase().contains(lowerQuery)) ||
                    (record.getEmail() != null && record.getEmail().toLowerCase().contains(lowerQuery))
                )
                .collect(Collectors.toList());
    }

    /**
     * Validate file existence and format
     */
    private void validateFile(String filePath) throws ValidationException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new ValidationException("File not found: " + filePath);
        }

        String extension = getFileExtension(filePath).toLowerCase();
        if (!parsers.containsKey(extension)) {
            throw new ValidationException("Unsupported file format: " + extension);
        }
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filePath) {
        int lastDot = filePath.lastIndexOf(".");
        if (lastDot > 0 && lastDot < filePath.length() - 1) {
            return filePath.substring(lastDot + 1);
        }
        throw new IllegalArgumentException("No file extension found in: " + filePath);
    }

    /**
     * Check if record matches filter criteria
     */
    private boolean matchesFilter(Record record, String fieldName, String value) {
        if (value == null) return true;

        return switch (fieldName.toLowerCase()) {
            case "id" -> value.equals(record.getId());
            case "name" -> value.equalsIgnoreCase(record.getName());
            case "email" -> value.equalsIgnoreCase(record.getEmail());
            case "phone" -> value.equals(record.getPhone());
            case "address" -> value.equalsIgnoreCase(record.getAddress());
            default -> false;
        };
    }
}
