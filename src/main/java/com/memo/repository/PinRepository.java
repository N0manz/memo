package com.memo.repository;

import com.memo.model.Note;
import com.memo.model.Pin;
import com.memo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PinRepository extends JpaRepository<Pin, Long> {

    Optional<Pin> findByUserAndNote(User user, Note note);

    boolean existsByUserAndNote(User user, Note note);

    @Query("SELECT p.note FROM Pin p WHERE p.user.id = :userId ORDER BY p.pinnedAt DESC")
    List<Note> findPinnedNotesByUserId(@Param("userId") Long userId);

    void deleteByUserAndNote(User user, Note note);
}
