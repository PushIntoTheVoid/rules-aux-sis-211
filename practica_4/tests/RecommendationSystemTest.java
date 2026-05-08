
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

public class RecommendationSystemTest {

    @Test
    public void basicRecommendationTest() {
        RecommendationSystem sistema = new RecommendationSystem();

        Course c1 = new Course("Java");
        c1.agregarTema("programming");
        sistema.agregarCourse(c1);

        Student est = new Student("Test");
        est.agregarInteres("programming");

        List<Course> recommended = sistema.recomendar(est);

        assertFalse(recommended.isEmpty(), "There must be at least one recommendation.");
        assertEquals("Java", recommended.get(0).name);
    }

    @Test
    public void testNoMatches() {
        RecommendationSystem sistema = new RecommendationSystem();
        Course c1 = new Course("Kitchen");
        c1.agregarTema("recipes");
        sistema.agregarCourse(c1);

        Student est = new Student("Programmer");
        est.agregarInteres("java");

        List<Course> recommended = sistema.recomendar(est);
        assertTrue(recommended.isEmpty(), "There shouldn't be recommendations if there's no agreement.");
    }
}