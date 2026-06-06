import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import core.interfaces.*;

public class AllCompleteInterfacesTest {

    @Test
    public void testIDocumentInterface() {
        Class<?> clazz = IDocument.class;
        assertTrue(clazz.isInterface(), "IDocument must be an interface");
        try {
            assertNotNull(clazz.getMethod("getId"), "IDocument should have getId()");
            assertEquals(String.class, clazz.getMethod("getId").getReturnType());

            assertNotNull(clazz.getMethod("getTitle"), "IDocument should have getTitle()");
            assertEquals(String.class, clazz.getMethod("getTitle").getReturnType());

            assertNotNull(clazz.getMethod("getContent"), "IDocument should have getContent()");
            assertEquals(String.class, clazz.getMethod("getContent").getReturnType());

            assertNotNull(clazz.getMethod("getFilePath"), "IDocument should have getFilePath()");
            assertEquals(String.class, clazz.getMethod("getFilePath").getReturnType());

            assertNotNull(clazz.getMethod("indexedAt"), "IDocument should have indexedAt()");
            assertEquals(LocalDateTime.class, clazz.getMethod("indexedAt").getReturnType());
        } catch (NoSuchMethodException e) {
            fail("IDocument is missing expected methods: " + e.getMessage());
        }
    }

    @Test
    public void testIDocumentReaderInterface() {
        Class<?> clazz = IDocumentReader.class;
        assertTrue(clazz.isInterface(), "IDocumentReader must be an interface");
        try {
            assertNotNull(clazz.getMethod("readDocument", String.class), "IDocumentReader should have readDocument(String)");
            assertEquals(IDocument.class, clazz.getMethod("readDocument", String.class).getReturnType());

            assertNotNull(clazz.getMethod("readDocuments", String.class), "IDocumentReader should have readDocuments(String)");
            assertEquals(Stream.class, clazz.getMethod("readDocuments", String.class).getReturnType());
        } catch (NoSuchMethodException e) {
            fail("IDocumentReader is missing expected methods: " + e.getMessage());
        }
    }

    @Test
    public void testIIndexerInterface() {
        Class<?> clazz = IIndexer.class;
        assertTrue(clazz.isInterface(), "IIndexer must be an interface");
        try {
            assertNotNull(clazz.getMethod("indexDocument", IDocument.class));
            assertEquals(void.class, clazz.getMethod("indexDocument", IDocument.class).getReturnType());

            assertNotNull(clazz.getMethod("removeDocument", String.class));
            assertEquals(void.class, clazz.getMethod("removeDocument", String.class).getReturnType());

            assertNotNull(clazz.getMethod("clear"));
            assertEquals(void.class, clazz.getMethod("clear").getReturnType());

            assertNotNull(clazz.getMethod("getIndex"));
            assertEquals(Map.class, clazz.getMethod("getIndex").getReturnType());

            assertNotNull(clazz.getMethod("getDocuments"));
            assertEquals(Map.class, clazz.getMethod("getDocuments").getReturnType());

            assertNotNull(clazz.getMethod("findDocument", String.class));
            assertEquals(Optional.class, clazz.getMethod("findDocument", String.class).getReturnType());

            assertNotNull(clazz.getMethod("getDocumentCount"));
            assertEquals(int.class, clazz.getMethod("getDocumentCount").getReturnType());

            assertNotNull(clazz.getMethod("getTermCount"));
            assertEquals(int.class, clazz.getMethod("getTermCount").getReturnType());
        } catch (NoSuchMethodException e) {
            fail("IIndexer is missing expected methods: " + e.getMessage());
        }
    }

    @Test
    public void testIRankerInterface() {
        Class<?> clazz = IRanker.class;
        assertTrue(clazz.isInterface(), "IRanker must be an interface");
        assertNotNull(clazz.getAnnotation(FunctionalInterface.class), "IRanker should be annotated with @FunctionalInterface");
        try {
            assertNotNull(clazz.getMethod("calculateScore", IDocument.class, List.class, Map.class));
            assertEquals(double.class, clazz.getMethod("calculateScore", IDocument.class, List.class, Map.class).getReturnType());

            assertNotNull(clazz.getMethod("getName"));
            assertEquals(String.class, clazz.getMethod("getName").getReturnType());

            assertNotNull(clazz.getMethod("getDescription"));
            assertEquals(String.class, clazz.getMethod("getDescription").getReturnType());
        } catch (NoSuchMethodException e) {
            fail("IRanker is missing expected methods: " + e.getMessage());
        }
    }

    @Test
    public void testISearcherInterface() {
        Class<?> clazz = ISearcher.class;
        assertTrue(clazz.isInterface(), "ISearcher must be an interface");
        try {
            assertNotNull(clazz.getMethod("search", String.class));
            assertEquals(List.class, clazz.getMethod("search", String.class).getReturnType());

            assertNotNull(clazz.getMethod("search", String.class, int.class));
            assertEquals(List.class, clazz.getMethod("search", String.class, int.class).getReturnType());
        } catch (NoSuchMethodException e) {
            fail("ISearcher is missing expected methods: " + e.getMessage());
        }
    }

    @Test
    public void testITextProcessorInterface() {
        Class<?> clazz = ITextProcessor.class;
        assertTrue(clazz.isInterface(), "ITextProcessor must be an interface");
        try {
            assertNotNull(clazz.getMethod("tokenize", String.class));
            assertEquals(Stream.class, clazz.getMethod("tokenize", String.class).getReturnType());

            assertNotNull(clazz.getMethod("normalize", String.class));
            assertEquals(String.class, clazz.getMethod("normalize", String.class).getReturnType());

            assertNotNull(clazz.getMethod("removeStopWords", Stream.class));
            assertEquals(Stream.class, clazz.getMethod("removeStopWords", Stream.class).getReturnType());

            assertNotNull(clazz.getMethod("process", String.class));
            assertEquals(List.class, clazz.getMethod("process", String.class).getReturnType());
        } catch (NoSuchMethodException e) {
            fail("ITextProcessor is missing expected methods: " + e.getMessage());
        }
    }
}