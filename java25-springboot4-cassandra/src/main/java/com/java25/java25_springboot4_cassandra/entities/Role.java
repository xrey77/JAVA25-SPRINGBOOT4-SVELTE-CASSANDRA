package com.java25.java25_springboot4_cassandra.entities;

import java.util.UUID;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("roles")
public class Role {

	  	@PrimaryKey
	  	private UUID id;
	    private String name;

	    public Role() {}

	    public Role(String name) {
	        this.name = name;
	    }
	    
	    public UUID getId() { return id; }
		public void setId(UUID id) { this.id = id; }	    
	    public String getName() { return name; }
		public void setName(String name) { this.name = name; }
	  
}
