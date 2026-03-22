package com.memo.controller;

import com.memo.service.NoteService;
import com.memo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final NoteService noteService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("notes", noteService.getAllNotesAdmin());
        return "admin";
    }

    @PostMapping("/users/{id}/ban")
    public String ban(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.banUser(id);
            ra.addFlashAttribute("success", "User banned.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/unban")
    public String unban(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.unbanUser(id);
            ra.addFlashAttribute("success", "User unbanned.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/notes/{id}/delete")
    public String deleteNote(@PathVariable Long id, RedirectAttributes ra) {
        try {
            noteService.deleteNote(id, null, true);
            ra.addFlashAttribute("success", "Note deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }
}
