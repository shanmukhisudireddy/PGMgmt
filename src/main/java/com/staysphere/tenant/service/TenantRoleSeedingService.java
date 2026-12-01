package com.staysphere.tenant.service;

import javax.sql.DataSource;

import org.springframework.stereotype.Service;

import java.util.UUID;

import com.staysphere.tenant.config.TenantDataSourceProvisioningManager;
import com.staysphere.usermgmt.service.RbacSeeder;

@Service 
public class TenantRoleSeedingService {


    private final TenantDataSourceProvisioningManager tenantDataSourceProvisioningManager;

    private final RbacSeeder rbacSeeder;

    public TenantRoleSeedingService(TenantDataSourceProvisioningManager tenantDataSourceProvisioningManager,
       RbacSeeder rbacSeeder){
        this.tenantDataSourceProvisioningManager = tenantDataSourceProvisioningManager;
        this.rbacSeeder = rbacSeeder;
    }

    public void initiateRoles(UUID tenantId){
        DataSource dataSource = tenantDataSourceProvisioningManager.getDataSource(tenantId);
        try{
        rbacSeeder.seedDefaultRolesAndPermissions(dataSource);
        }
        finally {
            tenantDataSourceProvisioningManager.removeDataSource(tenantId);
        }

    }
}
