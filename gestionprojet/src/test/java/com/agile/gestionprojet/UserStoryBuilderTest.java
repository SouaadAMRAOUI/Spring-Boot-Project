package com.agile.gestionprojet;

import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import com.agile.gestionprojet.model.ProductBacklog;
import com.agile.gestionprojet.model.UserStory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserStoryBuilderTest {

    @Test
    void builderAppliqueLesValeursParDefaut() {
        UserStory us = UserStory.builder().titre("Connexion").build();
        assertEquals(Status.TODO, us.getStatus());
        assertEquals(Priority.SHOULD_HAVE, us.getPriorite());
        assertNotNull(us.getTestsAcceptation());
    }

    @Test
    void methodesDuProductBacklog() {
        ProductBacklog pb = ProductBacklog.builder().nom("Backlog").build();
        UserStory us = UserStory.builder().titre("Connexion").build();

        pb.ajouterUserStory(us);
        assertEquals(1, pb.getUserStories().size());
        assertSame(pb, us.getProductBacklog());

        pb.prioriserUserStory(us, Priority.MUST_HAVE);
        assertEquals(Priority.MUST_HAVE, us.getPriorite());

        pb.supprimerUserStory(us);
        assertTrue(pb.getUserStories().isEmpty());
    }
}
