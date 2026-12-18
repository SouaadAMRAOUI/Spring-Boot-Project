package com.agile.gestionprojet.model;

import com.agile.gestionprojet.enums.Priority;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_backlog")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ProductBacklog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private LocalDate dateCreation;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id", nullable = false, unique = true)
    private Projet projet;

    @OneToMany(mappedBy = "productBacklog", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Epic> epics = new ArrayList<>();

    @OneToMany(mappedBy = "productBacklog", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserStory> userStories = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (dateCreation == null) dateCreation = LocalDate.now();
    }

    // ---- Méthodes du diagramme de classes ----
    public void ajouterUserStory(UserStory us) {
        userStories.add(us);
        us.setProductBacklog(this);
    }

    // orphanRemoval = true : le retrait de la liste supprime la story en base
    public void supprimerUserStory(UserStory us) {
        userStories.remove(us);
    }

    public void prioriserUserStory(UserStory us, Priority priorite) {
        us.setPriorite(priorite);
    }
}
