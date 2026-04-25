package com.studiesai.content_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class ContentServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ContentServiceApplication.class, args);

		List<String> names = new ArrayList<>();

		names.add("Jhon");
		names.add("Katherine");
		names.add("Louis");

		// Output?
		System.out.println("Primer nombre: " + names.get(1));

	}

}
