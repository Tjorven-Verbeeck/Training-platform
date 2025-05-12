package ap.periskal.backend.pdf;

import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class CertificateTextProvider {

    private static final Map<String, String> BODY_TEMPLATES = Map.of(
            "en",
            "I, undersigned, Marc Persoons, managing director of Periskal, can confirm that the following Employees of HGK Shipping have followed the ‘Train the Trainer Course’ for the Periskal Inland ECDIS Viewer including the route-planning module on the 9th of July 2024.",

            "nl",
            "Ik, ondergetekende Marc Persoons, directeur van Periskal, bevestig dat de volgende werknemers van HGK Shipping de ‘Train the Trainer’-cursus voor de Periskal Inland ECDIS Viewer inclusief de routeplanningsmodule hebben gevolgd op 9 juli 2024.",

            "fr",
            "Je, soussigné Marc Persoons, directeur général de Periskal, confirme que les employés suivants de HGK Shipping ont suivi la formation « Train the Trainer » pour le Periskal Inland ECDIS Viewer, y compris le module de planification d'itinéraire, le 9 juillet 2024.",

            "de",
            "Ich, der Unterzeichner Marc Persoons, Geschäftsführer von Periskal, bestätige, dass die folgenden Mitarbeiter von HGK Shipping am 9. Juli 2024 an dem 'Train the Trainer'-Kurs für den Periskal Inland ECDIS Viewer einschließlich des Routenplanungsmoduls teilgenommen haben.");

    public String getBodyText(String lang) {
        return BODY_TEMPLATES.getOrDefault(lang, BODY_TEMPLATES.get("en"));
    }
}
