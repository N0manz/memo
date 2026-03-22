package com.memo.repository;

import com.memo.model.Note;
import com.memo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT n FROM Note n WHERE n.visible = true ORDER BY n.createdAt DESC")
    List<Note> findAllVisible();

    @Query("SELECT n FROM Note n WHERE n.user.id = :userId ORDER BY n.createdAt DESC")
    List<Note> findAllByUserId(@Param("userId") Long userId);
}
