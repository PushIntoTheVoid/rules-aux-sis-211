import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.engine.TestExecutionResult;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class Grader {
    public static void main(String[] args) {
        // Run tests with normal AWT environment to support heavyweight Swing components

        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(InterfaceTest.class),
                        selectClass(FormStructureTest.class),
                        selectClass(FormValidationTest.class),
                        selectClass(FormEventsTest.class),
                        selectClass(FormChallengesTest.class))
                .build();

        Launcher launcher = LauncherFactory.create();

        GradingListener listener = new GradingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        listener.printReport();
    }

    private static class GradingListener implements TestExecutionListener {
        private int cat1Passed = 0, cat1Total = 4;
        private int cat2Passed = 0, cat2Total = 3;
        private int cat3Passed = 0, cat3Total = 3;
        private int cat4Passed = 0, cat4Total = 3;
        private int cat5Passed = 0, cat5Total = 2;

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                if (passed) {
                    String uniqueId = testIdentifier.getUniqueId();
                    if (uniqueId.contains("InterfaceTest")) {
                        cat1Passed++;
                    } else if (uniqueId.contains("FormStructureTest")) {
                        cat2Passed++;
                    } else if (uniqueId.contains("FormValidationTest")) {
                        cat3Passed++;
                    } else if (uniqueId.contains("FormEventsTest")) {
                        cat4Passed++;
                    } else if (uniqueId.contains("FormChallengesTest")) {
                        cat5Passed++;
                    }
                } else {
                    System.out.println("[FALLO] " + testIdentifier.getDisplayName() + " - " + testIdentifier.getUniqueId());
                    testExecutionResult.getThrowable().ifPresent(t -> {
                        t.printStackTrace(System.out);
                    });
                }
            }
        }

        public void printReport() {
            double score1 = (cat1Passed / (double) cat1Total) * 15.0;
            double score2 = (cat2Passed / (double) cat2Total) * 20.0;
            double score3 = (cat3Passed / (double) cat3Total) * 30.0;
            double score4 = (cat4Passed / (double) cat4Total) * 20.0;
            double score5 = (cat5Passed / (double) cat5Total) * 15.0;
            double totalScore = score1 + score2 + score3 + score4 + score5;

            System.out.println("\n========================================================");
            System.out.println("            REPORTE DE CALIFICACION AUTOMATICA");
            System.out.println("========================================================");
            System.out.println(String.format("1. Estructura de Componentes UI:  %d/%d tests pasados -> %5.2f / 15.00", cat1Passed, cat1Total, score1));
            System.out.println(String.format("2. Layout y Jerarquia Formulario: %d/%d tests pasados -> %5.2f / 20.00", cat2Passed, cat2Total, score2));
            System.out.println(String.format("3. Validaciones del Formulario:   %d/%d tests pasados -> %5.2f / 30.00", cat3Passed, cat3Total, score3));
            System.out.println(String.format("4. Manejo de Eventos y Limpieza:  %d/%d tests pasados -> %5.2f / 20.00", cat4Passed, cat4Total, score4));
            System.out.println(String.format("5. Desafios y Extras (UI):        %d/%d tests pasados -> %5.2f / 15.00", cat5Passed, cat5Total, score5));
            System.out.println("--------------------------------------------------------");
            System.out.println(String.format("NOTA FINAL:                                            %5.2f / 100.00", totalScore));
            System.out.println("========================================================\n");
        }
    }
}
