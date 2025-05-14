package ap.periskal.backend.pdf;

import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class CertificateTextProvider {

    private static final Map<String, String> BODY_TEMPLATES = Map.of(
            "en",
            "I, undersigned, Marc Persoons, managing director of Periskal, can confirm that the following Employee of %s have followed the ‘%s’ for the %s on the %s.",
            "nl",
            "Ik, ondergetekende Marc Persoons, directeur van Periskal, bevestig dat de volgende werknemer van %s de ‘%s’ voor de %s hebben gevolgd op %s.",
            "fr",
            "Je, soussigné Marc Persoons, directeur général de Periskal, confirme que les employés suivant de %s ont suivi la formation « %s » pour le %s, le %s.",
            "de",
            "Ich, der Unterzeichner Marc Persoons, Geschäftsführer von Periskal, bestätige, dass die folgenden Mitarbeiter von %s am %s an dem '%s' inschließlich des %s teilgenommen haben.");

    public String getBodyText(String lang, String company, String trainingName, String product, String date) {
            
        String template = BODY_TEMPLATES.getOrDefault(lang, BODY_TEMPLATES.get("en"));
        return String.format(template, company, trainingName, product, date);
    }
}
