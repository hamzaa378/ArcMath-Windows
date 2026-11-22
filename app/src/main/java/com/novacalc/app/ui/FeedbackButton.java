package com.novacalc.app.ui;

import android.app.Activity;
import android.widget.Button;

/** Android native action button with one click response, including accessibility
 * and keyboard activation. Does not emit feedback on canceled touch sequences.
 */
public final class FeedbackButton extends Button {
    private final Activity owner;
    public FeedbackButton(Activity owner) {
        super(owner);
        this.owner=owner;
        // Avoid a second framework-produced tap sound; KeyFeedback owns clicks.
        setSoundEffectsEnabled(false);
    }
    @Override public boolean performClick() {
        KeyFeedback.emit(this,owner.getPreferences(0).getBoolean("haptic",true),
                owner.getPreferences(0).getBoolean("keySound",false));
        return super.performClick();
    }
}
