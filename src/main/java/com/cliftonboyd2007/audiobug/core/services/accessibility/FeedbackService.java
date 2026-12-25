package com.cliftonboyd2007.audiobug.core.services.accessibility;


import com.cliftonboyd2007.audiobug.core.AudioBug_Init;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.cliftonboyd2007.audiobug.audioutils.CuePlayer;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.project.Project;
import com.intellij.util.ui.accessibility.AccessibleAnnouncerUtil;

import javax.accessibility.Accessible;
import javax.swing.*;

import com.cliftonboyd2007.audiobug.audioutils.Cue;
import org.jetbrains.annotations.NotNull;

/**
 * Project-level service responsible for coordinating user-facing feedback.
 *
 * <p>
 * This service provides a single entry point for both speech and audio feedback so that other components can request speech and/or audio without interacting with internal implementation details.
 * </p>
 *
 * @author Clifton Boyd
 */
@Service(Service.Level.APP)
public final class FeedbackService {
    private final CuePlayer player = new CuePlayer();

    /**
     * Determines whether CuePlayer  is disabled.
     * <p>
     * In JetBrains IDEs version >= 2026.3, JetBrains implemented their own cues. AudioBug cues are disabled when running an IDE >= 2026.3 to prevent duplicated auditory feedback. AudioBug's spoken announcements are still available.
     * </p>
     */
    private boolean isAudioBugCuesDisabled = false;


    /**
     * The UI component from which screen reader announcements will originate.
     */
    private Accessible accessibleEditorUIComponent;

    /**
     * Constructor.
     * <p>
     * Please do not call this yourself.
     * This exists for the IntelliJ Platform so that it can construct this service when it is required.
     * To obtain this service elsewhere, use {@link Project#getService(Class)}.
     * </p>
     */
    public FeedbackService() {


    }


    /**
     * Make an announcement with the active screen reader.
     *
     * @param message                      the string to announce.
     * @param interruptCurrentSpeechOutput determine whether to interrupt current screen reader speech for this announcement.
     */
    public void announce(@NotNull final String message, final boolean interruptCurrentSpeechOutput) {
        AccessibleAnnouncerUtil.announce(this.accessibleEditorUIComponent, message, interruptCurrentSpeechOutput);
    }

    /**
     * Update the editor UI component from which screen reader announcements will originate.
     * <p>
     * This must only be called in {@link AudioBug_Init#editorCreated(EditorFactoryEvent)}.
     * We do this because we must ensure that the {@link Accessible} we are using to make screen reader announcements with is valid.
     * If it is not, we cannot make any announcements.
     * </p>
     * <p>
     * For more info about making announcements, see <a href="https://plugins.jetbrains.com/docs/intellij/accessibility.html#announcing-live-changes"/>
     *
     * @param editorComponent the component to retrieve accessible context from.
     * @see Accessible
     * @see AccessibleAnnouncerUtil
     */
    public void updateAccessibleEditorUIComponent(@NotNull final JComponent editorComponent) {
        this.accessibleEditorUIComponent = editorComponent.getAccessibleContext().getAccessibleParent();


    }

    /**
     * Plays the given audio cue.
     *
     * @param cue the cue to be played
     * @see Cue
     */
    public void playCue(@NotNull final Cue cue) {
        if (this.isAudioBugCuesDisabled) return;
        this.player.playCue(cue);
    }

    /**
     * Setter for {@link #isAudioBugCuesDisabled}.
     * <p>
     * For toggling AudioBug's cues, use {@link #toggleAudioBugCues()}.
     * This is for setting the initial state of AudioBug's cues, not toggling them.
     * </p>
     * <p>
     * This is called in {@link AudioBug_Init} when AudioBug initially starts to determine if AudioBug's cues should be enabled or not.
     * </p>
     *
     * @param value the value to set the class field to
     */
    public void setIsAudioBugCuesDisabled(final boolean value) {
        this.isAudioBugCuesDisabled = value;
    }

    /**
     * Toggles audio cues on or off.
     *
     * @see com.cliftonboyd2007.audiobug.core.actions.ToggleAudioBugCuesAction
     */
    public void toggleAudioBugCues() {
        this.isAudioBugCuesDisabled = !this.isAudioBugCuesDisabled;
    }


    /**
     * Getter for {@link #isAudioBugCuesDisabled}
     *
     * @return the value of {@link #isAudioBugCuesDisabled}
     */
    public boolean getIsAudioBugCuesDisabled() {
        return this.isAudioBugCuesDisabled;
    }

    /**
     * @return the FeedbackService instance for the currently running application
     */
    public @NotNull static FeedbackService getInstance() {
        return ApplicationManager.getApplication().getService(FeedbackService.class);
    }

}