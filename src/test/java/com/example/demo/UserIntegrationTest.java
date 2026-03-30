package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import jakarta.servlet.ServletException;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class UserIntegrationTest {
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	UserService userService;
	
	@Autowired
	MockMvc mockMvc;
	
//	新規登録テスト
	@Test
	void 必要な項目があればユーザー登録ができる() throws Exception{

        mockMvc.perform(post("/registration")
                .with(csrf())
                .param("name","鈴木次郎")
                .param("email","test@example.com")
                .param("password","a")
                .param("passwordConfirmation","a"))
        		.andExpect(status().is3xxRedirection());
	}
	
	@Test
	void ユーザー名がないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("email","test@example.com")
	                .param("password","a")
	                .param("passwordConfirmation","a"));
	    });
	}
	
	@Test
	void ユーザー名が256文字以上だと登録できない() throws Exception{
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴".repeat(256))
	                .param("email","test@example.com")
	                .param("password","a")
	                .param("passwordConfirmation","a"));
	    });
	}
	
	@Test
	void メールアドレスがないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("password","a")
	                .param("passwordConfirmation","a"));
	    });
	}
	
	@Test
	void メールアドレスが256文字以上だと登録できない() {
	    assertThrows(ServletException.class, () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","a".repeat(100)+"@"+"b".repeat(55))
	                .param("password","a")
	                .param("passwordConfirmation","a"));
	    });
	    System.out.println("a".repeat(100)+"@"+"b".repeat(55));
	}
	
	@Test
	void メールアドレスにアットマークがないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","test_example.com")
	                .param("password","a")
	                .param("passwordConfirmation","a"));
	    });
	}
	
	@Test
	void パスワードがないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","test@example.com")
	                .param("passwordConfirmation","a"));
	    });
	}
	
	void パスワードが256文字以上だと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","test@example.com")
	                .param("password","a".repeat(256))
	                .param("passwordConfirmation","a"));
	    });
	}
	
	@Test
	void 確認用パスワードがないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","test@example.com")
	                .param("password","a"));
	    });
	}
	
	@Test
	void 確認用パスワードがパスワードと一致していないと登録できない() throws Exception {
	    assertThrows(ServletException.class,  () -> {
	        mockMvc.perform(post("/registration")
	                .with(csrf())
	                .param("name","鈴木次郎")
	                .param("email","test@example.com")
	                .param("password","a")
	                .param("passwordConfirmation","b"));
	    });
	}
	
//	ログインテスト
	@Test
	void 正しいメールとパスワードでログインできる() throws Exception {
		User user = new User();
		
		user.setName("鈴木次郎");
		user.setEmail("test@example.com");
		user.setPassword("a");
		user.setPasswordConfirmation(user.getPassword());
		
	    mockMvc.perform(post("/login")
	            .with(csrf())
	            .param("username","test@example.com")
	            .param("password","a"))
	            .andExpect(status().is3xxRedirection());
	}
	
	@Test
	void ユーザーがいなければログインできない() throws Exception {
		User user = new User();
		
		user.setName("鈴木次郎");
		user.setEmail("test@example.com");
		user.setPassword("a");
		user.setPasswordConfirmation(user.getPassword());
		
	    mockMvc.perform(post("/login")
	            .with(csrf())
	            .param("username","nouser@example.com")
	            .param("password","a"))
	            .andExpect(status().is3xxRedirection());
	}
}
