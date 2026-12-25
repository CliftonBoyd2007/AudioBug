package com.cliftonboyd2007.audiobug.core.services.highlightutils;

import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Project-level service for maintaining the state of highlights on the current line for other services to query.
 * <p>
 * This service is populated from {@link LineHighlightLocator}
 * </p>
 *
 * @author Clifton Boyd
 */
@Service(Service.Level.PROJECT)
public final class HighlightStateService {
    /**
     * Backing store for error highlights.
     */
    private ArrayList<HighlightInfo> errors = new ArrayList<>();
    /**
     * Backing store for warning highlights.
     */
    private ArrayList<HighlightInfo> warnings = new ArrayList<>();

    /**
     * Constructor.
     * <p>
     * Please do not call this yourself.
     * This exists for the IntelliJ Platform so that it can construct this service when it is required.
     * To obtain this service elsewhere, use {@link Project#getService(Class)}.
     * </p>
     */
    public HighlightStateService() {
    }

    /**
     * Updates the list of errors and warnings.
     *
     * @param newErrors   The new list of error highlights.
     * @param newWarnings The new list of warning highlights.
     */
    public void updateHighlights(@NotNull final ArrayList<HighlightInfo> newErrors, @NotNull final ArrayList<HighlightInfo> newWarnings) {
        this.errors = newErrors;
        this.warnings = newWarnings;
    }

    /**
     * Returns an unmodifiable view of errors for the current line.
     * We do this to allow other parts of AudioBug to consume error/warning highlights without delegating the responsibility of ensuring immutability to those components.
     *
     * @return unmodifiable view of the list of error highlights.
     */
    public @NotNull List<HighlightInfo> getErrors() {
        return Collections.unmodifiableList(this.errors);
    }

    /**
     * Returns an unmodifiable view of warnings for the current line.
     * <p>
     * We do this to allow other parts of AudioBug to consume error/warning highlights without delegating the responsibility of ensuring immutability to those components.
     * </p>
     *
     * @return unmodifiable view of the list of warning highlights.
     */
    public @NotNull List<HighlightInfo> getWarnings() {
        return Collections.unmodifiableList(this.warnings);
    }

    /**
     * Return the HighlightStateService instance for the given project.
     *
     * @param project the project from which this service is to be obtained
     * @return the HighlightStateService instance
     */
    public static @NotNull HighlightStateService getInstance(@NotNull final Project project) {
        return project.getService(HighlightStateService.class);
    }

}
