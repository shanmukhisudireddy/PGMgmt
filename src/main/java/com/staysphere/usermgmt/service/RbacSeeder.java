package com.staysphere.usermgmt.service;

import javax.sql.DataSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class RbacSeeder {

    public void seedDefaultRolesAndPermissions(DataSource dataSource) {

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        DataSourceTransactionManager transactionManager =
                new DataSourceTransactionManager(dataSource);

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        transactionTemplate.execute(status -> {

            List<String> permissionNames = List.of(
                "USER_CREATE",
                "USER_UPDATE",
                "USER_ACTIVATE",
                "PROPERTY_MANAGE",
                "ROOM_VIEW",
                "ROOM_ALLOCATE",
                "CHECK_IN",
                "CHECK_OUT",
                "PAYMENT_VIEW",
                "PAYMENT_MANAGE",
                "COMPLAINT_CREATE",
                "COMPLAINT_MANAGE",
                "RESIDENT_PROFILE_VIEW",
                "AGREEMENT_VIEW"
            );

            Map<String, Long> permissionIds = new LinkedHashMap<>();

            // Seed permissions
            for (String permissionName : permissionNames) {

                jdbcTemplate.update("""
                    INSERT INTO permissions (permission_name)
                    SELECT ?
                    WHERE NOT EXISTS (
                        SELECT 1
                        FROM permissions
                        WHERE permission_name = ?
                    )
                    """, permissionName, permissionName);

                Long permissionId = jdbcTemplate.queryForObject(
                    """
                    SELECT permission_id
                    FROM permissions
                    WHERE permission_name = ?
                    """,
                    Long.class,
                    permissionName
                );

                permissionIds.put(permissionName, permissionId);
            }

            // Define default roles and permissions
            Map<String, List<String>> rolePermissions =
                    new LinkedHashMap<>();

            // Company Admin receives all permissions
            rolePermissions.put("COMPANY_ADMIN", permissionNames);

            rolePermissions.put("STAFF", List.of(
                "ROOM_VIEW",
                "ROOM_ALLOCATE",
                "CHECK_IN",
                "CHECK_OUT",
                "COMPLAINT_MANAGE"
            ));

            rolePermissions.put("ACCOUNTANT", List.of(
                "PAYMENT_VIEW",
                "PAYMENT_MANAGE"
            ));

            rolePermissions.put("RESIDENT", List.of(
                "RESIDENT_PROFILE_VIEW",
                "PAYMENT_VIEW",
                "AGREEMENT_VIEW",
                "COMPLAINT_CREATE"
            ));

            // Seed roles and role-permission mappings
            for (Map.Entry<String, List<String>> entry
                    : rolePermissions.entrySet()) {

                String roleName = entry.getKey();

                jdbcTemplate.update("""
                    INSERT INTO roles (role_name)
                    SELECT ?
                    WHERE NOT EXISTS (
                        SELECT 1
                        FROM roles
                        WHERE role_name = ?
                    )
                    """, roleName, roleName);

                Long roleId = jdbcTemplate.queryForObject(
                    """
                    SELECT role_id
                    FROM roles
                    WHERE role_name = ?
                    """,
                    Long.class,
                    roleName
                );

                for (String permissionName : entry.getValue()) {

                    Long permissionId =
                            permissionIds.get(permissionName);

                    jdbcTemplate.update("""
                        INSERT INTO role_permissions
                            (role_id, permission_id)
                        SELECT ?, ?
                        WHERE NOT EXISTS (
                            SELECT 1
                            FROM role_permissions
                            WHERE role_id = ?
                            AND permission_id = ?
                        )
                        """,
                        roleId,
                        permissionId,
                        roleId,
                        permissionId
                    );
                }
            }

            return null;
        });

        System.out.println(
            "Tenant RBAC initialized successfully."
        );
    }
}