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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.request.NoteCreateRequestDto;
import com.example.demo.entity.Category;
import com.example.demo.entity.Note;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.NoteRepository;
import com.example.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NoteService noteService;
    
    private NoteCreateRequestDto noteCreateRequestDto;
    private Note note;
    private Category category;
    private User user;

    @BeforeEach
    void setup() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("test@example.com", null));
        
        noteCreateRequestDto = new NoteCreateRequestDto();
        noteCreateRequestDto.setTitle("title");
        noteCreateRequestDto.setContent("content");
        noteCreateRequestDto.setCategoryId(2L);

        category = new Category();
        category.setId(2L);

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        
        note = new Note();
        note.setId(1L);
        note.setTitle("title");
        note.setContent("content");
        note.setUser(user);
        note.setCategory(category);
    }

//  createテスト正常系
    @Test
    void 必要な項目が揃っていると登録できる() {
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(noteRepository.save(any(Note.class))).thenAnswer(i -> i.getArguments()[0]);
        
        Note result = noteService.createNote(noteCreateRequestDto);
        
        assertNotNull(result);
        assertEquals("title", result.getTitle());
        assertEquals("content", result.getContent());
        assertEquals(category, result.getCategory());
        assertEquals(user, result.getUser());
        verify(noteRepository, times(1)).save(any(Note.class));
    }
    
//  createテスト異常系
	@Test
	void 作成時にタイトルがないと登録できない() {
		noteCreateRequestDto.setTitle(null);
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void 作成時にタイトルが256文字以上だと登録できない(){
		noteCreateRequestDto.setTitle("a".repeat(256));
		assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}	
	@Test
	void 作成時に本文がないと登録できない() {
		noteCreateRequestDto.setContent(null);
	    assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void 作成時にカテゴリーがーーーだと登録できない() {
		noteCreateRequestDto.setCategoryId(1L);
		assertThrows(RuntimeException.class,() -> noteService.createNote(noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
//	updateテスト正常系
	@Test
	void 自分の投稿で必要な項目があれば更新できる() {
	    noteCreateRequestDto.setTitle("newTitle");
	    noteCreateRequestDto.setContent("newContent");
	    noteCreateRequestDto.setCategoryId(3L);

	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(categoryRepository.findById(3L)).thenReturn(Optional.of(category));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(noteRepository.save(any(Note.class))).thenAnswer(i -> i.getArguments()[0]);

	    Note result = noteService.updateNote(1L, noteCreateRequestDto);

	    assertEquals("newTitle", result.getTitle());
	    assertEquals("newContent", result.getContent());
	    assertEquals(category, result.getCategory());

	    verify(noteRepository).save(any(Note.class));
	}
	
//	updateテスト異常系
	@Test
	void タイトルがないと更新できない() {
	    noteCreateRequestDto.setTitle(null);
	    noteCreateRequestDto.setContent("newContent");
	    noteCreateRequestDto.setCategoryId(3L);
	    
	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
	    
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void 更新時タイトルが256文字以上だと登録できない(){
	    noteCreateRequestDto.setTitle("a".repeat(256));
	    noteCreateRequestDto.setContent("newContent");
	    noteCreateRequestDto.setCategoryId(2L);

	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));

	    assertThrows(RuntimeException.class,
	        () -> noteService.updateNote(1L, noteCreateRequestDto));

	    verify(noteRepository, never()).save(any());
	}	
	
	@Test
	void 本文がないと更新できない() {
	    noteCreateRequestDto.setTitle("newTitle");
	    noteCreateRequestDto.setContent(null);
	    noteCreateRequestDto.setCategoryId(3L);
	    
	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
	    
	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void 更新時本文が256文字以上だと登録できない(){
	    noteCreateRequestDto.setTitle("newTitle");
	    noteCreateRequestDto.setContent("a".repeat(256));
	    noteCreateRequestDto.setCategoryId(2L);

	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));

	    assertThrows(RuntimeException.class,
	        () -> noteService.updateNote(1L, noteCreateRequestDto));

	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void カテゴリーがーーーだと更新できない() {
	    noteCreateRequestDto.setTitle("newTitle");
	    noteCreateRequestDto.setContent("newContent");
	    noteCreateRequestDto.setCategoryId(1L);

	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));

	    verify(noteRepository, never()).save(any());
	}
	
	@Test
	void 自分の投稿でなければ更新できない() {
		User user2 = new User();
		user2.setId(2L);
		
		note.setUser(user2);
		
	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

	    assertThrows(RuntimeException.class,() -> noteService.updateNote(1L, noteCreateRequestDto));
	    verify(noteRepository, never()).save(any());
	}
	
//	deleteテスト正常系
	@Test
	void 自分の投稿なら削除できる() {
	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
	    
	    noteService.deleteNote(1L);
	    
	    verify(noteRepository).delete(note);
	}
	
//	deleteテスト異常系
	@Test
	void 自分の投稿でなければ削除できない() {
		User user2 = new User();
		user2.setId(2L);
		
		note.setUser(user2);
		
	    when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
	    when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

	    assertThrows(RuntimeException.class,() -> noteService.deleteNote(1L));
	    verify(noteRepository, never()).delete(any());
	}
}