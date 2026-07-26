package com.springboot4.microservice.cassandra.repositories;


import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import com.springboot4.microservice.cassandra.entities.Role;

public interface RoleRepository  extends ReactiveCassandraRepository<Role, String> {

}
