package ap.periskal.backend.configuration;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import ap.periskal.backend.model.soap.AuthenticateResult;

@Component
public class UserSessionStore {
    private final ConcurrentHashMap<String, AuthenticateResult> sessionMap = new ConcurrentHashMap<>();

    public void store(String userId, AuthenticateResult result) {
        sessionMap.put(userId, result);
    }

    public AuthenticateResult get(String userId) {
        return sessionMap.get(userId);
    }

    public void clear(String userId) {
        sessionMap.remove(userId);
    }
}
