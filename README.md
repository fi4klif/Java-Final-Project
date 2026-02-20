# File Converter

Утиліта для конвертації даних: **JSON** ↔ **CSV** ↔ **XML**

## Вимоги

- Java 21+
- Maven 3.9.6+

## Побудова

```bash
mvn clean package
```

Результат: `target/file-converter-all.jar`

## ✅ Тестування

### Unit-тести

```bash
mvn test
```

Очікуваний результат: **10 passed, 0 failures**

### Live Test

**1. Створіть data.csv:**

```csv
id,name,email,phone,address
1,John Doe,john@example.com,123-456-7890,123 Main St
2,Jane Smith,jane@example.com,987-654-3210,456 Oak Ave
```

**2. Конвертуйте:**

```bash
# CSV → JSON
java -jar target/file-converter-all.jar --input data.csv --output output.json

# JSON → XML
java -jar target/file-converter-all.jar --input output.json --output output.xml

# XML → CSV
java -jar target/file-converter-all.jar --input output.xml --output output.csv
```

✅ Очікуваний результат: `Conversion successful!` (3 рази)

## Структура

```
src/main/java/main/
├── Main.java
├── converter/Record.java
├── parsers/          (JsonParser, CsvParser, XmlParser)
├── services/ConverterService.java
└── exceptions/

src/test/java/test/
├── ParserTests.java
└── ConverterTests.java
```

## Використання

```bash
java -jar target/file-converter-all.jar --input <FILE> --output <FILE>
```

Розширення: `.json`, `.csv`, `.xml`

## Залежності

- Jackson (JSON/XML)
- OpenCSV (CSV)
- JUnit 5
- Log4j 2
