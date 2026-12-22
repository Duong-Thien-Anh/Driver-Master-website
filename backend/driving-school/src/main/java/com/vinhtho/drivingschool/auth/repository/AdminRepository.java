package com.vinhtho.drivingschool.auth.repository;

import com.vinhtho.drivingschool.auth.entity.AdminUser;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<AdminUser,UUID> {
    Optional<AdminUser> findByEmailAndActiveTrue(String email);
}
