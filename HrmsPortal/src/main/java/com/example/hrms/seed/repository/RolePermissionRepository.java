// src/main/java/com/example/hrms/seed/repository/RolePermissionRepository.java
package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.Role;
import com.example.hrms.seed.model.RolePermission;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long>, JpaSpecificationExecutor<RolePermission> {

    List<RolePermission> findByRole(Role role);

    Optional<RolePermission> findByRoleAndModuleNameIgnoreCase(Role role, String moduleName);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from RolePermission rp where rp.role = :role")
    void deleteByRole(@Param("role") Role role);
}
