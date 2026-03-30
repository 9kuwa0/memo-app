package com.example.demo.dto.request;

import lombok.Data;

@Data
public class UserRegistrationDto {

	private String name;
	private String email;
	private String password;
	private String passwordConfirmation;
}
