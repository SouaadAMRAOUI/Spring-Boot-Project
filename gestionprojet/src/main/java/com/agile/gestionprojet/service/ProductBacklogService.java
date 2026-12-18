package com.agile.gestionprojet.service;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.exception.BusinessException;
import com.agile.gestionprojet.exception.ResourceNotFoundException;
import com.agile.gestionprojet.model.ProductBacklog;
import com.agile.gestionprojet.model.Projet;
import com.agile.gestionprojet.repository.ProductBacklogRepository;
import com.agile.gestionprojet.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductBacklogService {

    private final ProductBacklogRepository backlogRepository;
    private final ProjetRepository projetRepository;

    public ProductBacklogResponse create(ProductBacklogRequest req) {
        if (req.projetId() == null)
            throw new BusinessException("projetId est obligatoire");
        Projet projet = projetRepository.findById(req.projetId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + req.projetId()));
        if (backlogRepository.existsByProjetId(projet.getId()))
            throw new BusinessException("Ce projet possède déjà un Product Backlog");

        ProductBacklog backlog = ProductBacklog.builder()
                .nom(req.nom())
                .projet(projet)
                .build();
        return ProductBacklogResponse.from(backlogRepository.save(backlog));
    }

    @Transactional(readOnly = true)
    public List<ProductBacklogResponse> findAll() {
        return backlogRepository.findAll().stream().map(ProductBacklogResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductBacklogResponse findById(Long id) {
        return ProductBacklogResponse.from(getOrThrow(id));
    }

    public ProductBacklogResponse update(Long id, ProductBacklogRequest req) {
        ProductBacklog backlog = getOrThrow(id);
        backlog.setNom(req.nom());
        return ProductBacklogResponse.from(backlog);
    }

    public void delete(Long id) {
        backlogRepository.delete(getOrThrow(id));   // cascade : epics + user stories
    }

    private ProductBacklog getOrThrow(Long id) {
        return backlogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Backlog introuvable : " + id));
    }
}
