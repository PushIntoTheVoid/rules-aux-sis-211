import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;
import core.interfaces.IDocument;
import core.models.Document;
import core.models.TextProcessor;
import indexing.HashTableIndexer;

public class HashTableIndexerTest {

    @Test
    public void testIndexDocument() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);

        Document doc1 = new Document("doc1", "Java Programming", "This is about Java programming.", "path1", null);
        Document doc2 = new Document("doc2", "Python Code", "Python code and scripts.", "path2", null);

        indexer.indexDocument(doc1);
        assertEquals(1, indexer.getDocumentCount());
        
        indexer.indexDocument(doc2);
        assertEquals(2, indexer.getDocumentCount());

        // Find document
        assertTrue(indexer.findDocument("doc1").isPresent());
        assertEquals("Java Programming", indexer.findDocument("doc1").get().getTitle());

        // Test term indexing
        Map<String, Set<String>> index = indexer.getIndex();
        assertTrue(index.containsKey("java"), "Index should contain term 'java'");
        assertTrue(index.get("java").contains("doc1"), "'java' should map to doc1");
        
        assertTrue(index.containsKey("python"), "Index should contain term 'python'");
        assertTrue(index.get("python").contains("doc2"), "'python' should map to doc2");

        // Test re-indexing (same document ID with new content)
        Document doc1Updated = new Document("doc1", "Java Streams", "New java content with streams.", "path1", null);
        indexer.indexDocument(doc1Updated);
        assertEquals(2, indexer.getDocumentCount(), "Count should remain 2 after re-indexing");
        
        // Old terms like "programming" should be removed if not present in the new content
        // Let's verify that
        assertFalse(indexer.getIndex().getOrDefault("programming", Set.of()).contains("doc1"), 
                "Old terms of doc1 should be removed from index");
    }

    @Test
    public void testRemoveDocument() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);

        Document doc1 = new Document("doc1", "Hello World", "Hello test world.", "path1", null);
        Document doc2 = new Document("doc2", "Java World", "Java programming world.", "path2", null);

        indexer.indexDocument(doc1);
        indexer.indexDocument(doc2);

        // Remove doc1
        indexer.removeDocument("doc1");
        assertEquals(1, indexer.getDocumentCount());
        assertFalse(indexer.findDocument("doc1").isPresent());

        // Term "hello" was only in doc1, so it should be completely removed from the index
        assertFalse(indexer.getIndex().containsKey("hello"), "Term 'hello' should be cleaned up from the index");

        // Term "world" is still in doc2, so it should remain
        assertTrue(indexer.getIndex().containsKey("world"), "Term 'world' should remain in the index");
        assertTrue(indexer.getIndex().get("world").contains("doc2"));
        assertFalse(indexer.getIndex().get("world").contains("doc1"));
    }

    @Test
    public void testClearAndViews() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);

        Document doc1 = new Document("doc1", "Clean Code", "Clean code practices.", "path1", null);
        indexer.indexDocument(doc1);

        Map<String, Set<String>> indexView = indexer.getIndex();
        Map<String, IDocument> docsView = indexer.getDocuments();

        // Verify they are unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> {
            indexView.put("newterm", Set.of("doc1"));
        });
        assertThrows(UnsupportedOperationException.class, () -> {
            docsView.put("doc2", doc1);
        });

        // Test clear
        indexer.clear();
        assertEquals(0, indexer.getDocumentCount());
        assertEquals(0, indexer.getTermCount());
        assertTrue(indexer.getIndex().isEmpty());
        assertTrue(indexer.getDocuments().isEmpty());
    }
}
