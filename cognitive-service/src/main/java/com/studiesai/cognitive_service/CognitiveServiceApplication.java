package com.studiesai.cognitive_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class CognitiveServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CognitiveServiceApplication.class, args);
	}

}
