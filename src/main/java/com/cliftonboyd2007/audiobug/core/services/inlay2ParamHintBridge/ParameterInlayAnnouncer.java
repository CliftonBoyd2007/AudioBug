package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import com.cliftonboyd2007.audiobug.core.services.accessibility.FeedbackService;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

/**
 * Application-level service for announcing parameter hints with the active screen reader.
 *
 * @author Clifton Clifton Boyd
 */
@Service(Service.Level.APP)
public final class ParameterInlayAnnouncer implements Disposable {


    /**
     * The last inlay text that was spoken by AudioBug.
     */
    private String lastSpokenHint;

    /**
     * Constructor.
     * <p>
     * Please do not call this yourself.
     * This exists for the IntelliJ Platform so that it can lazily construct this service.
     * To obtain this service elsewhere, use {@link #getInstance()}.
     * </p>
     */
    public ParameterInlayAnnouncer() {

    }

    /**
     * Announces the hint text of the provided inlay.
     * <p>
     * Note to self:
     * This current implementation causes slight UI jitter right before an inlay hint is spoken aloud. Please investigate this as it is not pleasant to use.
     * Additionally, the inlay hint is only read when the first character of an argument name is typed in a method call that takes arguments. That's not the behavior I wanted, but it will do for the time being.
     * </p>
     *
     * @param inlay the inlay whose hint text is to be announced
     */
    public void announceInlay(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();
        String hintText = presentationManager.getHintText(inlay);
        FeedbackService feedbackService = FeedbackService.getInstance();

        if (hintText == null) {
            // Debug message. Remove for public release.
            feedbackService.announce("Hint is null.", true);
            return;
        }
        feedbackService.announce(hintText, true);
        this.lastSpokenHint = hintText;


    }

    /**
     * Repeats the hint text of the last inlay that was spoken by AudioBug.
     */
    public void repeatLastSpokenHint() {
        FeedbackService feedbackService = FeedbackService.getInstance();
        if (this.lastSpokenHint == null || this.lastSpokenHint.isEmpty()) {
            feedbackService.announce("No hint to repeat.", true);
            return;
        }
        feedbackService.announce(this.lastSpokenHint, true);

    }

    /**
     * @return the ParameterInlayAnnouncer instance
     */
    public static @NotNull ParameterInlayAnnouncer getInstance() {
        return ApplicationManager.getApplication().getService(ParameterInlayAnnouncer.class);

    }

    /**
     * Vessel for disposing of the InlayListener when this object is disposed.
     */
    @Override
    public void dispose() {
    }


}
