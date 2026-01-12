package com.project.ecommerce.repo;

import com.project.ecommerce.entity.Role;
import com.project.ecommerce.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    public Role findByRoleName(RoleType roleName);
}
