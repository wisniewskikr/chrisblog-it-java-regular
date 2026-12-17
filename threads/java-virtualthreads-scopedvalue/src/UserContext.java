public class UserContext {

    // Immutable value, visible only inside ScopedValue.where(...).run(...)
    public static final ScopedValue<String> CURRENT_USER = ScopedValue.newInstance();

    public static String get() {
        return CURRENT_USER.orElse("anonymous"); // not bound = outside any scope
    }

}
