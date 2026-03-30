package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Entity
@Table(name="users")
@Data
public class User {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message="名前を入力してください")
	@Size(max=255)
	private String name;
	
	@NotBlank(message="メールアドレスを入力してください")
	@Email(message="@が必須です")
	@Size(max=255)
	private String email;
	
	@NotBlank(message="パスワードを入力してください")
	@Size(max=255)
	private String password;
	
	@Transient
	@NotBlank(message="確認用パスワードを入力してください")
	@Size(max=255)
	private String passwordConfirmation;
	
	@Column(name="created_at")
	private LocalDateTime createdAt;
	
	@Column(name="updated_at")
	private LocalDateTime updatedAt;
}
