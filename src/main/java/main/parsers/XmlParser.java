package main.parsers;

import java.io.File;
import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import main.converter.Record;
import main.exceptions.ParseException;

/**
 * XML parser implementation
 */
public class XmlParser implements DataParser {
    private final XmlMapper xmlMapper;

    public XmlParser() {
        this.xmlMapper = new XmlMapper();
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

            XmlRecordsWrapper wrapper = xmlMapper.readValue(file, XmlRecordsWrapper.class);

            if (wrapper.records == null || wrapper.records.isEmpty()) {
                throw new ParseException("XML file contains no records");
            }

            return wrapper.records;

        } catch (ParseException e) {
            throw e;
        } catch (IOException e) {
            throw new ParseException("Error parsing XML file: " + e.getMessage(), e);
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

            XmlRecordsWrapper wrapper = new XmlRecordsWrapper(records);
            xmlMapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, wrapper);

        } catch (IOException e) {
            throw new ParseException("Error writing to XML file: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFileExtension() {
        return "xml";
    }

    @JacksonXmlRootElement(localName = "records")
    static class XmlRecordsWrapper {
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "record")
        public List<Record> records;

        public XmlRecordsWrapper() {
        }

        public XmlRecordsWrapper(List<Record> records) {
            this.records = records;
        }
    }
}
