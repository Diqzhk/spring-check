package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PrivateAsyncRule implements Rule {
    private static final Pattern ANNOTATION = Pattern.compile("^@Async(?:\\s*\\([^)]*\\))?(?:\\s+|$).*");
    private static final Pattern PRIVATE_METHOD = Pattern.compile(
            "^(?:@\\w+(?:\\([^)]*\\))?\\s+)*private\\s+(?:(?:static|final|synchronized)\\s+)*[\\w.<>,?\\[\\] ]+\\s+\\w+\\s*\\(.*$");

    @Override
    public String name() {
        return "private-async";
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
            if (ANNOTATION.matcher(line).matches()
                    && PRIVATE_METHOD.matcher(declaration(lines, i)).matches()) {
                problems.add(new Problem(file, i + 1, name(),
                        "@Async is on a private method, so Spring ignores it and the method runs on the caller's thread. Make the method public, or move it to another bean."));
            }
        }
        return problems;
    }

    private static String declaration(List<String> lines, int start) {
        String rest = lines.get(start).trim().replaceFirst("^@Async(?:\\s*\\([^)]*\\))?", "").trim();
        int next = start + 1;
        while (next < lines.size() && (rest.isEmpty() || rest.matches("@\\w+(?:\\([^)]*\\))?"))) {
            rest = lines.get(next).trim();
            next++;
        }
        return rest;
    }
}
