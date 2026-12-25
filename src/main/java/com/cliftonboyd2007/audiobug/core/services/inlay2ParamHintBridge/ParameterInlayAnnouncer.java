package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import com.cliftonboyd2007.audiobug.core.services.accessibility.FeedbackService;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

@Service(Service.Level.APP)
public final class ParameterInlayAnnouncer implements Disposable {


    private String lastSpokenHint;

    /**
     * Constructor.
     */
    public ParameterInlayAnnouncer() {

    }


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


    @Override
    public void dispose() {
    }


}
