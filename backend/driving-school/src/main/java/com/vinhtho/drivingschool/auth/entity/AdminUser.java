package com.vinhtho.drivingschool.auth.entity;

import com.vinhtho.drivingschool.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name="users")
@Getter
public class AdminUser extends BaseEntity {
    private String email, passwordHash, fullName, role;
    private boolean active;
    protected AdminUser() {}
    public AdminUser(String email, String hash) {
        this.email=email;
        passwordHash=hash;
        fullName="Administrator";
        role="ADMIN";
        active=true;
    }
}
