package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class EmptyCatchRule implements Rule {
    private static final Pattern EMPTY_INLINE = Pattern.compile(
            "^(?:\\}\\s*)?catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}\\s*$");
    private static final Pattern CATCH_START = Pattern.compile(
            "^(?:\\}\\s*)?catch\\s*\\([^)]*\\)\\s*\\{\\s*$");

    @Override
    public String name() {
        return "empty-catch";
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

            // Condition 1: Single-line empty catch
            boolean inlineEmpty = EMPTY_INLINE.matcher(line).matches();

            // Condition 2: Multiline empty catch
            boolean multilineEmpty = CATCH_START.matcher(line).matches()
                    && i + 1 < lines.size()
                    && lines.get(i + 1).trim().equals("}");

            if (inlineEmpty || multilineEmpty) {
                problems.add(new Problem(
                        file,
                        i + 1,
                        name(),
                        "Empty catch block hides an exception."));
            }
        }
        return problems;
    }
}
