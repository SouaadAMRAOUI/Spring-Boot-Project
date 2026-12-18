package com.agile.gestionprojet.controller;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.service.ProductBacklogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/product-backlogs")
@RequiredArgsConstructor
public class ProductBacklogController {

    private final ProductBacklogService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProductBacklogResponse create(@Valid @RequestBody ProductBacklogRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<ProductBacklogResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public ProductBacklogResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public ProductBacklogResponse update(@PathVariable Long id,
                                         @Valid @RequestBody ProductBacklogRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
