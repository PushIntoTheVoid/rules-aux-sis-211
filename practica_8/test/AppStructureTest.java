import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;

public class AppStructureTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testAppHasDispatchTable() {
        try {
            Class<?> appClass = App.class;

            // Invoke initializeActions method to populate the maps
            Method initializeActionsMethod = appClass.getDeclaredMethod("initializeActions");
            initializeActionsMethod.setAccessible(true);
            initializeActionsMethod.invoke(null);

            Field mainActionsField = appClass.getDeclaredField("MAIN_ACTIONS");
            mainActionsField.setAccessible(true);
            Map<String, Runnable> mainActions = (Map<String, Runnable>) mainActionsField.get(null);
            assertNotNull(mainActions, "App should declare MAIN_ACTIONS");
            assertFalse(mainActions.isEmpty(), "MAIN_ACTIONS map should not be empty");
            assertTrue(mainActions.containsKey("1"), "MAIN_ACTIONS should contain key '1'");
            assertTrue(mainActions.containsKey("2"), "MAIN_ACTIONS should contain key '2'");

            Field indexActionsField = appClass.getDeclaredField("INDEX_ACTIONS");
            indexActionsField.setAccessible(true);
            Map<String, Runnable> indexActions = (Map<String, Runnable>) indexActionsField.get(null);
            assertNotNull(indexActions, "App should declare INDEX_ACTIONS");
            assertFalse(indexActions.isEmpty(), "INDEX_ACTIONS map should not be empty");
            assertTrue(indexActions.containsKey("1"), "INDEX_ACTIONS should contain key '1'");
            assertTrue(indexActions.containsKey("2"), "INDEX_ACTIONS should contain key '2'");
        } catch (Exception e) {
            fail("App class is missing dispatch table configuration: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAppOptionParsing() {
        try {
            Class<?> appClass = App.class;
            Method parseIntSafeMethod = appClass.getDeclaredMethod("parseIntSafe", String.class);
            parseIntSafeMethod.setAccessible(true);

            // Test valid integer
            Optional<Integer> validResult = (Optional<Integer>) parseIntSafeMethod.invoke(null, " 42 \n");
            assertTrue(validResult.isPresent(), "parseIntSafe should parse valid integer");
            assertEquals(Integer.valueOf(42), validResult.get());

            // Test invalid input
            Optional<Integer> invalidResult = (Optional<Integer>) parseIntSafeMethod.invoke(null, "invalid");
            assertFalse(invalidResult.isPresent(), "parseIntSafe should return empty Optional for invalid input");

            Optional<Integer> emptyResult = (Optional<Integer>) parseIntSafeMethod.invoke(null, "");
            assertFalse(emptyResult.isPresent(), "parseIntSafe should return empty Optional for empty input");
        } catch (Exception e) {
            fail("App class is missing parseIntSafe helper or it is misconfigured: " + e.getMessage());
        }
    }

    @Test
    public void testAppFunctionalDesign() {
        try {
            Class<?> appClass = App.class;
            
            // App should program against interfaces where possible
            Field textProcessorField = appClass.getDeclaredField("textProcessor");
            assertEquals(core.interfaces.ITextProcessor.class, textProcessorField.getType(), 
                    "Field textProcessor should be of interface type ITextProcessor");

            Field indexerField = appClass.getDeclaredField("indexer");
            assertEquals(core.interfaces.IIndexer.class, indexerField.getType(), 
                    "Field indexer should be of interface type IIndexer");

            Field searcherField = appClass.getDeclaredField("searcher");
            assertEquals(core.interfaces.ISearcher.class, searcherField.getType(), 
                    "Field searcher should be of interface type ISearcher");

            Field documentReaderField = appClass.getDeclaredField("documentReader");
            assertEquals(core.interfaces.IDocumentReader.class, documentReaderField.getType(), 
                    "Field documentReader should be of interface type IDocumentReader");

            Field currentRankerField = appClass.getDeclaredField("currentRanker");
            assertEquals(core.interfaces.IRanker.class, currentRankerField.getType(), 
                    "Field currentRanker should be of interface type IRanker");
        } catch (Exception e) {
            fail("App class is missing expected functional service fields: " + e.getMessage());
        }
    }
}
