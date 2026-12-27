package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.domain.TypeObservation;

public class ObservationForm {
    @NotNull(message = "Choisissez un type")
    private TypeObservation type = TypeObservation.OBSERVATION;

    @NotBlank(message = "Le texte est obligatoire")
    @Size(max = 4000, message = "4000 caractères maximum")
    private String contenu;

    public TypeObservation getType() { return type; }
    public void setType(TypeObservation type) { this.type = type; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
}
