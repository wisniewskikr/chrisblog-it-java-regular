// user = null means an anonymous request (not logged in)
public record Request(int id, String user) {
}
