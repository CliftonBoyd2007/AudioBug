package com.cliftonboyd2007.audiobug.core;


import com.cliftonboyd2007.audiobug.core.services.accessibility.FeedbackService;
import com.cliftonboyd2007.audiobug.core.services.caretutils.listeners.CaretWatcher;
import com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge.InlayListener;
import com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge.ParameterInlayAnnouncer;
import com.intellij.openapi.application.ApplicationInfo;
import com.intellij.openapi.editor.CaretModel;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.InlayModel;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import com.intellij.openapi.Disposable;

/**
 * Initializes AudioBug for newly-created editor instances.
 * <p>
 * When an editor is created, this will attach an instance of {@link CaretWatcher} to the caret model of the editor that was just created so that AudioBug can monitor the caret.
 * </p>
 *
 * @author Clifton Boyd
 */
public final class AudioBug_Init implements EditorFactoryListener, Disposable {
    /**
     * Tracks the caret within an active editor.
     * <p>
     * An "active" editor, in the case of AudioBug, refers to the editor in which the user is working in. It does not refer to an editor that is displayed on screen.
     * We re-use this CaretWatcher for every editor because a screen-reader user cannot generally operate in more than one editor at a time, even if more than one is open on the screen. It also avoids UI jitter when switching between editors.
     * </p>
     */
    private final CaretWatcher caretWatcher = new CaretWatcher();

    private final InlayListener inlayListener = new InlayListener();

    /**
     * Indicates whether the version of the running IDE has been checked by AudioBug.
     */
    private boolean ideVersionHasBeenChecked = false;

    /**
     * Registers a new instance of {@link CaretWatcher} with the caret model of the newly-created editor so the caret can be tracked.
     *
     * @param event The event containing information about the editor.
     */
    @Override
    public void editorCreated(@NotNull EditorFactoryEvent event) {
        CaretModel caretModel = event.getEditor().getCaretModel();
        caretModel.addCaretListener(this.caretWatcher);
        inlayAnnouncerAwaker(event.getEditor());
        Project project = event.getEditor().getProject();
        if (!ideVersionHasBeenChecked) {
            if (project != null) {
                disableCuePlayerOnIDETooNew(project);
            }
            this.ideVersionHasBeenChecked = true;
        }
    }

    /**
     * Disables AudioBug's own cues if running a JetBrains IDE version >= 2026.3.
     * <p>
     * In IDE versions >= 2026.3, JetBrains has implemented their own cues. AudioBug disables its own cues to avoid duplicated auditory feedback. Spoken announcements by AudioBug are still available.
     * </p>
     *
     * @param project the project from which we obtain other services to configure
     */
    private void disableCuePlayerOnIDETooNew(@NotNull final Project project) {
        ApplicationInfo applicationInfo = ApplicationInfo.getInstance();
        String ideMajorVersionString = applicationInfo.getMajorVersion();
        String ideMinorVersionString = applicationInfo.getMinorVersionMainPart();
        FeedbackService feedbackService = FeedbackService.getInstance();

        // We convert the IDE major version to an Integer because we need to be able to use < and > operators.
        // Or we try to, anyway.
        try {
            int ideMajorVersion = Integer.parseInt(ideMajorVersionString);
            int ideMinorVersion = Integer.parseInt(ideMinorVersionString);
            feedbackService.setIsAudioBugCuesDisabled(
                    (ideMajorVersion > 2026)
                            || (ideMajorVersion == 2026 && ideMinorVersion >= 3));


        } catch (NumberFormatException e) {
            // Disable them anyway. If we can't determine the version number, it's probably best to turn them off in case we're running an EAP. The user can re-enable them manually if they so choose.
            feedbackService.setIsAudioBugCuesDisabled(true);
            feedbackService.announce(
                    "Failed to check IDE version. AudioBug sound cues now disabled. To re-enable them, press Control + Alt/Option + L.",
                    true);
        }
    }

    @Override
    public void editorReleased(@NotNull final EditorFactoryEvent event) {
        CaretModel caretModel = event.getEditor().getCaretModel();
        caretModel.removeCaretListener(this.caretWatcher);

    }

    /**
     * Attaches the inlay listener to the inlay model of the current editor instance.
     *
     * @param currentEditor the editor whose inlay model is to be listened to for events
     */
    private void inlayAnnouncerAwaker(@NotNull final Editor currentEditor) {
        InlayModel inlayModel = currentEditor.getInlayModel();
        inlayModel.addListener(inlayListener, ParameterInlayAnnouncer.getInstance());

    }

    @Override
    public void dispose() {

    }


}