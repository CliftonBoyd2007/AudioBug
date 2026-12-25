package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge.ParameterInlayAnnouncer;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.InlayModel;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class InlayListener implements InlayModel.Listener {

    private final ParameterInlayAnnouncer parameterAnnouncer = new ParameterInlayAnnouncer();


    public InlayListener() {

    }

    @Override
    public void onAdded(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();

        if (presentationManager.isParameterHint(inlay)) {
            this.parameterAnnouncer.announceInlay(inlay);
        } else {
            return;
        }
    }

    @Override
    public void onUpdated(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();

        if (presentationManager.isParameterHint((inlay))) {
            this.parameterAnnouncer.announceInlay(inlay);
        }


    }
}
