package com.agile.gestionprojet.service;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.exception.ResourceNotFoundException;
import com.agile.gestionprojet.model.Projet;
import com.agile.gestionprojet.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjetService {

    private final ProjetRepository projetRepository;

    public ProjetResponse create(ProjetRequest req) {
        Projet projet = Projet.builder()
                .titre(req.titre())
                .description(req.description())
                .dateDebut(req.dateDebut())
                .dateFin(req.dateFin())
                .build();
        return ProjetResponse.from(projetRepository.save(projet));
    }

    @Transactional(readOnly = true)
    public List<ProjetResponse> findAll() {
        return projetRepository.findAll().stream().map(ProjetResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjetResponse findById(Long id) {
        return projetRepository.findById(id).map(ProjetResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + id));
    }
}
