package com.memo.controller;

import com.memo.security.MemoUserDetails;
import com.memo.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    @PreAuthorize("hasAnyRole('APP_USER','ADMIN')")
    public String feed(@AuthenticationPrincipal MemoUserDetails principal, Model model) {
        var user       = principal.getUser();
        var notes      = noteService.getNotesForUser(user);
        var pinnedIds  = noteService.getPinnedNoteIds(user.getId());
        var pinned     = noteService.getPinnedNotes(user.getId());

        model.addAttribute("notes",     notes);
        model.addAttribute("pinnedIds", pinnedIds);
        model.addAttribute("pinned",    pinned);
        model.addAttribute("user",      user);
        return "feed";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('APP_USER','ADMIN')")
    public String create(@AuthenticationPrincipal MemoUserDetails principal,
                         @RequestParam String content,
                         RedirectAttributes ra) {
        if (content == null || content.isBlank()) {
            ra.addFlashAttribute("error", "Note cannot be empty.");
            return "redirect:/notes";
        }
        noteService.createNote(principal.getId(), content);
        return "redirect:/notes";
    }

    @PostMapping("/{id}/pin")
    @PreAuthorize("hasAnyRole('APP_USER','ADMIN')")
    public String togglePin(@AuthenticationPrincipal MemoUserDetails principal,
                            @PathVariable Long id) {
        noteService.togglePin(principal.getId(), id);
        return "redirect:/notes";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('APP_USER','ADMIN')")
    public String delete(@AuthenticationPrincipal MemoUserDetails principal,
                         @PathVariable Long id,
                         RedirectAttributes ra) {
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        try {
            noteService.deleteNote(id, principal.getId(), isAdmin);
        } catch (SecurityException e) {
            ra.addFlashAttribute("error", "You can only delete your own notes.");
        }
        return "redirect:/notes";
    }
}
