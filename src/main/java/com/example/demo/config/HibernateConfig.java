package com.example.demo.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

//import javax.sql.DataSource;
//import java.util.Properties;
//
//@Configuration
//@EnableJpaRepositories(basePackages = "com.example.demo.repository")
//public class HibernateConfig {
//    @Bean
//    public DataSource dataSource() {
//        DriverManagerDataSource ds = new DriverManagerDataSource();
//        ds.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
//        ds.setUrl("jdbc:sqlserver://localhost:1433;databaseName=VangMaDB;encrypt=false");
//        ds.setUsername("sa");
//        ds.setPassword("123");
//        return ds;
//    }
//
//    @Bean
//    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
//        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
//        emf.setDataSource(dataSource());
//        emf.setPackagesToScan("com.example.vangma.model");
//        emf.setJpaProperties(jpaProperties());
//        return emf;
//    }
//
//    private Properties jpaProperties() {
//        Properties props = new Properties();
//        props.put("hibernate.dialect", "org.hibernate.dialect.SQLServerDialect");
//        props.put("hibernate.hbm2ddl.auto", "update");
//        return props;
//    }
//
//    @Bean
//    public PlatformTransactionManager transactionManager() {
//        return new JpaTransactionManager(entityManagerFactory().getObject());
//    }
//}
