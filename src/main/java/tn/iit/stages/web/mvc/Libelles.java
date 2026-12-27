package tn.iit.stages.web.mvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Textes français des statuts et des dates, utilisables dans les pages : {@code ${@libelles.statut(x)}}. */
@Component
public class Libelles {
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE);
    private static final DateTimeFormatter JOUR_HEURE =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH:mm", Locale.FRANCE);
    private static final Map<String, String> STATUTS = Map.ofEntries(
            Map.entry("PLANIFIE", "Planifié"), Map.entry("EN_COURS", "En cours"),
            Map.entry("TERMINE", "Terminé"), Map.entry("ANNULE", "Annulé"),
            Map.entry("A_FAIRE", "À faire"), Map.entry("SOUMISE", "Soumise"), Map.entry("VALIDEE", "Validée"),
            Map.entry("PLANIFIEE", "Planifiée"), Map.entry("TENUE", "Tenue"), Map.entry("ANNULEE", "Annulée"),
            Map.entry("OBSERVATION", "Observation"), Map.entry("RECOMMANDATION", "Recommandation"));

    public String statut(Enum<?> valeur) { return STATUTS.getOrDefault(valeur.name(), valeur.name()); }
    public String date(LocalDate date) { return date == null ? "" : JOUR.format(date); }
    public String dateHeure(LocalDateTime date) { return date == null ? "" : JOUR_HEURE.format(date); }
}
