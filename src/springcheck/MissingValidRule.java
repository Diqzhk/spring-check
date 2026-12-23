package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MissingValidRule implements Rule {
    private static final Pattern REQUEST_BODY = Pattern.compile("@RequestBody\\b");
    private static final Pattern VALID_ANNOTATION = Pattern.compile("@(?:Valid|Validated)\\b");

    @Override
    public String name() {
        return "missing-valid";
    }

    @Override
    public boolean checks(String file) {
        return file.endsWith(".java") && !file.contains("src/test/");
    }

    @Override
    public List<Problem> run(String file, List<String> lines) {
        List<Problem> problems = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String trimmed = lines.get(i).trim();
            if (isComment(trimmed)) {
                continue;
            }
            Matcher matcher = REQUEST_BODY.matcher(trimmed);
            while (matcher.find()) {
                if (!hasValidInParameter(lines, i, trimmed, matcher.start())) {
                    problems.add(new Problem(file, i + 1, name(),
                            "@RequestBody has no @Valid or @Validated. Add @Valid so Spring checks validation rules on the request."));
                }
            }
        }
        return problems;
    }

    private static boolean hasValidInParameter(List<String> lines, int lineIndex, String trimmed, int matchStart) {
        int start = findParamStart(trimmed, matchStart);
        int end = findParamEnd(trimmed, matchStart);

        StringBuilder paramContext = new StringBuilder();
        if (start == -1 && lineIndex > 0) {
            String prev = lines.get(lineIndex - 1).trim();
            if (!isComment(prev) && prev.startsWith("@")) {
                paramContext.append(prev).append(' ');
            }
        }
        paramContext.append(trimmed, start + 1, end);

        if (end == trimmed.length() && lineIndex + 1 < lines.size()) {
            String next = lines.get(lineIndex + 1).trim();
            if (!isComment(next) && !next.isEmpty()) {
                paramContext.append(' ').append(next);
            }
        }

        return VALID_ANNOTATION.matcher(paramContext.toString()).find();
    }

    private static int findParamStart(String text, int from) {
        int depth = 0;
        for (int i = from - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == ')') {
                depth++;
            } else if (c == '(') {
                if (depth == 0) {
                    return i;
                }
                depth--;
            } else if (c == ',' && depth == 0) {
                return i;
            }
        }
        return -1;
    }

    private static int findParamEnd(String text, int from) {
        int depth = 0;
        for (int i = from; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                if (depth == 0) {
                    return i;
                }
                depth--;
            } else if (c == ',' && depth == 0) {
                return i;
            }
        }
        return text.length();
    }

    private static boolean isComment(String trimmed) {
        return trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*");
    }
}
