package com.taskmaster.service;

import com.taskmaster.model.Status;
import com.taskmaster.pattern.StatusTransitionValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusTransitionValidatorTest {

    private final StatusTransitionValidator validator = new StatusTransitionValidator();

    @Test
    void sameStatus_isAlwaysValid() {
        assertThat(validator.isValid(Status.TODO, Status.TODO)).isTrue();
        assertThat(validator.isValid(Status.IN_PROGRESS, Status.IN_PROGRESS)).isTrue();
        assertThat(validator.isValid(Status.DONE, Status.DONE)).isTrue();
    }

    @Test
    void todo_toInProgress_isValid() {
        assertThat(validator.isValid(Status.TODO, Status.IN_PROGRESS)).isTrue();
    }

    @Test
    void todo_toDone_isInvalid() {
        assertThat(validator.isValid(Status.TODO, Status.DONE)).isFalse();
    }

    @Test
    void inProgress_toDone_isValid() {
        assertThat(validator.isValid(Status.IN_PROGRESS, Status.DONE)).isTrue();
    }

    @Test
    void inProgress_toTodo_isValid() {
        assertThat(validator.isValid(Status.IN_PROGRESS, Status.TODO)).isTrue();
    }

    @Test
    void done_toInProgress_isValid() {
        assertThat(validator.isValid(Status.DONE, Status.IN_PROGRESS)).isTrue();
    }

    @Test
    void done_toTodo_isInvalid() {
        assertThat(validator.isValid(Status.DONE, Status.TODO)).isFalse();
    }
}
