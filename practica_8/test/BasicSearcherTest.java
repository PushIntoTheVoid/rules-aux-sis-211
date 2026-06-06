import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import core.interfaces.IDocument;
import core.models.Document;
import core.models.SearchResult;
import core.models.TextProcessor;
import indexing.HashTableIndexer;
import ranking.TermFrequencyRanker;
import search.BasicSearcher;

public class BasicSearcherTest {

    @Test
    public void testSearchQuery() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);
        TermFrequencyRanker ranker = new TermFrequencyRanker(processor);
        BasicSearcher searcher = new BasicSearcher(indexer, ranker, processor);

        Document doc1 = new Document("doc1", "Java Programming", "Learn java streams and functional programming.", "path1", null);
        Document doc2 = new Document("doc2", "Python Programming", "Learn python scripting and data analysis.", "path2", null);
        Document doc3 = new Document("doc3", "Cpp Guide", "Cpp templates and systems.", "path3", null);

        indexer.indexDocument(doc1);
        indexer.indexDocument(doc2);
        indexer.indexDocument(doc3);

        // Search for "java"
        List<SearchResult> results = searcher.search("java");
        assertEquals(1, results.size(), "Only doc1 contains 'java'");
        assertEquals("doc1", results.get(0).document().getId());
        assertEquals(List.of("java"), results.get(0).matchedTerms());

        // Search for "programming"
        List<SearchResult> resultsProg = searcher.search("programming");
        assertEquals(2, resultsProg.size(), "doc1 and doc2 contain 'programming'");
        // Both doc1 and doc2 contain "programming" twice (once in title, once in content)
        // Score for both should be 2. Let's verify they both are returned.
        assertTrue(resultsProg.stream().anyMatch(r -> r.document().getId().equals("doc1")));
        assertTrue(resultsProg.stream().anyMatch(r -> r.document().getId().equals("doc2")));
    }

    @Test
    public void testSearchLimit() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);
        TermFrequencyRanker ranker = new TermFrequencyRanker(processor);
        BasicSearcher searcher = new BasicSearcher(indexer, ranker, processor);

        Document doc1 = new Document("doc1", "Java 1", "Java code.", "path1", null);
        Document doc2 = new Document("doc2", "Java 2", "Java code.", "path2", null);
        Document doc3 = new Document("doc3", "Java 3", "Java code.", "path3", null);

        indexer.indexDocument(doc1);
        indexer.indexDocument(doc2);
        indexer.indexDocument(doc3);

        // Search with limit = 2
        List<SearchResult> results = searcher.search("java", 2);
        assertEquals(2, results.size(), "Should be limited to 2 results");
    }

    @Test
    public void testMatchedTermsAndScores() {
        TextProcessor processor = new TextProcessor();
        HashTableIndexer indexer = new HashTableIndexer(processor);
        TermFrequencyRanker ranker = new TermFrequencyRanker(processor);
        BasicSearcher searcher = new BasicSearcher(indexer, ranker, processor);

        Document doc1 = new Document("doc1", "Java Language", "Java is neat.", "path1", null);
        indexer.indexDocument(doc1);

        // Query with stop words and mixed case
        List<SearchResult> results = searcher.search("The Java language!");
        assertFalse(results.isEmpty());
        SearchResult result = results.get(0);
        
        // Coincidences: "java", "language" ("the" is a stop word)
        assertTrue(result.matchedTerms().contains("java"));
        assertTrue(result.matchedTerms().contains("language"));
        assertFalse(result.matchedTerms().contains("the"));
        
        // Term frequency score: "java" appears 2 times, "language" 1 time. Total = 3.
        assertEquals(3.0, result.score(), 0.001);
    }
}
