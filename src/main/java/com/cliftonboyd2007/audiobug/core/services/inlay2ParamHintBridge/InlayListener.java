package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;

import I.h.P;
import com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge.ParameterInlayAnnouncer;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.InlayModel;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class InlayListener implements InlayModel.Listener {


    public InlayListener() {

    }

    @Override
    public void onAdded(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();
        ParameterInlayAnnouncer inlayAnnouncer = ParameterInlayAnnouncer.getInstance();

        if (presentationManager.isParameterHint(inlay)) {
            inlayAnnouncer.announceInlay(inlay);
        } else {
            return;
        }
    }

    @Override
    public void onUpdated(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();
        ParameterInlayAnnouncer inlayAnnouncer = ParameterInlayAnnouncer.getInstance();
        if (presentationManager.isParameterHint((inlay))) {
            inlayAnnouncer.announceInlay(inlay);
        }


    }
}
