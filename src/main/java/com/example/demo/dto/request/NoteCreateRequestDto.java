package com.example.demo.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class NoteCreateRequestDto {
	
	private Long id;

	@NotBlank(message="タイトルを入力してください")
	@Size(max=255, message="タイトルは255文字以下にしてください")
	private String title;
	
	@NotBlank(message="本文を入力してください")
	private String content;
	
	@NotNull(message="カテゴリーを選択してください")
	@Min(value=2, message="カテゴリーを選択してください")
	private Long categoryId;
}
