package app;

public record ScenarioResult(String id, String description, String expected, String actual, String detail) {

    public boolean passed() {
        return expected.equals(actual);
    }
}
