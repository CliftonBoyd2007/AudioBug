package com.cliftonboyd2007.audiobug.core.services.accessibility;

import com.cliftonboyd2007.audiobug.audioutils.Cue;
import com.cliftonboyd2007.audiobug.core.services.highlightutils.HighlightStateService;
import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Project-level service that decides what highlight type gets announced.
 * <p>
 * If errors and warnings coexist on the same line, this service will only announce the errors.
 * This is to avoid overwhelming the user with excessive feedback.
 * </p>
 *
 * @author Clifton Boyd
 */
@Service(Service.Level.PROJECT)
public final class HighlightAnnouncerService {
    /**
     * Temporary storage for error highlights from {@link HighlightStateService}.
     */
    private List<HighlightInfo> errors = new ArrayList<>();
    /**
     * Temporary storage for warning highlights from {@link HighlightStateService}.
     */
    private List<HighlightInfo> warnings = new ArrayList<>();

    /**
     * The index of the highlight whose description we want to announce.
     */
    private int highlightIndex;
    /**
     * The project from which we obtain required services.
     */
    private final Project project;

    /**
     * Constructor.
     * <p>
     * Please do not call this yourself.
     * This exists for the IntelliJ Platform so that it can construct this service when it is required.
     * To obtain this service elsewhere, use {@link Project#getService(Class)}.
     * </p>
     *
     * @param project the project from which we obtain required services
     */
    public HighlightAnnouncerService(@NotNull Project project) {
        this.project = project;
    }


    /**
     * Retrieves the updated list of highlights from the {@link HighlightStateService}.
     */
    public void updateService() {
        HighlightStateService service = this.project.getService(HighlightStateService.class);
        this.errors = service.getErrors();
        this.warnings = service.getWarnings();
        announceHighlightType();
    }

    /**
     * Indicates whether AudioBug should announce that there is an error on the current line of the caret.
     *
     * @return true if the list of errors is not empty.
     */
    public boolean shouldAnnounceError() {
        return !this.errors.isEmpty();
    }

    /**
     * Indicates whether AudioBug should announce that there is a warning on the current line of the caret.
     *
     * @return true if the list of warnings is not empty and the list of errors is empty.
     */
    public boolean shouldAnnounceWarning() {
        return !this.warnings.isEmpty() && this.errors.isEmpty();
    }

    /**
     * Announces the highlight type of greatest precedence.
     * <p>
     * Errors have the highest precedence, followed by warnings, followed by other cues.
     * </p>
     */
    private void announceHighlightType() {
        FeedbackService feedbackService = FeedbackService.getInstance();
        if (shouldAnnounceError()) {
            feedbackService.playCue(Cue.ERROR);
            feedbackService.announce("Error.", false);

        } else if (shouldAnnounceWarning()) {
            feedbackService.playCue(Cue.WARNING);
            feedbackService.announce("Warning.", false);
        }
    }

    /**
     * Announces the description of the highlight with the highest precedence.
     */
    public void announceHighlightDescription() {
        announceHighlightDescription(this.highlightIndex);
    }


    /**
     * Announces the highlight description at the given index in either list of highlights.
     *
     * <p>
     * When the end of either list is reached, AudioBug will then wrap around back to the start of the list to allow for continuous cycling by the user.
     * </p>
     *
     * @param indexOfHighlight the index of the highlight whose description we want to announce
     */
    private void announceHighlightDescription(int indexOfHighlight) {

        FeedbackService feedbackService = FeedbackService.getInstance();
        if (this.errors.isEmpty() && this.warnings.isEmpty()) {
            feedbackService.announce("No errors or warnings.", true);
            return;
        }


        if (shouldAnnounceError()) {
            if (indexOfHighlight >= this.errors.size()) {
                this.highlightIndex = 0; // wrap around
                announceHighlightDescription(this.highlightIndex);
                return;

            }
            String highlightDescription = this.errors.get(indexOfHighlight).getDescription();
            feedbackService.announce(highlightDescription, true);
            this.highlightIndex++;


        } else if (shouldAnnounceWarning()) {
            if (indexOfHighlight >= this.warnings.size()) {
                this.highlightIndex = 0; // wrap around
                announceHighlightDescription(this.highlightIndex);
                return;


            }

            String highlightDescription = this.warnings.get(indexOfHighlight).getDescription();
            feedbackService.announce(highlightDescription, true);
            this.highlightIndex++;


        }


    }

    /**
     * Return the HighlightAnnouncerService instance for the given project.
     *
     * @param project the project from which this service is to be obtained
     * @return the HighlightAnnouncerService instance
     */
    public static @NotNull HighlightAnnouncerService getInstance(@NotNull final Project project) {
        return project.getService(HighlightAnnouncerService.class);
    }


}