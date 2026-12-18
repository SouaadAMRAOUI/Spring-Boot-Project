package com.agile.gestionprojet.controller;

import com.agile.gestionprojet.dto.*;
import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import com.agile.gestionprojet.service.UserStoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/product-backlogs/{backlogId}/user-stories")
@RequiredArgsConstructor
public class UserStoryController {

    private final UserStoryService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public UserStoryResponse ajouter(@PathVariable Long backlogId,
                                     @Valid @RequestBody UserStoryRequest req) {
        return service.ajouterUserStory(backlogId, req);
    }

    // GET .../user-stories?priorite=MUST_HAVE&status=TODO&epicId=1
    @GetMapping
    public List<UserStoryResponse> lister(@PathVariable Long backlogId,
                                          @RequestParam(required = false) Priority priorite,
                                          @RequestParam(required = false) Status status,
                                          @RequestParam(required = false) Long epicId) {
        return service.lister(backlogId, priorite, status, epicId);
    }

    @GetMapping("/{usId}")
    public UserStoryResponse findById(@PathVariable Long backlogId, @PathVariable Long usId) {
        return service.findById(backlogId, usId);
    }

    @PutMapping("/{usId}")
    public UserStoryResponse modifier(@PathVariable Long backlogId, @PathVariable Long usId,
                                      @Valid @RequestBody UserStoryRequest req) {
        return service.modifier(backlogId, usId, req);
    }

    @PatchMapping("/{usId}/priorite")
    public UserStoryResponse prioriser(@PathVariable Long backlogId, @PathVariable Long usId,
                                       @Valid @RequestBody PrioriteRequest req) {
        return service.prioriserUserStory(backlogId, usId, req.priorite());
    }

    @DeleteMapping("/{usId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long backlogId, @PathVariable Long usId) {
        service.supprimerUserStory(backlogId, usId);
    }
}
