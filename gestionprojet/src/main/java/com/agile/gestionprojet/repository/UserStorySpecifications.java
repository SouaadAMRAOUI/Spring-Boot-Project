package com.agile.gestionprojet.repository;

import com.agile.gestionprojet.enums.Priority;
import com.agile.gestionprojet.enums.Status;
import com.agile.gestionprojet.model.UserStory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.List;

public class UserStorySpecifications {

    public static Specification<UserStory> filtre(Long backlogId, Priority priorite,
                                                  Status status, Long epicId) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("productBacklog").get("id"), backlogId));
            if (priorite != null) p.add(cb.equal(root.get("priorite"), priorite));
            if (status != null)   p.add(cb.equal(root.get("status"), status));
            if (epicId != null)   p.add(cb.equal(root.get("epic").get("id"), epicId));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
