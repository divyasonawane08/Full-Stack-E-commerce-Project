package com.ecommerce.backend.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataSourceConfig {

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Value("${spring.datasource.driver-class-name:com.mysql.cj.jdbc.Driver}")
    private String driverClassName;

    private final List<HikariDataSource> created = new ArrayList<>();

    @Bean
    @Primary
    public DataSource dataSource() {
        // Try the configured env credentials first (Spring will substitute DB_USERNAME/DB_PASSWORD),
        // then try common fallbacks so both you and your client can run the app locally.
        // Order: (env vars) -> root/himanshu@123 -> root/root
        List<Credential> candidates = new ArrayList<>();

        // Use environment-substituted properties if present (Spring placeholder behavior will leave blanks if not set)
        String envUser = System.getenv("DB_USERNAME");
        String envPass = System.getenv("DB_PASSWORD");
        if (envUser != null && !envUser.isBlank()) {
            candidates.add(new Credential(envUser, envPass == null ? "" : envPass));
        }

        // Also try values from system properties (in case Maven/IDE provided them)
        String propUser = System.getProperty("DB_USERNAME");
        String propPass = System.getProperty("DB_PASSWORD");
        if (propUser != null && !propUser.isBlank()) {
            candidates.add(new Credential(propUser, propPass == null ? "" : propPass));
        }

        // Fallbacks: the two passwords you mentioned
        candidates.add(new Credential("root", "himanshu@123"));
        candidates.add(new Credential("root", "root"));

        // As a last resort try anonymous/blank password for root
        candidates.add(new Credential("root", ""));

        Exception lastEx = null;
        for (Credential c : candidates) {
            HikariDataSource ds = new HikariDataSource();
            ds.setJdbcUrl(jdbcUrl);
            ds.setDriverClassName(driverClassName);
            ds.setUsername(c.username);
            ds.setPassword(c.password == null ? "" : c.password);
            // small pool for startup
            ds.setMinimumIdle(0);
            ds.setMaximumPoolSize(5);
            try (Connection conn = ds.getConnection()) {
                // successful connection
                created.add(ds);
                // mark this as the one to return; keep reference to others so they can be closed
                closeUnusedExcept(ds);
                return ds;
            } catch (Exception ex) {
                lastEx = ex;
                try { ds.close(); } catch (Exception ignore) {}
            }
        }

        // If none worked, throw runtime exception with the last cause so Spring fails fast with informative error
        RuntimeException re = new RuntimeException("Unable to connect to the database using any of the configured credentials", lastEx);
        throw re;
    }

    private void closeUnusedExcept(HikariDataSource keep) {
        for (HikariDataSource ds : created) {
            if (ds != keep) {
                try { ds.close(); } catch (Exception ignore) {}
            }
        }
        created.clear();
        created.add(keep);
    }

    @PreDestroy
    public void destroy() {
        for (HikariDataSource ds : created) {
            try { ds.close(); } catch (Exception ignore) {}
        }
        created.clear();
    }

    private static final class Credential {
        final String username;
        final String password;
        Credential(String u, String p) { this.username = u; this.password = p; }
    }
}
