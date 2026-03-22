package com.memo.dto;

/**
 * Represents one chunk of an inline diff.
 * type: EQUAL | ADDED | REMOVED
 */
public record DiffChunk(Type type, String text) {

    public enum Type { EQUAL, ADDED, REMOVED }

    public boolean isEqual()   { return type == Type.EQUAL;   }
    public boolean isAdded()   { return type == Type.ADDED;   }
    public boolean isRemoved() { return type == Type.REMOVED; }
}
