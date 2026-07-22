// services/JmsClient.java
package com.java25.java25_springboot4_cassandra.services;

import org.springframework.jms.core.JmsClient;
import org.springframework.stereotype.Component;

@Component
public class JmsClientService {

    private final JmsClient jmsClient;

    // Use modern constructor injection over @Autowired field injection
    public JmsClientService(JmsClient jmsClient) {
        this.jmsClient = jmsClient;
    }

    public void sendMessage(String queueName, String message) {
        // Modern, readable fluent API style
        this.jmsClient.destination(queueName)
                      .send(message); 
    }
}
