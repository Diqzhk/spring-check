package springcheck;

public record Problem(String file, int line, String rule, String message) {
}
