import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import core.interfaces.IDocument;
import io.FileDocumentReader;

public class FileDocumentReaderTest {

    @TempDir
    Path tempDir;

    @Test
    public void testReadSingleDocument() throws IOException {
        FileDocumentReader reader = new FileDocumentReader();

        Path docPath = tempDir.resolve("doc1.txt");
        Files.writeString(docPath, "Sample file content for testing.");

        IDocument doc = reader.readDocument(docPath.toString());
        assertEquals("doc1.txt", doc.getTitle());
        assertEquals("Sample file content for testing.", doc.getContent());
        assertEquals(docPath.toString(), doc.getFilePath());

        // Test non-existent file
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readDocument(tempDir.resolve("non_existent.txt").toString());
        });
    }

    @Test
    public void testReadDirectory() throws IOException {
        FileDocumentReader reader = new FileDocumentReader();

        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.md");
        Path file3 = tempDir.resolve("file3.pdf");
        
        Files.writeString(file1, "Content of file 1");
        Files.writeString(file2, "Content of file 2");
        Files.writeString(file3, "Content of file 3");

        try (Stream<IDocument> docsStream = reader.readDocuments(tempDir.toString())) {
            List<IDocument> docs = docsStream.toList();
            assertEquals(3, docs.size(), "Should have read 3 files");
            assertTrue(docs.stream().anyMatch(d -> d.getTitle().equals("file1.txt")));
            assertTrue(docs.stream().anyMatch(d -> d.getTitle().equals("file2.md")));
            assertTrue(docs.stream().anyMatch(d -> d.getTitle().equals("file3.pdf")));
        }

        // Test non-existent directory
        assertThrows(IllegalArgumentException.class, () -> {
            reader.readDocuments(tempDir.resolve("non_existent_folder").toString());
        });
    }

    @Test
    public void testSupportedExtensions() throws IOException {
        FileDocumentReader reader = new FileDocumentReader();

        Path allowedTxt = tempDir.resolve("doc.txt");
        Path allowedCsv = tempDir.resolve("data.csv");
        Path forbiddenPng = tempDir.resolve("image.png");
        Path forbiddenJava = tempDir.resolve("Code.java");

        Files.writeString(allowedTxt, "Text content");
        Files.writeString(allowedCsv, "CSV content");
        Files.writeString(forbiddenPng, "Binary PNG content");
        Files.writeString(forbiddenJava, "Java code content");

        try (Stream<IDocument> docsStream = reader.readDocuments(tempDir.toString())) {
            List<IDocument> docs = docsStream.toList();
            assertEquals(2, docs.size(), "Only allowed extensions should be read");
            assertTrue(docs.stream().anyMatch(d -> d.getTitle().equals("doc.txt")));
            assertTrue(docs.stream().anyMatch(d -> d.getTitle().equals("data.csv")));
            assertFalse(docs.stream().anyMatch(d -> d.getTitle().equals("image.png")));
            assertFalse(docs.stream().anyMatch(d -> d.getTitle().equals("Code.java")));
        }
    }
}
