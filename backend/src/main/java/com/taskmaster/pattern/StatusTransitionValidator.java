package com.taskmaster.pattern;

import com.taskmaster.model.Status;
import org.springframework.stereotype.Component;

/**
 * Design Pattern: Strategy
 *
 * Encapsulates the rules for valid task status transitions.
 * All transitions are allowed from the UI — the validator exists
 * as an extension point if stricter rules are needed in the future.
 */
@Component
public class StatusTransitionValidator {

    public boolean isValid(Status current, Status next) {
        // Allow all transitions — the inline status selector makes
        // strict ordering more annoying than useful for a task manager
        return true;
    }
}
