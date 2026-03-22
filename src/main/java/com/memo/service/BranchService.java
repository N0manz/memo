package com.memo.service;

import com.memo.dto.TreeNode;
import com.memo.model.Note;
import com.memo.model.NoteBranch;
import com.memo.model.User;
import com.memo.repository.NoteBranchRepository;
import com.memo.repository.NoteRepository;
import com.memo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final NoteBranchRepository branchRepository;
    private final NoteRepository       noteRepository;
    private final UserRepository       userRepository;

    // ── FlatNode: one row in the rendered tree table ──────────
    public static class FlatNode {
        public final TreeNode node;
        public final int      depth;
        public final Long     parentNoteId;  // null for root
        public final boolean  isLast;        // last child at this depth

        public FlatNode(TreeNode node, int depth, Long parentNoteId, boolean isLast) {
            this.node         = node;
            this.depth        = depth;
            this.parentNoteId = parentNoteId;
            this.isLast       = isLast;
        }

        public int   getDepth()        { return depth; }
        public boolean isRoot()        { return depth == 0; }
        public TreeNode getNode()      { return node; }
        public Long  getParentNoteId() { return parentNoteId; }
        public int   getIndentPx()     { return depth * 40; }
    }

    /** Walk the TreeNode tree depth-first, producing a flat list. */
    public List<FlatNode> flatten(TreeNode root) {
        List<FlatNode> result = new ArrayList<>();
        walk(root, 0, null, true, result);
        return result;
    }

    private void walk(TreeNode node, int depth, Long parentId,
                      boolean isLast, List<FlatNode> out) {
        out.add(new FlatNode(node, depth, parentId, isLast));
        List<TreeNode> children = node.getChildren();
        for (int i = 0; i < children.size(); i++) {
            walk(children.get(i), depth + 1,
                 node.getNote().getId(),
                 i == children.size() - 1, out);
        }
    }

    // ── Branch / Fork ─────────────────────────────────────────

    @Transactional
    public Note branch(Long parentNoteId, Long createdByUserId,
                       String branchName, String initialContent) {

        Note parent  = noteRepository.findById(parentNoteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Note root = branchRepository.findRootForNote(parent).orElse(parent);

        Note child = new Note();
        child.setUser(creator);
        child.setContent(initialContent != null ? initialContent : parent.getContent());
        noteRepository.save(child);

        NoteBranch nb = new NoteBranch();
        nb.setRootNote(root);
        nb.setParentNote(parent);
        nb.setChildNote(child);
        nb.setBranchName(branchName != null && !branchName.isBlank() ? branchName : "branch");
        nb.setCreatedBy(creator);
        branchRepository.save(nb);

        return child;
    }

    // ── Tree building ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public TreeNode buildTree(Long noteId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));

        Note root = branchRepository.findRootForNote(note).orElse(note);

        List<NoteBranch> allBranches =
                branchRepository.findByRootNoteOrderByCreatedAtAsc(root);

        Map<Long, TreeNode> nodeMap = new HashMap<>();
        nodeMap.put(root.getId(),
                new TreeNode(root, "root", root.getUser().getUsername()));

        for (NoteBranch nb : allBranches) {
            Note child = nb.getChildNote();
            nodeMap.putIfAbsent(child.getId(),
                    new TreeNode(child, nb.getBranchName(),
                                 nb.getCreatedBy().getUsername()));
        }

        for (NoteBranch nb : allBranches) {
            TreeNode parentNode = nodeMap.get(nb.getParentNote().getId());
            TreeNode childNode  = nodeMap.get(nb.getChildNote().getId());
            if (parentNode != null && childNode != null) {
                parentNode.addChild(childNode);
            }
        }

        return nodeMap.get(root.getId());
    }

    // ── Merge ─────────────────────────────────────────────────

    @Transactional
    public Note merge(Long noteAId, Long noteBId,
                      Long mergedByUserId, String mergedContent, String branchName) {

        Note noteA  = noteRepository.findById(noteAId)
                .orElseThrow(() -> new IllegalArgumentException("Note A not found"));
        noteRepository.findById(noteBId)
                .orElseThrow(() -> new IllegalArgumentException("Note B not found"));
        User merger = userRepository.findById(mergedByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Note merged = new Note();
        merged.setUser(merger);
        merged.setContent(mergedContent);
        noteRepository.save(merged);

        Note root = branchRepository.findRootForNote(noteA).orElse(noteA);

        NoteBranch nb = new NoteBranch();
        nb.setRootNote(root);
        nb.setParentNote(noteA);
        nb.setChildNote(merged);
        nb.setBranchName(branchName != null && !branchName.isBlank()
                ? branchName : "merge of #" + noteBId);
        nb.setCreatedBy(merger);
        branchRepository.save(nb);

        return merged;
    }

    // ── Helpers ───────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Note getNote(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
    }
}
