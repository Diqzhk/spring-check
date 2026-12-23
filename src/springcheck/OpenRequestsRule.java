package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OpenRequestsRule implements Rule {
    private static final Pattern ANY_REQUEST = Pattern.compile("\\.anyRequest\\s*\\(\\s*\\)");
    private static final Pattern PERMIT_ALL = Pattern.compile("^\\s*\\.permitAll\\s*\\(\\s*\\)");

    @Override
    public String name() {
        return "open-requests";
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
            Matcher matcher = ANY_REQUEST.matcher(trimmed);
            if (matcher.find() && callsPermitAll(lines, i, trimmed.substring(matcher.end()))) {
                problems.add(new Problem(file, i + 1, name(),
                        "anyRequest().permitAll() leaves every unmatched endpoint open to everyone. Use .anyRequest().authenticated() instead."));
            }
        }
        return problems;
    }

    private static boolean callsPermitAll(List<String> lines, int lineIndex, String restOfLine) {
        String rest = restOfLine.trim();
        if (!rest.isEmpty()) {
            return PERMIT_ALL.matcher(rest).find();
        }
        for (int next = lineIndex + 1; next < lines.size(); next++) {
            String candidate = lines.get(next).trim();
            if (candidate.isEmpty() || isComment(candidate)) {
                continue;
            }
            return PERMIT_ALL.matcher(candidate).find();
        }
        return false;
    }

    private static boolean isComment(String trimmed) {
        return trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*");
    }
}
