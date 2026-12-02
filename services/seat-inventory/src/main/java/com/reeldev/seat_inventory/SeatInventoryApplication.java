package com.reeldev.seat_inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.kafka.annotation.EnableKafka;
//import org.springframework.kafka.annotation.KafkaListener;

@SpringBootApplication
@EnableScheduling
@EnableKafka 
public class SeatInventoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(SeatInventoryApplication.class, args);
	}

}
