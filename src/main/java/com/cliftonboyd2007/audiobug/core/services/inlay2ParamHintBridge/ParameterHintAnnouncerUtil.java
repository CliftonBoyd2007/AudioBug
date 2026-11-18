package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import com.cliftonboyd2007.audiobug.core.services.accessibility.FeedbackService;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;


public class ParameterHintAnnouncerUtil {


    private final Project project;

    /**
     * Constructor.
     *
     * @param project the project from which we obtain other required services as needed
     */
    public ParameterHintAnnouncerUtil(@NotNull final Project project) {
        this.project = project;
    }


    public void announceInlay(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();
        String hintText = presentationManager.getHintText(inlay);
        FeedbackService feedbackService = this.project.getService(FeedbackService.class);

        if (hintText == null) {
            feedbackService.announce("Hint is null.", true);
            return;
        }
        feedbackService.announce(hintText, true);


    }


}
