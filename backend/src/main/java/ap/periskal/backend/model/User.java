package ap.periskal.backend.model;

public class User {
    private String id;
    private String username;
    private String role;

    public User(AuthenticateResponse.AuthenticateResult authResult) {
        this.id = authResult.getId();
        this.username = authResult.getUsername();
        this.role = authResult.getRole();
    }

    public boolean isAdministrator() {
        return "Administrator".equalsIgnoreCase(role);
    }

    public boolean isFleetManager() {
        return "FleetManager".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "User{id='" + id + "', username='" + username + "', role='" + role + "'}";
    }
}
