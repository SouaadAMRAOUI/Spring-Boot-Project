package com.agile.gestionprojet.controller;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.service.ProjetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjetResponse create(@Valid @RequestBody ProjetRequest req) { return service.create(req); }

    @GetMapping
    public List<ProjetResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public ProjetResponse findById(@PathVariable Long id) { return service.findById(id); }
}
