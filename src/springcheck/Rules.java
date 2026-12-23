package springcheck;

import java.util.List;

public class Rules {
    public static List<Rule> all() {
        return List.of(
                new HardcodedSecretRule(),
                new FieldInjectionRule(),
                new PrivateTransactionalRule(),
                new SystemOutRule(),
                new OpenRequestsRule(),
                new EmptyCatchRule());
    }
}
