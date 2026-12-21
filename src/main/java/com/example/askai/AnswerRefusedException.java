package com.example.askai;

/** The model declined to answer (stop_reason "refusal"). */
public class AnswerRefusedException extends RuntimeException {
    public AnswerRefusedException(String message) {
        super(message);
    }
}
