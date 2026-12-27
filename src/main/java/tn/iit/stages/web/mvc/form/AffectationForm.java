package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotNull;

public class AffectationForm {
    @NotNull(message = "Choisissez un enseignant")
    private Long enseignantId;

    public Long getEnseignantId() { return enseignantId; }
    public void setEnseignantId(Long enseignantId) { this.enseignantId = enseignantId; }
}
