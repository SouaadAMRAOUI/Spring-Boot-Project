package com.agile.gestionprojet.model;

import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_story")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserStory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    private String enTantQue;
    private String jeVeux;
    private String afinDe;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Priority priorite = Priority.SHOULD_HAVE;

    private int storyPoints;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.TODO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    @ManyToOne(fetch = FetchType.LAZY)          // optionnel : une US peut ne pas avoir d'Epic
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TestAcceptation> testsAcceptation = new ArrayList<>();

    // TODO étape suivante : sprintBacklog (ManyToOne) et taches (OneToMany)
}
