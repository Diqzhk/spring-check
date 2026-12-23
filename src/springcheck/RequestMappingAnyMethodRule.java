package springcheck;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestMappingAnyMethodRule implements Rule {
    private static final Pattern MAPPING = Pattern.compile("@RequestMapping\\b");
    private static final Pattern METHOD = Pattern.compile("\\bmethod\\s*=");
    private static final Pattern ANNOTATION = Pattern.compile("^\\s*@(?!interface\\b)[\\w.]+");
    private static final Pattern TYPE = Pattern.compile("^\\s*(?:[\\w-]+\\s+)*(?:class|@?interface|enum|record)\\s");
    private static final Pattern STRING = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"");

    @Override
    public String name() {
        return "request-mapping-any-method";
    }

    @Override
    public boolean checks(String file) {
        return file.endsWith(".java") && !file.contains("src/test/");
    }

    @Override
    public List<Problem> run(String file, List<String> lines) {
        List<Problem> problems = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Matcher mapping = MAPPING.matcher(code(lines.get(i)));
            if (!mapping.find()) {
                continue;
            }
            // The annotation can cover several lines, and more annotations can follow it.
            StringBuilder after = new StringBuilder(code(lines.get(i)).substring(mapping.end()));
            for (int next = i + 1; next < lines.size() && !declaration(after.toString()).matches(".*[{;]\\s*"); next++) {
                after.append(' ').append(code(lines.get(next)));
            }
            int end = optionsEnd(after.toString());
            boolean hasMethod = METHOD.matcher(after.substring(0, end)).find();
            if (!hasMethod && !TYPE.matcher(declaration(after.toString())).find()) {
                problems.add(new Problem(file, i + 1, name(),
                        "@RequestMapping without a method accepts GET, POST, DELETE and the rest. Use @GetMapping, @PostMapping or another specific one."));
            }
        }
        return problems;
    }

    /** The line without comments, and with empty strings, so that a path cannot look like code. */
    private static String code(String line) {
        if (line.trim().startsWith("*") || line.trim().startsWith("/*")) {
            return "";
        }
        return STRING.matcher(line).replaceAll("\"\"").replaceFirst("//.*", "");
    }

    /** What the annotations belong to: the text after the mapping's options and any other annotations. */
    private static String declaration(String afterMapping) {
        String text = afterMapping.substring(optionsEnd(afterMapping));
        Matcher annotation = ANNOTATION.matcher(text);
        while (annotation.find()) {
            text = text.substring(annotation.end());
            text = text.substring(optionsEnd(text));
            annotation = ANNOTATION.matcher(text);
        }
        return text;
    }

    /** Where the "(...)" at the start of the text ends, or 0 if there is none. */
    private static int optionsEnd(String text) {
        if (!text.trim().startsWith("(")) {
            return 0;
        }
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '(') {
                depth++;
            } else if (text.charAt(i) == ')' && --depth == 0) {
                return i + 1;
            }
        }
        return text.length();
    }
}
