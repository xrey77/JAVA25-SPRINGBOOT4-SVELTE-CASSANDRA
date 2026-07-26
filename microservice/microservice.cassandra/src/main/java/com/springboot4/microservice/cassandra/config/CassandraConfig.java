package com.springboot4.microservice.cassandra.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cassandra.config.AbstractReactiveCassandraConfiguration;
import org.springframework.data.cassandra.config.DriverConfigLoaderBuilderConfigurer;
import org.springframework.data.cassandra.config.EnableReactiveCassandraAuditing;
// import org.springframework.data.cassandra.config.SchemaAction;
import org.springframework.data.cassandra.config.SessionBuilderConfigurer;
import org.springframework.data.cassandra.repository.config.EnableReactiveCassandraRepositories;

import com.datastax.oss.driver.api.core.config.DefaultDriverOption;

@Configuration
@EnableReactiveCassandraAuditing
@EnableReactiveCassandraRepositories(basePackages = "com.springboot4.microservice.cassandra.repositories")
public class CassandraConfig extends AbstractReactiveCassandraConfiguration {

    @Value("${spring.cassandra.username}")
    private String username;

    @Value("${spring.cassandra.password}")
    private String password;

    @Override
    protected String getKeyspaceName() {
        return "springboot4";
    }

    @Override
    protected SessionBuilderConfigurer getSessionBuilderConfigurer() {
        return (builder) -> builder.withAuthCredentials(username, password);
    }
    
    @Override
    public String getContactPoints() {
        return "127.0.0.1";
    }

    @Override
    protected String getLocalDataCenter() {
        return "datacenter1";
    }
            
    @Override
    protected DriverConfigLoaderBuilderConfigurer getDriverConfigLoaderBuilderConfigurer() {
        return (builder) -> builder
            .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, Duration.ofSeconds(10));
    }       
}