package ap.periskal.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

import ap.periskal.backend.security.CredentialEncoder;
import ap.periskal.backend.service.SoapClient;

@Configuration
public class SoapClientConfig {

    @Value("${soap.api.url}")
    private String defaultUri;

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("ap.periskal.backend.model");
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
