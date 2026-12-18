package com.agile.gestionprojet.controller;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.service.EpicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/product-backlogs/{backlogId}/epics")
@RequiredArgsConstructor
public class EpicController {

    private final EpicService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public EpicResponse create(@PathVariable Long backlogId, @Valid @RequestBody EpicRequest req) {
        return service.create(backlogId, req);
    }

    @GetMapping
    public List<EpicResponse> findAll(@PathVariable Long backlogId) {
        return service.findByBacklog(backlogId);
    }

    @GetMapping("/{epicId}")
    public EpicResponse findById(@PathVariable Long backlogId, @PathVariable Long epicId) {
        return service.findById(backlogId, epicId);
    }

    @PutMapping("/{epicId}")
    public EpicResponse update(@PathVariable Long backlogId, @PathVariable Long epicId,
                               @Valid @RequestBody EpicRequest req) {
        return service.update(backlogId, epicId, req);
    }

    @DeleteMapping("/{epicId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long backlogId, @PathVariable Long epicId) {
        service.delete(backlogId, epicId);
    }
}
