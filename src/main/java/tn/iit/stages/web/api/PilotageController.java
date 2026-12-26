package tn.iit.stages.web.api;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.StatistiqueService;
import tn.iit.stages.web.api.dto.StageResumeDto;
import tn.iit.stages.web.api.dto.StatistiquesDto;
import tn.iit.stages.web.api.mapper.ApiMapper;

/** Consultation des stages et de leurs statistiques (rôle ADMIN). */
@RestController
@RequestMapping("/api")
public class PilotageController {
    private final StageService stages;
    private final StatistiqueService statistiques;
    private final ApiMapper mapper;

    public PilotageController(StageService stages, StatistiqueService statistiques, ApiMapper mapper) {
        this.stages = stages;
        this.statistiques = statistiques;
        this.mapper = mapper;
    }

    @GetMapping("/stages")
    public List<StageResumeDto> stages(@RequestParam(required = false) StatutStage statut) {
        return stages.lister(statut).stream().map(mapper::versResume).toList();
    }

    @GetMapping("/statistiques")
    public StatistiquesDto statistiques() { return mapper.versDto(statistiques.calculer()); }
}
