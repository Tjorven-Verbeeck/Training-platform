package ap.periskal.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

import ap.periskal.backend.security.CredentialEncoder;
import ap.periskal.backend.service.SoapClient;
import ap.periskal.backend.model.soap.AuthenticateRequest;
import ap.periskal.backend.model.soap.AuthenticateResponse;
import ap.periskal.backend.model.soap.AuthenticateDongleRequest;
import ap.periskal.backend.model.soap.AuthenticateDongleResponse;
import ap.periskal.backend.model.soap.AuthenticateResult;
import ap.periskal.backend.model.soap.Skippers;
import ap.periskal.backend.model.soap.Client;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class SoapClientConfig {

    @Value("${soap.api.url}")
    private String defaultUri;

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(
            AuthenticateRequest.class,
            AuthenticateResponse.class,
            AuthenticateDongleRequest.class,
            AuthenticateDongleResponse.class,
            AuthenticateResult.class,
            Skippers.class,
            Client.class
        );
        log.info("SOAP Client configured with default URI: {}", defaultUri);
        return marshaller;
    }

    @Bean
    public SoapClient soapClient(Jaxb2Marshaller marshaller, CredentialEncoder credentialEncoder) {
        SoapClient client = new SoapClient(credentialEncoder);
        client.setDefaultUri(defaultUri);
        client.setMarshaller(marshaller);
        client.setUnmarshaller(marshaller);
        return client;
    }
}