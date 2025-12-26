package com.java25.java25_springboot4_cassandra;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class Java25Springboot4CassandraApplication {

	@Bean
	public ModelMapper modelMapper() {
	        return new ModelMapper();
	}	
	
	@Bean
	public RestTemplate getRestTemplate() {
	      return new RestTemplate();
	}	
	
	
	
	public static void main(String[] args) {
		SpringApplication.run(Java25Springboot4CassandraApplication.class, args);
	}

}
