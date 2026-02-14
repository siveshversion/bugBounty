package com.bugbounty.app.repository;

import com.bugbounty.app.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    UserEntity findByUsername(String username);
    
    // Using standard find for safe implementation, 
    // functionality for SQLi will be in the controller/custom repository logic using DataManager/EntityManager
}
