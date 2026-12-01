package com.staysphere.tenant.migration;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Service;

import com.staysphere.tenant.config.TenantDataSourceProvisioningManager;

import java.util.UUID;

@Service 
public class TenantSchemaMigrationService {

    private final TenantDataSourceProvisioningManager tenantDataSourceProvisioningManager;

    public TenantSchemaMigrationService(TenantDataSourceProvisioningManager tenantDataSourceProvisioningManager){
        this.tenantDataSourceProvisioningManager = tenantDataSourceProvisioningManager;
    }

    public void migrateTenantSchema(UUID tenantId){
        DataSource dataSource = tenantDataSourceProvisioningManager.getDataSource(tenantId);
        try{
        Flyway flyway = Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load();
        flyway.migrate();
        tenantDataSourceProvisioningManager.removeDataSource(tenantId);
    }
    finally {
            tenantDataSourceProvisioningManager.removeDataSource(tenantId);
        }
    }
    

}