package com.agile.gestionprojet.repository;

import com.agile.gestionprojet.model.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserStoryRepository
        extends JpaRepository<UserStory, Long>, JpaSpecificationExecutor<UserStory> {}
