package com.memo.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
    name = "pins",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "note_id"})
)
@Getter @Setter @NoArgsConstructor
public class Pin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(name = "pinned_at", nullable = false, updatable = false)
    private Instant pinnedAt = Instant.now();
}
