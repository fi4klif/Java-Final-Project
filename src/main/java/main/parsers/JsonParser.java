package main.parsers;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

import main.converter.Record;
import main.exceptions.ParseException;

/**
 * JSON parser implementation
 */
public class JsonParser implements DataParser {
    private final ObjectMapper objectMapper;

    public JsonParser() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<Record> parse(String filePath) throws ParseException {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new ParseException("File not found: " + filePath);
            }

            if (file.length() == 0) {
                throw new ParseException("File is empty: " + filePath);
            }

            String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
            if (content.trim().startsWith("[")) {
                Record[] records = objectMapper.readValue(file, Record[].class);
                return Arrays.asList(records);
            } else {
                Record record = objectMapper.readValue(file, Record.class);
                return Arrays.asList(record);
            }
        } catch (ParseException e) {
            throw e;
        } catch (IOException e) {
            throw new ParseException("Error parsing JSON file: " + e.getMessage(), e);
        }
    }

    @Override
    public void write(List<Record> records, String outputPath) throws ParseException {
        try {
            File outputFile = new File(outputPath);
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created && !parentDir.exists()) {
                    throw new ParseException("Failed to create parent directories for: " + outputPath);
                }
            }

            if (records.size() == 1) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, records.get(0));
            } else {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, records);
            }
        } catch (IOException e) {
            throw new ParseException("Error writing to JSON file: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFileExtension() {
        return "json";
    }
}
