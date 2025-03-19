package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.security.SoapClient;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final SoapClient soapClient;

    public CustomUserDetailsService(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @Override
    public UserDetails loadUserByUsername(String uniqueId) {

        AuthenticateResponse response = soapClient.authenticateUser(new Credential(uniqueId, null));

        if (response != null && response.getAuthenticateResult() != null) {
            String role = response.getAuthenticateResult().getRole();
            String[] roles = mapRoleToSpringSecurityRoles(role);

            return User.builder()
                    .username(uniqueId)
                    .password("")
                    .roles(roles)
                    .build();
        }

        // If no user found or invalid credentials
        throw new RuntimeException("User not found or invalid credentials");
    }

    private String[] mapRoleToSpringSecurityRoles(String soapRole) {
        switch (soapRole) {
            case "Administrator":
                return new String[] { "ADMIN" };
            case "User":
                return new String[] { "USER" };
            case "FleetManager":
                return new String[] { "FLEET_MANAGER" };
            default:
                throw new RuntimeException("Unknown role: " + soapRole);
        }
    }
}
