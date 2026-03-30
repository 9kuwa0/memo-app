package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityConfig{
	
	@Bean
	public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
	    return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
	}
	
	@Bean
	public org.springframework.security.web.SecurityFilterChain filterChain(
	    org.springframework.security.config.annotation.web.builders.HttpSecurity http
	) throws Exception {
	    http
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers(
	            		"/registration",
	            		"/login",
	            		"/h2-console/**",
	            		"/css/**",
	            		"/js/**",
	            		"/images/**"
	            		).permitAll()
	            .anyRequest().authenticated()
	        )
	        .formLogin(form -> form
	            .loginPage("/login")
	            .loginProcessingUrl("/login")
	            .usernameParameter("email")
	            .passwordParameter("password")
	            .defaultSuccessUrl("/home", true)
	            .permitAll()
	        )
	        .logout(logout -> logout.permitAll())
	        .csrf(csrf -> csrf
	                .ignoringRequestMatchers("/h2-console/**")
	            )
	            .headers(headers -> headers
	                .frameOptions(frame -> frame.sameOrigin())
	            );
	    return http.build();
	}
}
