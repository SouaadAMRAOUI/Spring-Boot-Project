package com.agile.gestionprojet.service;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.exception.ResourceNotFoundException;
import com.agile.gestionprojet.model.Epic;
import com.agile.gestionprojet.model.ProductBacklog;
import com.agile.gestionprojet.repository.EpicRepository;
import com.agile.gestionprojet.repository.ProductBacklogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository backlogRepository;

    public EpicResponse create(Long backlogId, EpicRequest req) {
        ProductBacklog backlog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new ResourceNotFoundException("Product Backlog introuvable : " + backlogId));
        Epic epic = Epic.builder()
                .titre(req.titre())
                .description(req.description())
                .productBacklog(backlog)
                .build();
        return EpicResponse.from(epicRepository.save(epic));
    }

    @Transactional(readOnly = true)
    public List<EpicResponse> findByBacklog(Long backlogId) {
        if (!backlogRepository.existsById(backlogId))
            throw new ResourceNotFoundException("Product Backlog introuvable : " + backlogId);
        return epicRepository.findByProductBacklogId(backlogId).stream()
                .map(EpicResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EpicResponse findById(Long backlogId, Long epicId) {
        return EpicResponse.from(getOrThrow(backlogId, epicId));
    }

    public EpicResponse update(Long backlogId, Long epicId, EpicRequest req) {
        Epic epic = getOrThrow(backlogId, epicId);
        epic.setTitre(req.titre());
        epic.setDescription(req.description());
        return EpicResponse.from(epic);
    }

    public void delete(Long backlogId, Long epicId) {
        Epic epic = getOrThrow(backlogId, epicId);
        // les User Stories restent dans le backlog, elles perdent juste leur Epic
        epic.getUserStories().forEach(us -> us.setEpic(null));
        epicRepository.delete(epic);
    }

    private Epic getOrThrow(Long backlogId, Long epicId) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic introuvable : " + epicId));
        if (!epic.getProductBacklog().getId().equals(backlogId))
            throw new ResourceNotFoundException("Epic " + epicId + " absent du backlog " + backlogId);
        return epic;
    }
}
