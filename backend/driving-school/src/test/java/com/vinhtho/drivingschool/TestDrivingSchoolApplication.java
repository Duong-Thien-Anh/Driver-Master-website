package com.vinhtho.drivingschool;

import org.springframework.boot.SpringApplication;

public class TestDrivingSchoolApplication {

	public static void main(String[] args) {
		SpringApplication.from(DrivingSchoolApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
