package ap.periskal.backend.service;

import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.security.CredentialEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

class SoapClientTest {

    @Mock
    private CredentialEncoder credentialEncoder;

    @Mock
    private WebServiceTemplate webServiceTemplate;

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        soapClient = new SoapClient(credentialEncoder);
        soapClient.setWebServiceTemplate(webServiceTemplate);
    }

    @Test
    void testAuthenticateUserSuccess() throws Exception {

        String username = "testUser";
        String password = "testPassword";
        String encodedToken = "encodedToken";
        Credential credentials = new Credential(username, password);

        AuthenticateResponse expectedResponse = new AuthenticateResponse();
        AuthenticateResponse.AuthenticateResult authenticateResult = new AuthenticateResponse.AuthenticateResult();
        authenticateResult.setLoginResult("Success");
        authenticateResult.setUsername(username);
        expectedResponse.setAuthenticateResult(authenticateResult);

        when(credentialEncoder.encode(username, password)).thenReturn(encodedToken);

        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenReturn(expectedResponse);

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertNotNull(response);
        assertNotNull(response.getAuthenticateResult());
        assertEquals("Success", response.getAuthenticateResult().getLoginResult());
        assertEquals(username, response.getAuthenticateResult().getUsername());
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void testAuthenticateUserFailure() throws Exception {

        String username = "testUser";
        String password = "wrongPassword";
        Credential credentials = new Credential(username, password);

        when(credentialEncoder.encode(username, password)).thenThrow(new RuntimeException("Encoding failed"));

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertNull(response);
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, never()).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void testAuthenticateUserSoapClientError() throws Exception {

        String username = "testUser";
        String password = "testPassword";
        String encodedToken = "encodedToken";
        Credential credentials = new Credential(username, password);

        AuthenticateResponse expectedResponse = new AuthenticateResponse();
        AuthenticateResponse.AuthenticateResult authenticateResult = new AuthenticateResponse.AuthenticateResult();
        authenticateResult.setLoginResult("Failure");
        expectedResponse.setAuthenticateResult(authenticateResult);

        when(credentialEncoder.encode(username, password)).thenReturn(encodedToken);

        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenThrow(new RuntimeException("SOAP Request failed"));

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertNull(response);
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }
}
