package com.example.advancerag;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.advancerag.service.IngestionService;

import lombok.RequiredArgsConstructor;

@SpringBootApplication
@RequiredArgsConstructor
public class AdvanceRagApplication implements CommandLineRunner{
	private final IngestionService ingestionService;

	public static void main(String[] args) {
		SpringApplication.run(AdvanceRagApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		ingestionService.initializePgVectorStore();
	}

}
