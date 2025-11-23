package xyz.juandiii.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.JdbcSettings;
import org.hibernate.cfg.SchemaToolingSettings;
import org.hibernate.cfg.TransactionSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = {
        "xyz.juandiii.repositories"
})
public class JpaConfig {

    @Bean
    public DataSource dataSource(Environment env) {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(env.getRequiredProperty("db.url"));
        cfg.setUsername(env.getRequiredProperty("db.username"));
        cfg.setPassword(env.getRequiredProperty("db.password"));
        cfg.setMaximumPoolSize(Integer.parseInt(env.getProperty("db.pool.maximumPoolSize", "10")));
        cfg.setMinimumIdle(Integer.parseInt(env.getProperty("db.pool.minimumIdle", "2")));
        cfg.setConnectionTimeout(Integer.parseInt(env.getProperty("db.pool.connectionTimeout", "1000")));
        cfg.setIdleTimeout(Integer.parseInt(env.getProperty("db.pool.idleTimeout", "1000")));
        cfg.setMaxLifetime(Integer.parseInt(env.getProperty("db.pool.maxLifetime", "1000")));
        return new HikariDataSource(cfg);
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource ds, Environment env) {
        HibernateJpaVendorAdapter vendor = new HibernateJpaVendorAdapter();
        vendor.setGenerateDdl(false);
        vendor.setShowSql(Boolean.parseBoolean(env.getProperty("hibernate.show_sql", "false")));

        Map<String, Object> props = new HashMap<>();
        props.put(SchemaToolingSettings.HBM2DDL_AUTO, env.getProperty("hibernate.hbm2ddl.auto", "validate"));
        props.put(SchemaToolingSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, env.getProperty("hibernate.hbm2ddl.auto", "validate"));
        props.put(JdbcSettings.FORMAT_SQL, env.getProperty("hibernate.format_sql", "false"));
        props.put(JdbcSettings.JDBC_TIME_ZONE, env.getProperty("hibernate.jdbc.time_zone", "UTC"));
        props.put(TransactionSettings.JTA_PLATFORM, env.getProperty("hibernate.transaction.jta.platform", "true"));

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(ds);
        emf.setJpaVendorAdapter(vendor);
        emf.setPackagesToScan(env.getRequiredProperty("jpa.packages"));
        emf.setJpaPropertyMap(props);

        return emf;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

//    @Bean
//    public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
//        return new PersistenceExceptionTranslationPostProcessor();
//    }
}
