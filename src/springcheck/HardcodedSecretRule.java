package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HardcodedSecretRule implements Rule {
    private static final Pattern SETTING = Pattern.compile(
            "^\\s*([\\w.-]*(?:password|secret|api-?key|token))\\s*[=:]\\s*(.+?)\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PLACEHOLDER = Pattern.compile("^\\$\\{[^:}]+(?::(.*))?}$");

    @Override
    public String name() {
        return "hardcoded-secret";
    }

    @Override
    public boolean checks(String file) {
        String name = file.substring(file.lastIndexOf('/') + 1);
        boolean settings = name.startsWith("application") || name.startsWith("bootstrap");
        boolean type = name.endsWith(".properties") || name.endsWith(".yml") || name.endsWith(".yaml");
        return settings && type && !file.contains("src/test/");
    }

    @Override
    public List<Problem> run(String file, List<String> lines) {
        List<Problem> problems = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Matcher match = SETTING.matcher(lines.get(i));
            if (match.matches() && isSecret(match.group(2))) {
                problems.add(new Problem(file, i + 1, name(),
                        match.group(1) + " has its value in the file. Read it from an environment variable, like ${MY_SECRET}."));
            }
        }
        return problems;
    }

    private static boolean isSecret(String text) {
        String value = removeQuotes(text);
        Matcher match = PLACEHOLDER.matcher(value);
        if (match.matches()) {
            value = match.group(1) == null ? "" : match.group(1);
        }
        return !value.isBlank() && !value.startsWith("#");
    }

    private static String removeQuotes(String text) {
        boolean quoted = text.length() > 1 && (text.startsWith("\"") && text.endsWith("\"")
                || text.startsWith("'") && text.endsWith("'"));
        return quoted ? text.substring(1, text.length() - 1) : text;
    }
}
