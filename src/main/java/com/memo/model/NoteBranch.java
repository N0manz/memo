package com.memo.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
    name = "note_branches",
    uniqueConstraints = @UniqueConstraint(columnNames = {"parent_note_id", "child_note_id"})
)
@Getter @Setter @NoArgsConstructor
public class NoteBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The original root of the whole idea tree */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "root_note_id", nullable = false)
    private Note rootNote;

    /** Direct parent this branch was created from */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parent_note_id", nullable = false)
    private Note parentNote;

    /** The new note created as a branch/fork */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_note_id", nullable = false)
    private Note childNote;

    @Column(name = "branch_name", nullable = false, length = 128)
    private String branchName = "branch";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
