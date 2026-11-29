package io.allitov.plt.exception;

import java.util.List;

import io.allitov.plt.transducer.Step;
import lombok.Getter;

@Getter
public class TranslationException extends RuntimeException {

    private final int position;
    private final List<Step> steps;

    public TranslationException(String message, int position) {
        this(message, position, List.of());
    }

    public TranslationException(String message, int position, List<Step> steps) {
        super(message);
        this.position = position;
        this.steps = List.copyOf(steps);
    }
}
