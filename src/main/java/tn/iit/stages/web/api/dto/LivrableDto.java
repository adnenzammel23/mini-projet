package tn.iit.stages.web.api.dto;

import java.time.LocalDateTime;

public record LivrableDto(Long id, String titre, String url, LocalDateTime dateDepot) { }
