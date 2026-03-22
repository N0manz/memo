package com.memo.service;

import com.memo.model.Note;
import com.memo.model.Pin;
import com.memo.model.User;
import com.memo.repository.NoteRepository;
import com.memo.repository.PinRepository;
import com.memo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final PinRepository  pinRepository;
    private final UserRepository userRepository;

    @Transactional
    public Note createNote(Long userId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Note note = new Note();
        note.setUser(user);
        note.setContent(content.trim());
        return noteRepository.save(note);
    }

    @Transactional(readOnly = true)
    public List<Note> getNotesForUser(User user) {
        return noteRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Note> getPinnedNotes(Long userId) {
        return pinRepository.findPinnedNotesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Long> getPinnedNoteIds(Long userId) {
        return getPinnedNotes(userId).stream().map(Note::getId).toList();
    }

    @Transactional
    public void togglePin(Long userId, Long noteId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));

        if (pinRepository.existsByUserAndNote(user, note)) {
            pinRepository.deleteByUserAndNote(user, note);
        } else {
            Pin pin = new Pin();
            pin.setUser(user);
            pin.setNote(note);
            pinRepository.save(pin);
        }
    }

    @Transactional(readOnly = true)
    public List<Note> getAllNotesAdmin() {
        return noteRepository.findAllVisible();
    }

    @Transactional(readOnly = true)
    public List<Note> getNotesByUserId(Long userId) {
        return noteRepository.findAllByUserId(userId);
    }

    @Transactional
    public void deleteNote(Long noteId, Long requestingUserId, boolean isAdmin) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        if (!isAdmin && !note.getUser().getId().equals(requestingUserId)) {
            throw new SecurityException("Not your note");
        }
        noteRepository.delete(note);
    }
}
