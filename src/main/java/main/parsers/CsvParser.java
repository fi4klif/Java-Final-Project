package main.parsers;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;

import main.converter.Record;
import main.exceptions.ParseException;

/**
 * CSV parser implementation
 */
public class CsvParser implements DataParser {

    @Override
    public List<Record> parse(String filePath) throws ParseException {
        List<Record> records = new ArrayList<>();
        String[] header = null;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] line;
            int lineIndex = 0;

            while ((line = reader.readNext()) != null) {
                lineIndex++;
                if (lineIndex == 1) {
                    header = line;
                    continue;
                }

                if (header == null) {
                    throw new ParseException("CSV file has no header");
                }

                if (line.length == 0) {
                    continue;
                }

                Record record = new Record();
                for (int i = 0; i < header.length && i < line.length; i++) {
                    String headerName = header[i].trim().toLowerCase();
                    String value = line[i].trim();

                    switch (headerName) {
                        case "id" -> record.setId(value);
                        case "name" -> record.setName(value);
                        case "email" -> record.setEmail(value);
                        case "phone" -> record.setPhone(value);
                        case "address" -> record.setAddress(value);
                    }
                }

                records.add(record);
            }

            if (records.isEmpty()) {
                throw new ParseException("CSV file contains no data records");
            }

            return records;

        } catch (ParseException e) {
            throw e;
        } catch (Exception e) {
            throw new ParseException("Error parsing CSV file: " + e.getMessage(), e);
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

            try (CSVWriter writer = new CSVWriter(new FileWriter(outputPath))) {
                writer.writeNext(new String[]{"id", "name", "email", "phone", "address"});
                for (Record record : records) {
                    writer.writeNext(new String[]{
                            record.getId() != null ? record.getId() : "",
                            record.getName() != null ? record.getName() : "",
                            record.getEmail() != null ? record.getEmail() : "",
                            record.getPhone() != null ? record.getPhone() : "",
                            record.getAddress() != null ? record.getAddress() : ""
                    });
                }
            }
        } catch (Exception e) {
            throw new ParseException("Error writing to CSV file: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFileExtension() {
        return "csv";
    }
}
