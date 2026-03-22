package com.memo.repository;

import com.memo.model.Note;
import com.memo.model.NoteBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteBranchRepository extends JpaRepository<NoteBranch, Long> {

    /** All branches in a tree (by root) */
    List<NoteBranch> findByRootNoteOrderByCreatedAtAsc(Note rootNote);

    /** Direct children of a given parent note */
    List<NoteBranch> findByParentNote(Note parentNote);

    /** Find the branch record that produced a given child note */
    Optional<NoteBranch> findByChildNote(Note childNote);

    /** Is this note part of any branch tree? */
    @Query("""
        SELECT COUNT(nb) > 0 FROM NoteBranch nb
        WHERE nb.rootNote = :note OR nb.parentNote = :note OR nb.childNote = :note
    """)
    boolean isPartOfTree(@Param("note") Note note);

    /** Find the root of the tree a note belongs to */
    @Query("""
        SELECT nb.rootNote FROM NoteBranch nb
        WHERE nb.childNote = :note
    """)
    Optional<Note> findRootForNote(@Param("note") Note note);
}
