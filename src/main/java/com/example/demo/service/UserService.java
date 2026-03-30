package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Validated
@Service
public class UserService implements UserDetailsService{
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
	
	public User createUser(User user) {
		if (user.getName() == null || user.getName().isBlank()) {
			throw new RuntimeException("名前を入力してください");
		}
		if (user.getName().length()>255) {
			throw new RuntimeException("名前は255文字以下で入力してください");
		}
		if (user.getEmail() == null || user.getEmail().isBlank()) {
			throw new RuntimeException("メールアドレスを入力してください");
		}
		if (user.getEmail().length()>255) {
			throw new RuntimeException("メールアドレスは255文字以下で入力してください");
		}
		if (!user.getEmail().contains("@")) {
			throw new RuntimeException("メールアドレスに@マークがありません");
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			throw new RuntimeException("パスワードを入力してください");
		}
		if (user.getPassword().length()>255) {
			throw new RuntimeException("パスワードは255文字以下で入力してください");
		}
	    if (!user.getPassword().equals(user.getPasswordConfirmation())) {
	        throw new RuntimeException("パスワードが一致しません");
	    }

	    user.setPassword(passwordEncoder.encode(user.getPassword()));
	    
	    LocalDateTime now = LocalDateTime.now();
	    user.setCreatedAt(now);
	    user.setUpdatedAt(now);
		return userRepository.save(user);
	}
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
		User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("ユーザーがいません"));
		return new org.springframework.security.core.userdetails.User(
				user.getEmail(),
				user.getPassword(),
				List.of()
				);
	}
}
