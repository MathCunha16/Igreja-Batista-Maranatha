package br.com.maranatha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ApiIgrejaBatistaMaranathaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiIgrejaBatistaMaranathaApplication.class, args);
	}

}
