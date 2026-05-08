import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.engine.TestExecutionResult;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.HashMap;
import java.util.Map;

public class Grader {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(CharacterTest.class),
                        selectClass(ArcherTest.class),
                        selectClass(WarriorTest.class),
                        selectClass(WizardTest.class),
                        selectClass(InheritanceTest.class),
                        selectClass(MainTest.class))
                .build();

        Launcher launcher = LauncherFactory.create();

        GradingListener listener = new GradingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        listener.printReport();
    }

    private static class GradingListener implements TestExecutionListener {
        private Map<String, Double> testScores = new HashMap<>();
        private Map<String, Boolean> results = new HashMap<>();

        public GradingListener() {
            // 1. Clase Character (30 pts)
            testScores.put("testNameField", 2.67);
            testScores.put("testHealthField", 2.67);
            testScores.put("testAttackPowerField", 2.66);
            testScores.put("testAttackMethodExists", 3.5);
            testScores.put("testGettersExist", 3.5);
            testScores.put("testConstructorAssignsValues", 7.0);
            testScores.put("testValidatePositiveValueThrowsException", 8.0);

            // 2. Clases hijas (40 pts)
            // 2.1 Existencia (6 pts)
            testScores.put("WarriorTest.testClassExists", 2.0);
            testScores.put("WizardTest.testClassExists", 2.0);
            testScores.put("ArcherTest.testClassExists", 2.0);
            // 2.2 Constructor + super (12 pts)
            testScores.put("WarriorTest.testConstructor", 3.0);
            testScores.put("WizardTest.testConstructor", 3.0);
            testScores.put("ArcherTest.testConstructor", 3.0);
            testScores.put("testConstructorCallsSuper", 3.0);
            // 2.3 Override attack (12 pts)
            testScores.put("WarriorTest.testAttackMethodOverride", 4.0);
            testScores.put("WizardTest.testAttackMethodOverride", 4.0);
            testScores.put("ArcherTest.testAttackMethodOverride", 4.0);
            // 2.4 Funcionamiento (10 pts)
            testScores.put("WarriorTest.testWarriorAttack", 3.33);
            testScores.put("WizardTest.testWizardAttack", 3.33);
            testScores.put("ArcherTest.testArcherAttack", 3.34);

            // 3. Uso de herencia (20 pts)
            // 3.1 Relación (15 pts)
            testScores.put("WarriorTest.testWarriorInheritsFromCharacter", 5.0);
            testScores.put("WizardTest.testWizardInheritsFromCharacter", 5.0);
            testScores.put("ArcherTest.testArcherInheritsFromCharacter", 5.0);
            testScores.put("testInheritance", 5.0);

            // 4. Main funcional (10 pts)
            testScores.put("testMainMethod", 2.0);
            testScores.put("testMainMethodExists", 2.0);
            testScores.put("testMainInstantiatesCharacters", 6.0);
        }

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                String testName = testIdentifier.getDisplayName().replace("()", "");
                String className = "";

                if (testIdentifier.getParentId().isPresent()) {
                    String parentId = testIdentifier.getParentId().get();
                    if (parentId.contains("WarriorTest"))
                        className = "WarriorTest.";
                    else if (parentId.contains("WizardTest"))
                        className = "WizardTest.";
                    else if (parentId.contains("ArcherTest"))
                        className = "ArcherTest.";
                }

                String fullTestName = className + testName;
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                results.put(fullTestName, passed);
            }
        }

        public void printReport() {
            double scoreCharacter = 0;
            double scoreSubclasses = 0;
            double scoreInheritance = 0;
            double scoreMain = 0;

            for (Map.Entry<String, Boolean> entry : results.entrySet()) {
                if (entry.getValue()) {
                    String name = entry.getKey();
                    double pts = testScores.getOrDefault(name, 0.0);

                    if (name.contains("Field") || name.contains("Getters") || name.equals("testAttackMethodExists")
                            || name.equals("testConstructorAssignsValues")
                            || name.equals("testValidatePositiveValueThrowsException")) {
                        scoreCharacter += pts;
                    } else if (name.contains("Inherits") || name.equals("testInheritance")) {
                        scoreInheritance += pts;
                    } else if (name.contains("Main")) {
                        scoreMain += pts;
                    } else {
                        scoreSubclasses += pts;
                    }
                }
            }

            // Normalización
            if (scoreCharacter > 30.01) scoreCharacter = 30;
            if (scoreSubclasses > 40.01) scoreSubclasses = 40;
            if (scoreInheritance > 20.01) scoreInheritance = 20;
            if (scoreMain > 10.01) scoreMain = 10;

            double totalScore = scoreCharacter + scoreSubclasses + scoreInheritance + scoreMain;

            System.out.println("\n========================================");
            System.out.println("      REPORTE DE CALIFICACION");
            System.out.println("========================================");
            System.out.println(String.format("1. Clase Character:  %6.2f / 30.00", scoreCharacter));
            System.out.println(String.format("2. Clases Hijas:     %6.2f / 40.00", scoreSubclasses));
            System.out.println(String.format("3. Uso de Herencia:  %6.2f / 20.00", scoreInheritance));
            System.out.println(String.format("4. Main Funcional:   %6.2f / 10.00", scoreMain));
            System.out.println("----------------------------------------");
            System.out.println(String.format("NOTA FINAL:          %6.2f / 100.00", totalScore));
            System.out.println("========================================\n");

            if (totalScore < 99.9) {
                System.out.println("Sugerencia: Revisa las trampas mencionadas en el ENUNCIADO.md");
            }
        }
    }
}
