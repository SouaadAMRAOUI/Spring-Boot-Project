package com.agile.gestionprojet.service;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import com.agile.gestionprojet.exception.BusinessException;
import com.agile.gestionprojet.exception.ResourceNotFoundException;
import com.agile.gestionprojet.model.Epic;
import com.agile.gestionprojet.model.ProductBacklog;
import com.agile.gestionprojet.model.UserStory;
import com.agile.gestionprojet.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository backlogRepository;
    private final EpicRepository epicRepository;

    // ---------- Ajouter ----------
    public UserStoryResponse ajouterUserStory(Long backlogId, UserStoryRequest req) {
        ProductBacklog backlog = getBacklog(backlogId);

        UserStory us = UserStory.builder()
                .titre(req.titre())
                .enTantQue(req.enTantQue())
                .jeVeux(req.jeVeux())
                .afinDe(req.afinDe())
                .description(req.description())
                .priorite(req.priorite())
                .storyPoints(req.storyPoints())
                .epic(resolveEpic(req.epicId(), backlogId))
                .build();
        if (req.status() != null) us.setStatus(req.status());   // sinon TODO par défaut

        backlog.ajouterUserStory(us);
        return UserStoryResponse.from(userStoryRepository.save(us));
    }

    // ---------- Lister / filtrer / trier ----------
    @Transactional(readOnly = true)
    public List<UserStoryResponse> lister(Long backlogId, Priority priorite,
                                          Status status, Long epicId) {
        getBacklog(backlogId);
        return userStoryRepository
                .findAll(UserStorySpecifications.filtre(backlogId, priorite, status, epicId))
                .stream()
                // MUST_HAVE d'abord, puis les plus petites stories, puis par id
                .sorted(Comparator.comparing(UserStory::getPriorite)
                        .thenComparingInt(UserStory::getStoryPoints)
                        .thenComparing(UserStory::getId))
                .map(UserStoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserStoryResponse findById(Long backlogId, Long usId) {
        return UserStoryResponse.from(getUserStory(backlogId, usId));
    }

    // ---------- Modifier ----------
    public UserStoryResponse modifier(Long backlogId, Long usId, UserStoryRequest req) {
        UserStory us = getUserStory(backlogId, usId);
        us.setTitre(req.titre());
        us.setEnTantQue(req.enTantQue());
        us.setJeVeux(req.jeVeux());
        us.setAfinDe(req.afinDe());
        us.setDescription(req.description());
        us.setPriorite(req.priorite());
        us.setStoryPoints(req.storyPoints());
        if (req.status() != null) us.setStatus(req.status());
        us.setEpic(resolveEpic(req.epicId(), backlogId));
        return UserStoryResponse.from(us);
    }

    // ---------- Prioriser ----------
    public UserStoryResponse prioriserUserStory(Long backlogId, Long usId, Priority priorite) {
        ProductBacklog backlog = getBacklog(backlogId);
        UserStory us = getUserStory(backlogId, usId);
        backlog.prioriserUserStory(us, priorite);
        return UserStoryResponse.from(us);
    }

    // ---------- Supprimer ----------
    public void supprimerUserStory(Long backlogId, Long usId) {
        ProductBacklog backlog = getBacklog(backlogId);
        UserStory us = getUserStory(backlogId, usId);
        backlog.supprimerUserStory(us);
    }

    // ---------- Helpers ----------
    private ProductBacklog getBacklog(Long id) {
        return backlogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Backlog introuvable : " + id));
    }

    private UserStory getUserStory(Long backlogId, Long usId) {
        UserStory us = userStoryRepository.findById(usId)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable : " + usId));
        if (!us.getProductBacklog().getId().equals(backlogId))
            throw new ResourceNotFoundException("User Story " + usId + " absente du backlog " + backlogId);
        return us;
    }

    private Epic resolveEpic(Long epicId, Long backlogId) {
        if (epicId == null) return null;
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic introuvable : " + epicId));
        if (!epic.getProductBacklog().getId().equals(backlogId))
            throw new BusinessException("Cet Epic n'appartient pas à ce Product Backlog");
        return epic;
    }
}
