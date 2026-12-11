package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/** Runs every Appendix A scenario as its own JUnit test: expected must equal actual. */
class AcceptanceScenariosTest {

    @TestFactory
    Stream<DynamicTest> appendixA() {
        List<ScenarioResult> results = new AcceptanceScenarios(AppConfig.readLines("rooms.txt")).runAll();
        return results.stream().map(r -> DynamicTest.dynamicTest(r.id() + " " + r.description(),
                () -> assertEquals(r.expected(), r.actual(), r.detail())));
    }
}
