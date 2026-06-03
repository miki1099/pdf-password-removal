# PDF Password Removal

A simple desktop application that removes password protection from PDF files. Works on macOS and Windows.

## Requirements

- Java 8 or later

## Build

```bash
mvn clean package
```

This produces a self-contained JAR at `target/pdf-password-removal-1.0.jar`.

## Run

```bash
java -jar target/pdf-password-removal-1.0.jar
```

## Usage

1. Click **Browse...** to select a password-protected PDF file.
2. Optionally change the destination path (defaults to `<filename>_unlocked.pdf` in the same directory).
3. Enter the PDF password.
4. Click **Remove Password**.

The unlocked PDF will be saved to the chosen destination.

## Tech Stack

- **Java 8** — Swing for the GUI
- **Apache PDFBox 2.0.27** — PDF manipulation
- **Maven Shade Plugin** — fat JAR packaging
