package springcheck;

import java.util.List;

public interface Rule {
    String name();

    boolean checks(String file);

    List<Problem> run(String file, List<String> lines);
}
