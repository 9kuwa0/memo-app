package com.example.demo.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.dto.request.NoteCreateRequestDto;
import com.example.demo.entity.Note;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NoteService;

@Controller
public class NoteController {
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private NoteService noteService;
	
	@ModelAttribute
	public void addLoginUser(Model model) {

	    String email = SecurityContextHolder
	            .getContext()
	            .getAuthentication()
	            .getName();

	    User user = userRepository.findByEmail(email).orElse(null);

	    model.addAttribute("loginUser", user);
	}
	

	@GetMapping("/home")
	public String home(Model model) {
		model.addAttribute("notes", noteService.getNoteAll());
		return "home";
	}
	
	@GetMapping("/show/{id}")
	public String show(@PathVariable Long id, Model model) {
		Note note = noteService.getNote(id);
		model.addAttribute("note", note);
		return "show";
	}
	
	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("note", new NoteCreateRequestDto());
		model.addAttribute("categories", categoryRepository.findAll());
		return "create";
	}
	
	@PostMapping("/create")
	public String createNote(@Valid @ModelAttribute("note") NoteCreateRequestDto noteCreateRequestDto, BindingResult result, Model model) {
		if (result.hasErrors()) {
			model.addAttribute("categories", categoryRepository.findAll());
			return "create";
		}
		noteService.createNote(noteCreateRequestDto);
		return "redirect:/home";
	}
	
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable Long id, Model model) {
		Note note = noteService.getNote(id);
	    NoteCreateRequestDto noteCreateRequestDto = new NoteCreateRequestDto();
	    noteCreateRequestDto.setId(note.getId());
	    noteCreateRequestDto.setTitle(note.getTitle());
	    noteCreateRequestDto.setContent(note.getContent());
	    noteCreateRequestDto.setCategoryId(note.getCategory().getId());
	    
		model.addAttribute("note", noteCreateRequestDto);
		model.addAttribute("categories", categoryRepository.findAll());
		return "edit";
	}
	
	@PostMapping("/edit/{id}")
	public String updateNote(@Valid @ModelAttribute("note") NoteCreateRequestDto noteCreateRequestDto, BindingResult result, @PathVariable Long id, Model model) {
		if (result.hasErrors()) {
			model.addAttribute("categories", categoryRepository.findAll());
			return "edit";
		}
		noteService.updateNote(id, noteCreateRequestDto);
		return "redirect:/home";
	}
	
	@PostMapping("/delete/{id}")
	public String deleteNote(@PathVariable Long id, Model model) {
	    try {
	        noteService.deleteNote(id);
	        return "redirect:/home";
	    } catch (RuntimeException e) {
	        Note note = noteService.getNote(id);
	        model.addAttribute("note", note);
	        model.addAttribute("errorMessage", e.getMessage());
	        return "show";
	    }
	}
}
