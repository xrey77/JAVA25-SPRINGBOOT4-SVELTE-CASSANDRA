package com.springboot4.microservice.cassandra.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping(value = "/{path:[^\\.]*}")
	public String index() {
        return "forward:/index.html";
	}
}