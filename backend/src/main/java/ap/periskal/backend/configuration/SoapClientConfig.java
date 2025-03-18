package ap.periskal.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

import ap.periskal.backend.model.AuthenticateRequest;
import ap.periskal.backend.security.CredentialEncoder;
import ap.periskal.backend.security.SoapClient;

import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapClientConfig {

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();

        marshaller.setContextPath("ap.periskal.backend.model");
        return marshaller;
    }

    @Bean
    public SoapClient soapClient(Jaxb2Marshaller marshaller, CredentialEncoder credentialEncoder) {
        SoapClient client = new SoapClient(credentialEncoder);
        client.setDefaultUri("https://academyws.periskal.com/Academy.asmx");
        client.setMarshaller(marshaller);
        client.setUnmarshaller(marshaller);
        return client;
    }
}
