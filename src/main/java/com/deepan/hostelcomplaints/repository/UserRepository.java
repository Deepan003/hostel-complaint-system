package com.deepan.hostelcomplaints.repository;

import com.deepan.hostelcomplaints.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data writes the SQL for us from the method name:
 * findByEmail  ->  SELECT * FROM app_users WHERE email = ?
 */
public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
