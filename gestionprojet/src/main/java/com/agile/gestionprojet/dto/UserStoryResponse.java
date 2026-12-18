package com.agile.gestionprojet.dto;

import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import com.agile.gestionprojet.model.UserStory;

public record UserStoryResponse(Long id, String titre, String enTantQue, String jeVeux,
                                String afinDe, String description, Priority priorite,
                                int storyPoints, Status status,
                                Long epicId, Long productBacklogId) {
    public static UserStoryResponse from(UserStory u) {
        return new UserStoryResponse(u.getId(), u.getTitre(), u.getEnTantQue(), u.getJeVeux(),
                u.getAfinDe(), u.getDescription(), u.getPriorite(), u.getStoryPoints(),
                u.getStatus(),
                u.getEpic() != null ? u.getEpic().getId() : null,
                u.getProductBacklog().getId());
    }
}
