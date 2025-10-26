package com.bps.library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class BpsLibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(BpsLibraryApplication.class, args);
		System.out.println("==============================================");
		System.out.println("BPS Library System API berhasil dijalankan!");
		System.out.println("Swagger UI: http://localhost:8080/swagger-ui.html");
		System.out.println("API Docs: http://localhost:8080/v3/api-docs");
		System.out.println("==============================================");
	}
}