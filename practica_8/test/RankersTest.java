import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import core.models.Document;
import core.models.TextProcessor;
import ranking.TermFrequencyRanker;
import ranking.TfIdfRanker;

public class RankersTest {

    @Test
    public void testTermFrequencyRanker() {
        TextProcessor processor = new TextProcessor();
        TermFrequencyRanker ranker = new TermFrequencyRanker(processor);

        Document doc = new Document("doc1", "Java Programming", "Java is a popular language. Programming in Java is fun.", "path1", null);
        // Processed doc terms: java, programming, java, popular, language, programming, java, fun (ignoring stop words like "is", "a", "in")
        
        List<String> queryTerms = List.of("java", "programming");
        
        // Let's calculate the score using TermFrequencyRanker.
        // Frequencies of "java" in doc: 3 times ("Java" in title + 2 "Java" in content)
        // Frequencies of "programming" in doc: 2 times ("Programming" in title + "Programming" in content)
        // Expected score: 3 + 2 = 5
        
        double score = ranker.calculateScore(doc, queryTerms, Map.of());
        assertEquals(5.0, score, 0.001);
    }

    @Test
    public void testTfIdfRanker() {
        TextProcessor processor = new TextProcessor();
        TfIdfRanker ranker = new TfIdfRanker(processor);

        // Setup an index representing a corpus of 3 documents (doc1, doc2, doc3)
        Map<String, Set<String>> index = Map.of(
            "java", Set.of("doc1"),
            "python", Set.of("doc2"),
            "programming", Set.of("doc1", "doc2"),
            "cpp", Set.of("doc3")
        );

        Document doc1 = new Document("doc1", "Java Programming", "Java content.", "path1", null);
        // Processed doc1 terms: [java, programming, java] (Title: Java Programming -> java, programming. Content: Java content -> java. "content" is a stop word? Let's check TextProcessor STOP_WORDS. "content" is NOT in STOP_WORDS! So processed doc1 terms: [java, programming, java, content].)
        // Let's trace frequencies of doc1 terms:
        // "java" count: 3 (Title: Java. Content: Java, content. Wait, title: Java Programming -> "java", "programming". Content: "Java", "content". So "java" appears 2 times, "programming" 1 time, "content" 1 time).
        // Let's verify by manual calculation.
        // "java" count = 2.
        // "programming" count = 1.
        
        // Let's query: ["java", "programming"]
        // For "java": TF = 2. DF = 1 (doc1). Total docs N = 3 (doc1, doc2, doc3).
        // IDF("java") = ln(3 / (1 + 1)) = ln(1.5) = 0.4054651081081644
        // TF-IDF("java") = 2 * ln(1.5) = 0.8109302162163288
        
        // For "programming": TF = 1. DF = 2 (doc1, doc2).
        // IDF("programming") = ln(3 / (1 + 2)) = ln(1.0) = 0.0
        // TF-IDF("programming") = 1 * 0.0 = 0.0
        
        // Expected total score = 0.8109302162163288 + 0.0 = 0.8109302162163288
        
        double score = ranker.calculateScore(doc1, List.of("java", "programming"), index);
        assertEquals(0.8109302162163288, score, 0.001);
    }
}
