package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import com.cliftonboyd2007.audiobug.core.services.accessibility.FeedbackService;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;


public class ParameterInlayAnnouncer {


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


    }


}
