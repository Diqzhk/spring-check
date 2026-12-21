package springcheck;

import java.util.ArrayList;
import java.util.List;

public class SystemOutRule implements Rule {
    @Override
    public String name() {
        return "system-out";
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
            if (line.startsWith("System.out.print") || line.startsWith("System.err.print")) {
                problems.add(new Problem(file, i + 1, name(),
                        "This prints straight to the console. Use a logger, so you can control the level and format."));
            }
        }
        return problems;
    }
}
