
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.List;

public class RecommendationSystemRankingTest {

    @Test
    public void testOrderOfRecommendation() {
        RecommendationSystem recommendationSystem = new RecommendationSystem();

        Course cFull = new Course("Complete Development");
        cFull.agregarTema("programming");
        cFull.agregarTema("ai");

        Course cPartial = new Course("AI only");
        cPartial.agregarTema("ai");

        recommendationSystem.agregarCourse(cFull);
        recommendationSystem.agregarCourse(cPartial);

        Student est = new Student("Kevin");
        est.agregarInteres("programming");
        est.agregarInteres("ai");

        List<Course> recommended = recommendationSystem.recomendar(est);

        assertEquals("Complete Development", recommended.get(0).name,
                "El curso con mas coincidencias debe aparecer primero");
        assertEquals(2, recommended.size(), "Debe recomendar ambos cursos");
    }

    @Test
    public void testPersistenceInHistory() {
        RecommendationSystem recommendationSystem = new RecommendationSystem();
        Course c1 = new Course("Java");
        c1.agregarTema("coding");
        recommendationSystem.agregarCourse(c1);

        Student est = new Student("Luna");
        est.agregarInteres("coding");

        recommendationSystem.recomendar(est);

        assertTrue(recommendationSystem.historial.containsKey("Luna"),
                "The record must contain the student's name");
        assertEquals(1, recommendationSystem.historial.get("Luna").size(),
                "The history should contain a list of recommended courses.");
    }
}