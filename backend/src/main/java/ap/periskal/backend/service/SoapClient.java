package ap.periskal.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import ap.periskal.backend.dto.UserDTO;
import ap.periskal.backend.model.Credential;
import ap.periskal.backend.model.soap.AuthenticateDongleRequest;
import ap.periskal.backend.model.soap.AuthenticateDongleResponse;
import ap.periskal.backend.model.soap.AuthenticateRequest;
import ap.periskal.backend.model.soap.AuthenticateResponse;
import ap.periskal.backend.model.soap.Client;
import ap.periskal.backend.security.CredentialEncoder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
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

            AuthenticateResponse response = (AuthenticateResponse) getWebServiceTemplate()
                    .marshalSendAndReceive(
                            soapApiUrl,
                            request,
                            new SoapActionCallback(soapAction));
            log.info("SOAP response received for form authentication");
            return response;
        } catch (Exception e) {
            log.error("Error during SOAP request for form login", e);
            e.printStackTrace();
            return null;
        }
    }

    public AuthenticateDongleResponse authenticateUserWithDongle(String dongleToken) {
        log.info("Initiating SOAP call for dongle authentication to {}", soapApiUrl);
        try {
            AuthenticateDongleRequest  request = new AuthenticateDongleRequest ();
            request.setDongle(dongleToken);

            String dongleSoapAction = soapAction + "_Dongle";
            log.debug("Using SOAP action: {}", dongleSoapAction);

            AuthenticateDongleResponse response = (AuthenticateDongleResponse) getWebServiceTemplate()
                    .marshalSendAndReceive(
                            soapApiUrl,
                            request,
                            new SoapActionCallback(dongleSoapAction));
            log.info("SOAP response received for dongle authentication");
            return response;
        } catch (Exception e) {
            log.error("Error during SOAP request for dongle token '{}'", dongleToken, e);
            return null;
        }
    }

    public List<UserDTO> getAllSkippersAsUserDTOs(Credential credentials) {
        log.info("Fetching all skippers from SOAP API");

        AuthenticateResponse response = authenticateUser(credentials);

        if (response == null || response.getAuthenticateResult() == null || 
            response.getAuthenticateResult().getSkippers() == null) {
            log.warn("No skippers found in SOAP response.");
            return List.of();
        }

        List<Client> skippers = response.getAuthenticateResult().getSkippers().getClients();

        return skippers.stream()
            .map(client -> UserDTO.builder()
                    .username(client.getUsername())
                    .role(client.getRole())
                    .products(client.getProducts())
                    .build())
            .collect(Collectors.toList());
        }
    
}
