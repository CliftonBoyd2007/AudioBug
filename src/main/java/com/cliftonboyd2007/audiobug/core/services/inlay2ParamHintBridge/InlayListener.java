package com.cliftonboyd2007.audiobug.core.services.inlay2ParamHintBridge;


import com.cliftonboyd2007.audiobug.core.AudioBug_Init;
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.InlayModel;
import org.jetbrains.annotations.NotNull;

/**
 * Listens for when inlays are added and updated within the editor.
 *
 * @author Clifton Boyd
 */
public class InlayListener implements InlayModel.Listener {

    /**
     * Do not call this yourself.
     * <p>
     * This must only be called in {@link AudioBug_Init}.
     * </p>
     */
    public InlayListener() {
        // Please do not do anything in here.
    }

    /**
     * Event handler for when inlays are added to the editor.
     *
     * @param inlay the inlay that was added to the editor
     */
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

    /**
     * Event handler for when existing inlays are updated on the screen.
     *
     * @param inlay the inlay that was updated
     */
    @Override
    public void onUpdated(@NotNull final Inlay<?> inlay) {
        ParameterHintsPresentationManager presentationManager = ParameterHintsPresentationManager.getInstance();
        ParameterInlayAnnouncer inlayAnnouncer = ParameterInlayAnnouncer.getInstance();
        if (presentationManager.isParameterHint(inlay)) {
            inlayAnnouncer.announceInlay(inlay);
        }


    }
}
