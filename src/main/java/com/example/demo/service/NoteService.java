package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.NoteCreateRequestDto;
import com.example.demo.entity.Category;
import com.example.demo.entity.Note;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.NoteRepository;
import com.example.demo.repository.UserRepository;

@Service
public class NoteService {
	@Autowired
	private NoteRepository noteRepository;
	
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;

	public List<Note> getNoteAll(){
		Sort sort = Sort.by("createdAt").descending();
		return noteRepository.findAll(sort);
	}
	
	public Note getNote(Long id) {
		return noteRepository.findById(id).orElse(null);
	}
	
	public Note createNote(NoteCreateRequestDto noteCreateRequestDto) {
		Note note = new Note();
		note.setTitle(noteCreateRequestDto.getTitle());
		note.setContent(noteCreateRequestDto.getContent());
		
		Category category = categoryRepository.findById(noteCreateRequestDto.getCategoryId()).orElseThrow();
		note.setCategory(category);
		
	    String email = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getName();
	    User user = userRepository.findByEmail(email).orElse(null);
		note.setUser(user);
		
	    LocalDateTime now = LocalDateTime.now();
	    note.setCreatedAt(now);
	    note.setUpdatedAt(now);
		
		return noteRepository.save(note);
	}
	
	public Note updateNote(Long id, NoteCreateRequestDto noteCreateRequestDto) {
        Note note = noteRepository.findById(id).orElse(null);
        note.setTitle(noteCreateRequestDto.getTitle());
        note.setContent(noteCreateRequestDto.getContent());
        
        Category category = categoryRepository.findById(noteCreateRequestDto.getCategoryId()).orElse(null);
        note.setCategory(category);
        
	    String email = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getName();
	    User loginUser = userRepository.findByEmail(email).orElse(null);
	    
		if (note.getTitle() == null || note.getTitle().isBlank()) {
			throw new RuntimeException("タイトルを入力してください");
		}
		if (note.getTitle().length()>255) {
			throw new RuntimeException("タイトルは255文字以下で入力してください");
		}
		if (note.getContent() == null || note.getContent().isBlank()) {
			throw new RuntimeException("本文を入力してください");
		}
		if (noteCreateRequestDto.getCategoryId() == 1L) {
			throw new RuntimeException("カテゴリーを選択してください");
		}
	    if (!note.getUser().getId().equals(loginUser.getId())) {
	        throw new RuntimeException("自分の投稿しか編集できません");
	    }
        
        return noteRepository.save(note);
    }
	
	public void deleteNote(Long id) {
	    Note note = noteRepository.findById(id).orElse(null);
	    String email = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getName();
	    User loginUser = userRepository.findByEmail(email).orElse(null);

	    if (!note.getUser().getId().equals(loginUser.getId())) {
	        throw new RuntimeException("自分の投稿しか削除できません");
	    }
	    
	    noteRepository.delete(note);
	}
}
