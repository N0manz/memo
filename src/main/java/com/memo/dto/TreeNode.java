package com.memo.dto;

import com.memo.model.Note;

import java.util.ArrayList;
import java.util.List;

/**
 * A node in the branch tree used by the tree view template.
 */
public class TreeNode {

    private final Note note;
    private final String branchName;
    private final String authorUsername;
    private final List<TreeNode> children = new ArrayList<>();

    public TreeNode(Note note, String branchName, String authorUsername) {
        this.note           = note;
        this.branchName     = branchName;
        this.authorUsername = authorUsername;
    }

    public Note   getNote()           { return note; }
    public String getBranchName()     { return branchName; }
    public String getAuthorUsername() { return authorUsername; }
    public List<TreeNode> getChildren() { return children; }

    public void addChild(TreeNode child) { children.add(child); }
    public boolean hasChildren()         { return !children.isEmpty(); }
}
