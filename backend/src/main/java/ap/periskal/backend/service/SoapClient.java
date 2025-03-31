package ap.periskal.backend.service;

import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;
import ap.periskal.backend.model.AuthenticateRequest;
import ap.periskal.backend.model.AuthenticateResponse;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.security.CredentialEncoder;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;

@Slf4j
@Service
public class SoapClient extends WebServiceGatewaySupport {

    @Value("${soap.api.url}")
    private String soapApiUrl;

    @Value("${soap.api.action}")
    private String soapAction;

    private final CredentialEncoder credentialEncoder;

    public SoapClient(CredentialEncoder credentialEncoder) {
        this.credentialEncoder = credentialEncoder;
    }

    public AuthenticateResponse authenticateUser(Credential credentials) {
        log.info("Initiating SOAP call to {}", soapApiUrl);
        try {

            String token = credentialEncoder.encode(credentials.getUsername(), credentials.getPassword());

            AuthenticateRequest request = new AuthenticateRequest();
            request.setToken(token);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "text/xml; charset=utf-8");
            headers.set("SOAPAction", soapAction);

            AuthenticateResponse response = (AuthenticateResponse) getWebServiceTemplate()
                    .marshalSendAndReceive(
                            soapApiUrl,
                            request,
                            new SoapActionCallback(soapAction));
            log.info("SOAP response received for authentication");
            
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
