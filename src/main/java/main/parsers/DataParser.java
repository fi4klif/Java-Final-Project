package main.parsers;

import main.converter.Record;
import main.exceptions.ParseException;
import java.util.List;

/**
 * Generic parser interface for different file formats
 */
public interface DataParser {
    /**
     * Parse file and return list of records
     */
    List<Record> parse(String filePath) throws ParseException;

    /**
     * Write records to file
     */
    void write(List<Record> records, String outputPath) throws ParseException;

    /**
     * Get supported file extension
     */
    String getFileExtension();
}
