package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class FieldInjectionRule implements Rule {
    private static final Pattern FIELD = Pattern.compile(
            "^(?:@\\w+(?:\\([^)]*\\))?\\s+)*(?:(?:private|protected|public)\\s+)?[\\w.<>,?\\[\\] ]+\\s+\\w+\\s*;.*$");

    @Override
    public String name() {
        return "field-injection";
    }

    @Override
    public boolean checks(String file) {
        return file.endsWith(".java") && !file.contains("src/test/");
    }

    @Override
    public List<Problem> run(String file, List<String> lines) {
        List<Problem> problems = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("@Autowired") && FIELD.matcher(declaration(lines, i)).matches()) {
                problems.add(new Problem(file, i + 1, name(),
                        "@Autowired is on a field. Pass it through the constructor, so the class is easier to test."));
            }
        }
        return problems;
    }

    private static String declaration(List<String> lines, int start) {
        String rest = lines.get(start).trim().replaceFirst("^@Autowired(?:\\([^)]*\\))?", "").trim();
        int next = start + 1;
        while (next < lines.size() && (rest.isEmpty() || rest.matches("@\\w+(?:\\([^)]*\\))?"))) {
            rest = lines.get(next).trim();
            next++;
        }
        return rest;
    }
}
