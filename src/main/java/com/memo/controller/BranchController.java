package com.memo.controller;

import com.memo.dto.DiffChunk;
import com.memo.dto.TreeNode;
import com.memo.model.Note;
import com.memo.security.MemoUserDetails;
import com.memo.service.BranchService;
import com.memo.service.DiffService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/notes")
@PreAuthorize("hasAnyRole('APP_USER','ADMIN')")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;
    private final DiffService   diffService;

    @GetMapping("/{id}/tree")
    public String tree(@PathVariable Long id, Model model) {
        TreeNode root      = branchService.buildTree(id);
        List<BranchService.FlatNode> flatNodes = branchService.flatten(root);
        model.addAttribute("root",      root);
        model.addAttribute("flatNodes", flatNodes);
        model.addAttribute("noteId",    id);
        return "branch/tree";
    }

    @GetMapping("/{id}/branch")
    public String branchForm(@PathVariable Long id,
                             @AuthenticationPrincipal MemoUserDetails principal,
                             Model model) {
        Note note = branchService.getNote(id);
        model.addAttribute("note",   note);
        model.addAttribute("isFork", !note.getUser().getId().equals(principal.getId()));
        return "branch/branch-form";
    }

    @PostMapping("/{id}/branch")
    public String createBranch(@PathVariable Long id,
                               @AuthenticationPrincipal MemoUserDetails principal,
                               @RequestParam String branchName,
                               @RequestParam String content,
                               RedirectAttributes ra) {
        try {
            Note child = branchService.branch(id, principal.getId(), branchName, content);
            ra.addFlashAttribute("success", "Branch created.");
            return "redirect:/notes/" + child.getId() + "/tree";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notes/" + id + "/branch";
        }
    }

    @GetMapping("/compare")
    public String compare(@RequestParam Long a, @RequestParam Long b, Model model) {
        Note noteA = branchService.getNote(a);
        Note noteB = branchService.getNote(b);
        model.addAttribute("noteA", noteA);
        model.addAttribute("noteB", noteB);
        model.addAttribute("diff",  diffService.diff(noteA.getContent(), noteB.getContent()));
        return "branch/compare";
    }

    @GetMapping("/merge")
    public String mergeForm(@RequestParam Long a, @RequestParam Long b, Model model) {
        Note noteA = branchService.getNote(a);
        Note noteB = branchService.getNote(b);
        model.addAttribute("noteA",       noteA);
        model.addAttribute("noteB",       noteB);
        model.addAttribute("paragraphsA", splitParagraphs(noteA.getContent()));
        model.addAttribute("paragraphsB", splitParagraphs(noteB.getContent()));
        return "branch/merge";
    }

    @PostMapping("/merge")
    public String doMerge(@RequestParam Long noteAId,
                          @RequestParam Long noteBId,
                          @RequestParam String mergedContent,
                          @RequestParam(required = false) String branchName,
                          @AuthenticationPrincipal MemoUserDetails principal,
                          RedirectAttributes ra) {
        try {
            Note merged = branchService.merge(
                    noteAId, noteBId, principal.getId(), mergedContent, branchName);
            ra.addFlashAttribute("success", "Merge complete.");
            return "redirect:/notes/" + merged.getId() + "/tree";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notes/merge?a=" + noteAId + "&b=" + noteBId;
        }
    }

    private List<String> splitParagraphs(String content) {
        return Arrays.stream(content.split("\\n{2,}"))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
