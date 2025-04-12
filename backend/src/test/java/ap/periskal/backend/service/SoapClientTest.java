package ap.periskal.backend.service;

import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.soap.AuthenticateDongleResponse;
import ap.periskal.backend.model.soap.AuthenticateResponse;
import ap.periskal.backend.model.soap.AuthenticateResult;
import ap.periskal.backend.security.CredentialEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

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
    void givenValidCredentials_whenAuthenticateUser_thenReturnAuthenticateResponse() throws Exception {
        String username = "testUser";
        String password = "testPassword";
        String encodedToken = "encodedToken";
        Credential credentials = new Credential(username, password);
        AuthenticateResponse expectedResponse = new AuthenticateResponse();
        AuthenticateResult authenticateResult = new AuthenticateResult();
        authenticateResult.setLoginResult("Success");
        authenticateResult.setUsername(username);
        expectedResponse.setAuthenticateResult(authenticateResult);
        when(credentialEncoder.encode(username, password)).thenReturn(encodedToken);
        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenReturn(expectedResponse);

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertThat(response).isNotNull();
        assertThat(response.getAuthenticateResult()).isNotNull();
        assertThat(response.getAuthenticateResult().getLoginResult()).isEqualTo("Success");
        assertThat(response.getAuthenticateResult().getUsername()).isEqualTo(username);
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void givenInvalidCredentials_whenAuthenticateUser_thenReturnNull() throws Exception {
        String username = "testUser";
        String password = "wrongPassword";
        Credential credentials = new Credential(username, password);
        when(credentialEncoder.encode(username, password)).thenThrow(new RuntimeException("Encoding failed"));

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertThat(response).isNull();
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, never()).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void givenValidCredentialsButSoapRequestFails_whenAuthenticateUser_thenReturnNull() throws Exception {
        String username = "testUser";
        String password = "testPassword";
        String encodedToken = "encodedToken";
        Credential credentials = new Credential(username, password);
        when(credentialEncoder.encode(username, password)).thenReturn(encodedToken);
        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenThrow(new RuntimeException("SOAP Request failed"));

        AuthenticateResponse response = soapClient.authenticateUser(credentials);

        assertThat(response).isNull();
        verify(credentialEncoder, times(1)).encode(username, password);
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void givenValidDongleToken_whenAuthenticateUserWithDongle_thenReturnAuthenticateDongleResponse() throws Exception {
        String dongleToken = "validDongleToken";
        AuthenticateDongleResponse expectedResponse = new AuthenticateDongleResponse();

        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenReturn(expectedResponse);

        AuthenticateDongleResponse response = soapClient.authenticateUserWithDongle(dongleToken);

        assertThat(response).isNotNull();
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }

    @Test
    void givenExceptionDuringDongleAuthentication_whenAuthenticateUserWithDongle_thenReturnNull() throws Exception {
        String dongleToken = "invalidDongleToken";

        when(webServiceTemplate.marshalSendAndReceive(any(), any(), any(SoapActionCallback.class)))
                .thenThrow(new RuntimeException("SOAP dongle error"));

        AuthenticateDongleResponse response = soapClient.authenticateUserWithDongle(dongleToken);

        assertThat(response).isNull();
        verify(webServiceTemplate, times(1)).marshalSendAndReceive(any(), any(), any(SoapActionCallback.class));
    }
}