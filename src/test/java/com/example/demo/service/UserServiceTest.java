package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
	
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;
    
    private User user;
    
    @BeforeEach
    void setUser() {
    	user = new User();
    	
		user.setName("鈴木次郎");
		user.setEmail("test@example.com");
		user.setPassword("a");
		user.setPasswordConfirmation(user.getPassword());
    }
	
//    新規登録正常系
	@Test
	void 必要な項目が揃っているとUserを登録できる() {
	    when(passwordEncoder.encode("a")).thenReturn("encodedPassword");
	    when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

	    User result = userService.createUser(user);

	    assertNotNull(result);
	    assertEquals("鈴木次郎", result.getName());
	    assertEquals("test@example.com", result.getEmail());
	    assertEquals("encodedPassword", result.getPassword());

	    verify(userRepository, times(1)).save(any(User.class));
	}
	
//	新規登録異常系
	@Test
	void 名前がないと登録できない() {
		user.setName(null);
	    assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void 名前が256文字以上だと登録できない(){
		user.setName("a".repeat(256));
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void メールアドレスがないと登録できない() {
		user.setEmail(null);
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void メールアドレスが256文字以上だと登録できない(){
		user.setEmail("a".repeat(200)+"@"+"b".repeat(55));
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void メールアドレスにアットマークがないと登録できない(){
		user.setEmail("test_example.com");
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void パスワードがないと登録できない() {
		user.setPassword(null);
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void パスワードが256文字以上だと登録できない(){
		user.setPassword("a".repeat(256));
	    user.setPasswordConfirmation(user.getPassword());
		assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
	@Test
	void 確認用パスワードがパスワードと一致していないと登録できない() {
		  user.setPasswordConfirmation("b");
		  assertThrows(RuntimeException.class,() -> userService.createUser(user));
	}
	
//	ログイン正常系
	@Test
	void 必要な項目があればログインできる() {
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    UserDetails result = userService.loadUserByUsername("test@example.com");
	    assertEquals("test@example.com", result.getUsername());
	}
	
	
//	ログイン異常系
	@Test
	void ユーザーがいなければログインできない() {
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
	    assertThrows(UsernameNotFoundException.class,() -> userService.loadUserByUsername("test@example.com"));
	}
}
