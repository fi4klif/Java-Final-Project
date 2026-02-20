package main;

import main.exceptions.ParseException;
import main.exceptions.ValidationException;
import main.services.ConverterService;

/**
 * Main entry point for the File Converter application
 */
public class Main {
    private static final ConverterService converterService = new ConverterService();

    public static void main(String[] args) {
        try {
            if (args.length == 0 || containsHelp(args)) {
                printHelp();
                System.exit(0);
            }

            if (args.length < 2) {
                System.err.println("Error: Missing required arguments --input and --output");
                printHelp();
                System.exit(1);
            }

            String inputFile = null;
            String outputFile = null;

            // Parse command line arguments
            for (int i = 0; i < args.length - 1; i++) {
                if (args[i].equals("--input")) {
                    inputFile = args[i + 1];
                } else if (args[i].equals("--output")) {
                    outputFile = args[i + 1];
                }
            }

            if (inputFile == null || outputFile == null) {
                System.err.println("Error: Missing required arguments --input or --output");
                printHelp();
                System.exit(1);
            }

            // Perform conversion
            System.out.println("Converting: " + inputFile + " -> " + outputFile);
            converterService.convert(inputFile, outputFile);
            System.out.println("✓ Conversion successful!");
            System.exit(0);

        } catch (ValidationException e) {
            System.err.println("Validation Error: " + e.getMessage());
            System.exit(1);
        } catch (ParseException e) {
            System.err.println("Parse Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
          System.err.println("Error: " + e.getMessage());
          System.exit(1);
        }
    }

    /**
     * Check if help flag is present
     */
    private static boolean containsHelp(String[] args) {
        for (String arg : args) {
            if (arg.equals("--help") || arg.equals("-h")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Print help message
     */
    private static void printHelp() {
        System.out.println("""
                ╔═══════════════════════════════════════════════════════════╗
                ║           File Converter - Multi-Format Support           ║
                ║  Convert between JSON, CSV, and XML formats seamlessly    ║
                ╚═══════════════════════════════════════════════════════════╝
                
                USAGE:
                  java -jar file-converter-all.jar --input <FILE> --output <FILE> [--help]
                
                OPTIONS:
                  --input <FILE>    Path to the input file (required)
                  --output <FILE>   Path to the output file (required)
                  --help, -h        Show this help message and exit
                
                SUPPORTED FORMATS:
                  • JSON (.json) - Array of objects or single object
                  • CSV (.csv)   - Comma-separated values with header
                  • XML (.xml)   - Records wrapped in root element
                
                EXAMPLES:
                  Convert CSV to JSON:
                    java -jar file-converter-all.jar --input data.csv --output data.json
                  
                  Convert JSON to XML:
                    java -jar file-converter-all.jar --input data.json --output data.xml
                  
                  Convert XML to CSV:
                    java -jar file-converter-all.jar --input data.xml --output data.csv
                
                SUPPORTED FIELDS:
                  • id      - Unique identifier
                  • name    - Person or record name
                  • email   - Email address
                  • phone   - Phone number
                  • address - Physical address
                
                LIMITATIONS:
                  • Only flat data structures are supported
                  • Nested objects/arrays will cause errors
                  • All values are treated as strings
                
                ERROR MESSAGES:
                  • "File not found"        - Input file doesn't exist
                  • "Unsupported format"    - File extension not supported
                  • "Nested structures"     - JSON contains nested objects
                  • "CSV file has no header" - CSV missing header row
                """);
    }
}
