package com.pos.premium.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Event<T> {
    @NonNull
    private final T content;
    private boolean hasBeenHandled = false;

    public Event(@NonNull T content) {
        this.content = content;
    }

    
    @Nullable
    public T getContentIfNotHandled() {
        if (hasBeenHandled) {
            return null;
        } else {
            hasBeenHandled = true;
            return content;
        }
    }

    
    @Nullable
    public T peekContent() {
        return content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event<?> event = (Event<?>) o;
        return content.equals(event.content) && hasBeenHandled == event.hasBeenHandled;
    }

    @Override
    public int hashCode() {
        int result = content.hashCode();
        result = 31 * result + (hasBeenHandled ? 1 : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Event{" +
                "content=" + content +
                ", hasBeenHandled=" + hasBeenHandled +
                '}';
    }
}