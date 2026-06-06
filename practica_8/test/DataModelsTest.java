import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.stream.Stream;

import core.interfaces.IDocument;
import core.models.Document;
import core.models.SearchResult;
import core.models.TextProcessor;

public class DataModelsTest {

    @Test
    public void testDocumentRecord() {
        Document doc = Document.of("Java Streams", "Learn stream programming with Java 17", "/docs/streams.txt");
        
        assertTrue(doc instanceof IDocument, "Document must implement IDocument");
        assertNotNull(doc.id(), "ID should be generated");
        assertEquals("Java Streams", doc.title(), "Title should match");
        assertEquals("Learn stream programming with Java 17", doc.content(), "Content should match");
        assertEquals("/docs/streams.txt", doc.filePath(), "FilePath should match");
        assertNotNull(doc.indexedAt(), "indexedAt should not be null");

        // Test interface getters
        assertEquals(doc.id(), doc.getId());
        assertEquals(doc.title(), doc.getTitle());
        assertEquals(doc.content(), doc.getContent());
        assertEquals(doc.filePath(), doc.getFilePath());
    }

    @Test
    public void testSearchResultRecord() {
        Document doc1 = Document.of("Title 1", "Content 1", "path1");
        Document doc2 = Document.of("Title 2", "Content 2", "path2");

        SearchResult res1 = new SearchResult(doc1, 0.5, List.of("java"));
        SearchResult res2 = new SearchResult(doc2, 0.8, List.of("java", "streams"));

        assertEquals(doc1, res1.document());
        assertEquals(0.5, res1.score());
        assertEquals(List.of("java"), res1.matchedTerms());

        // Test ordering
        assertTrue(res2.compareTo(res1) < 0, "res2 (0.8) should be before res1 (0.5) in descending order");
        assertEquals(0, res1.compareTo(res1));
    }

    @Test
    public void testTextProcessor() {
        TextProcessor processor = new TextProcessor();

        // Test normalize
        assertEquals("hello", processor.normalize("  HELLO   "));

        // Test tokenize (should split words and lowercase, ignoring non-word punctuation)
        Stream<String> tokens = processor.tokenize("Hello, World! Java 17 streams.");
        List<String> tokenList = tokens.toList();
        assertTrue(tokenList.contains("hello"));
        assertTrue(tokenList.contains("world"));
        assertTrue(tokenList.contains("java"));
        assertTrue(tokenList.contains("17"));
        assertTrue(tokenList.contains("streams"));
        // Short tokens like "a" or punctuation should be ignored (token length > 1)
        assertFalse(tokenList.contains(","));

        // Test removeStopWords
        Stream<String> words = Stream.of("hello", "the", "world", "and", "java");
        List<String> cleanWords = processor.removeStopWords(words).toList();
        assertTrue(cleanWords.contains("hello"));
        assertFalse(cleanWords.contains("the"));
        assertTrue(cleanWords.contains("world"));
        assertFalse(cleanWords.contains("and"));
        assertTrue(cleanWords.contains("java"));

        // Test process (full pipeline)
        List<String> processed = processor.process("The Java 17 streams are awesome!");
        assertTrue(processed.contains("java"));
        assertTrue(processed.contains("17"));
        assertTrue(processed.contains("streams"));
        assertTrue(processed.contains("awesome"));
        // Stop words removed
        assertFalse(processed.contains("the"));
        assertFalse(processed.contains("are"));
    }
}
