package com.cliftonboyd2007.audiobug.core.actions;

import com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge.ParameterInlayAnnouncer;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import org.jetbrains.annotations.NotNull;

public class RepeatLastSpokenInlayHintAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull final AnActionEvent event) {
        ParameterInlayAnnouncer inlayAnnouncer = ParameterInlayAnnouncer.getInstance();
        inlayAnnouncer.repeatLastSpokenHint();
    }
}
