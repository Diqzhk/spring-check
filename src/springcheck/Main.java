package springcheck;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

public class Main {
    private static final Set<String> SKIP = Set.of(".git", "target", "build", "node_modules", "out");
    private static final String IGNORE_MARKER = "spring-check:ignore";

    static List<String> listRules() {
        return Rules.all().stream()
                .map(Rule::name)
                .sorted()
                .toList();
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && "--list-rules".equals(args[0])) {
            listRules().forEach(System.out::println);
            return;
        }

        Path root = Path.of(args.length > 0 ? args[0] : ".");
        List<Problem> problems = check(root);
        boolean github = "true".equals(System.getenv("GITHUB_ACTIONS"));
        for (Problem problem : problems) {
            System.out.println(github ? annotation(problem) : text(problem));
        }
        countByRule(problems).forEach((rule, count) -> System.out.println(rule + ": " + count));
        System.out.println(problems.size() + " problem(s) found");
        if (!problems.isEmpty()) {
            System.exit(1);
        }
    }

    static Map<String, Integer> countByRule(List<Problem> problems) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Problem problem : problems) {
            counts.merge(problem.rule(), 1, Integer::sum);
        }
        return counts;
    }

    static List<Problem> check(Path root) throws IOException {
        List<Path> files;
        try (Stream<Path> stream = Files.walk(root)) {
            files = stream.filter(Files::isRegularFile).filter(file -> !skipped(root, file)).sorted().toList();
        }
        List<Problem> problems = new ArrayList<>();
        for (Path file : files) {
            problems.addAll(checkFile(file));
        }
        return problems;
    }

    private static List<Problem> checkFile(Path file) throws IOException {
        String name = file.normalize().toString().replace('\\', '/');
        List<Rule> matchingRules = Rules.all().stream().filter(rule -> rule.checks(name)).toList();
        if (matchingRules.isEmpty()) {
            return List.of();
        }
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        List<String> lines = text.lines().toList();
        List<Problem> problems = new ArrayList<>();
        for (Rule rule : matchingRules) {
            for (Problem problem : rule.run(name, lines)) {
                if (!isIgnored(lines, problem.line())) {
                    problems.add(problem);
                }
            }
        }
        return problems;
    }

    private static boolean isIgnored(List<String> lines, int lineNumber) {
        return lineNumber >= 1
                && lineNumber <= lines.size()
                && lines.get(lineNumber - 1).contains(IGNORE_MARKER);
    }

    private static boolean skipped(Path root, Path file) {
        for (Path part : root.relativize(file)) {
            if (SKIP.contains(part.toString())) {
                return true;
            }
        }
        return false;
    }

    static String text(Problem problem) {
        return problem.file() + ":" + problem.line() + " [" + problem.rule() + "] " + problem.message();
    }

    static String annotation(Problem problem) {
        return "::error file=" + escape(problem.file()).replace(":", "%3A").replace(",", "%2C")
                + ",line=" + problem.line() + ",title=" + problem.rule() + "::" + escape(problem.message());
    }

    private static String escape(String text) {
        return text.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A");
    }
}
