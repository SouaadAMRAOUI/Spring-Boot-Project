package com.agile.gestionprojet.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "test_acceptation")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TestAcceptation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // "when" et "then" sont des mots réservés SQL, d'où les noms de colonnes
    @Column(name = "given_clause", length = 1000)
    private String given;

    @Column(name = "when_clause", length = 1000)
    private String when;

    @Column(name = "then_clause", length = 1000)
    private String then;

    private boolean valide;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_story_id")
    private UserStory userStory;
}
