package com.java25.java25_springboot4_cassandra.repositories;


import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import com.java25.java25_springboot4_cassandra.entities.Role;

public interface RoleRepository  extends ReactiveCassandraRepository<Role, String> {

}
