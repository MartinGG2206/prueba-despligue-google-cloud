package com.agrotech.api.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

@Configuration
@ConditionalOnExpression("T(org.springframework.util.StringUtils).hasText('${CLOUD_SQL_INSTANCE:}')")
public class CloudSqlDataSourceConfig {

    @Bean
    public DataSource cloudSqlDataSource(
            @Value("${CLOUD_SQL_INSTANCE}") String instanceConnectionName,
            @Value("${app.cloud-sql.database-name}") String databaseName,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password,
            @Value("${app.cloud-sql.unix-socket-path:}") String unixSocketPath,
            @Value("${app.cloud-sql.ip-types:PUBLIC,PRIVATE}") String ipTypes,
            @Value("${app.cloud-sql.maximum-pool-size:5}") int maximumPoolSize,
            @Value("${app.cloud-sql.connection-timeout-ms:10000}") long connectionTimeoutMs) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(String.format("jdbc:postgresql:///%s", databaseName));
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(0);
        config.setConnectionTimeout(connectionTimeoutMs);
        config.setPoolName("agrotech-cloud-sql");

        config.addDataSourceProperty("socketFactory", "com.google.cloud.sql.postgres.SocketFactory");
        config.addDataSourceProperty("cloudSqlInstance", instanceConnectionName);
        config.addDataSourceProperty("cloudSqlRefreshStrategy", "lazy");
        config.addDataSourceProperty("ipTypes", ipTypes);

        if (StringUtils.hasText(unixSocketPath)) {
            config.addDataSourceProperty("unixSocketPath", unixSocketPath);
        }

        return new HikariDataSource(config);
    }
}
