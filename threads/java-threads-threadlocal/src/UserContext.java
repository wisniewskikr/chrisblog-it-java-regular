public class UserContext {

    // Each thread sees its own value
    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    public static void set(String user) {
        CURRENT_USER.set(user);
    }

    public static String get() {
        String user = CURRENT_USER.get();
        return user == null ? "anonymous" : user;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }

}
