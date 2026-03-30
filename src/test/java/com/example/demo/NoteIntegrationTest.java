package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.request.NoteCreateRequestDto;
import com.example.demo.entity.Category;
import com.example.demo.entity.Note;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.NoteRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NoteService;

@SpringBootTest
@Transactional

public class NoteIntegrationTest {
	
	@Autowired
	NoteService noteService;
	
	@Autowired
	NoteRepository noteRepository;
	
	@Autowired
	CategoryRepository categoryRepository;
	
	@Autowired
	UserRepository userRepository;
	
	private User user;
	private Note note;
	private Category category1;
	private Category category2;
	private Category category3;
	private NoteCreateRequestDto noteCreateRequestDto;
	
	@BeforeEach
	void setup() {
	    noteRepository.deleteAll();
	    categoryRepository.deleteAll();
	    userRepository.deleteAll();
	    
	    category1 = new Category();
	    category1.setName("-----------");
	    categoryRepository.save(category1);
	    
	    category2 = new Category();
	    category2.setName("work");
	    categoryRepository.save(category2);
	    
	    category3 = new Category();
	    category3.setName("private");
	    categoryRepository.save(category3);
	    
        user = new User();
        user.setName("テストユーザー");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setPasswordConfirmation("password");
        userRepository.save(user);
        
        noteCreateRequestDto = new NoteCreateRequestDto();
        noteCreateRequestDto.setTitle("結合テストタイトル");
        noteCreateRequestDto.setContent("結合テスト本文");
        noteCreateRequestDto.setCategoryId(category2.getId());       
        
        note = new Note();
        note.setTitle("結合テストタイトル");
        note.setContent("結合テスト本文");
        note.setCategory(category2);
        note.setUser(user);
        
        Authentication auth = new UsernamePasswordAuthenticationToken("test@example.com", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
	}
	
//	一覧テスト
	@Test
	void ノート一覧が取得できる() {
        noteRepository.save(note);
        List<Note> notes = noteService.getNoteAll();

        assertEquals(1, notes.size());
	}
	
//	作成テスト
	@Test
	void 必要な項目が揃っていると登録できる() {
		Note note = noteService.createNote(noteCreateRequestDto);
				
	    assertEquals("結合テストタイトル", note.getTitle());
	    assertEquals("結合テスト本文", note.getContent());
	}
	
	@Test
	void 作成時タイトルがないと登録できない() {
		noteCreateRequestDto.setTitle(null);
		
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	}
	
	@Test
	void 作成時タイトルが256文字以上だと登録できない() {
		noteCreateRequestDto.setTitle("a".repeat(256));
		
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	}
	
	@Test
	void 作成時本文がないと登録できない() {
		noteCreateRequestDto.setContent(null);
		
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	}
	
	@Test
	void 作成時カテゴリーがーーーだと登録できない() {
		noteCreateRequestDto.setCategoryId(1L);
		
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	}
	
//	更新テスト
	@Test
    void 必要な項目が揃っていればノートが更新できる() {
        noteRepository.save(note);
        
        noteCreateRequestDto.setTitle("newTitle");
        noteCreateRequestDto.setContent("newContent");
        noteCreateRequestDto.setCategoryId(category3.getId());

        Note result = noteService.updateNote(note.getId(), noteCreateRequestDto);

        assertEquals("newTitle", result.getTitle());
        assertEquals("newContent", result.getContent());
        assertEquals(category3.getId(), result.getCategory().getId());
    }
	
	@Test
	void 更新時にタイトルがないと更新できない() {
		noteCreateRequestDto.setTitle(null);
		noteCreateRequestDto.setContent("newContent");
		noteCreateRequestDto.setCategoryId(3L);
		
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	}
	
	@Test
	void 更新時にタイトルが256文字以上だと更新できない() {
		noteCreateRequestDto.setTitle("a".repeat(256));
		noteCreateRequestDto.setContent("newContent");
		noteCreateRequestDto.setCategoryId(3L);
		
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	}
	
	@Test
	void 更新時に本文がないと更新できない() {
		noteCreateRequestDto.setTitle("newTitle");
		noteCreateRequestDto.setContent(null);
		noteCreateRequestDto.setCategoryId(3L);
		
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	}
	
	@Test
	void 更新時に本文が256文字以上だと更新できない() {
		noteCreateRequestDto.setTitle("newTitle");
		noteCreateRequestDto.setContent("a".repeat(256));
		noteCreateRequestDto.setCategoryId(3L);
		
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	}
	
	@Test
	void 自分のノートでないと更新できない() {
		noteRepository.save(note);
		
        User user2 = new User();
        user2.setName("テストユーザー2");
        user2.setEmail("testtext@example.com");
        user2.setPassword("password2");
        user2.setPasswordConfirmation("password2");
        userRepository.save(user2);
        
        Authentication auth = new UsernamePasswordAuthenticationToken("testtext@example.com", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
        
        noteCreateRequestDto.setTitle("newTitle");
        noteCreateRequestDto.setContent("newContent");
        noteCreateRequestDto.setCategoryId(category3.getId());

        assertThrows(RuntimeException.class,() -> noteService.updateNote(note.getId(), noteCreateRequestDto));
    }
	
//	削除テスト
	@Test
	void 自分の投稿なら削除できる() {
		noteRepository.save(note);
	    noteService.deleteNote(note.getId());
	    
	    assertTrue(noteRepository.findById(note.getId()).isEmpty());
	}
	
	@Test
	void 自分の投稿でなければ削除できない() {
		noteRepository.save(note);
		
        User user2 = new User();
        user2.setName("テストユーザー2");
        user2.setEmail("testtext@example.com");
        user2.setPassword("password2");
        user2.setPasswordConfirmation("password2");
        userRepository.save(user2);
        
        Authentication auth = new UsernamePasswordAuthenticationToken("testtext@example.com", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertThrows(RuntimeException.class,() -> noteService.deleteNote(note.getId()));
        
	}
}
