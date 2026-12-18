package com.agile.gestionprojet.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "epic")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Epic {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    // Pas de cascade : supprimer un Epic ne supprime pas ses User Stories
    @OneToMany(mappedBy = "epic")
    @Builder.Default
    private List<UserStory> userStories = new ArrayList<>();
}
