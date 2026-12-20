// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

/**
 * One switch for the highest frame rate an iPhone guest can reach on a mid-range GPU:
 * the next boot draws at 2x, at most 360 pt wide (Auto still fits the panel), asks the
 * panel for 120 Hz where it has that mode at its resolution, and turns on iOS's Reduce
 * Motion and Reduce Transparency. Saved display settings are not overwritten: this mode
 * overrides them while it is on. Pure logic, so tests/android/HighFpsModeTest.java runs
 * it without an Android runtime.
 */
final class HighFpsMode {
    /** In the "panel" preferences, as the other rendering switches are. */
    static final String KEY = "high_fps_mode";
    /** The widest layout the mode draws, and the pixels it draws at. */
    static final int MAX_POINTS = 360;
    static final int SCALE = 2;
    /** The refresh ceiling the mode aims for: 8.33 ms a frame. */
    static final float MAX_HZ = 120f;

    private HighFpsMode() { }

    /**
     * What the iPhone draws at with the mode on: 2x rendering at most 360 pt wide on the
     * same panel. A smaller saved width (320 or 346 pt) stays as it is, and a growth is
     * never asked for: the mode only removes pixels.
     */
    static PhoneDisplay display(PhoneDisplay chosen) {
        return chosen == null ? null : chosen.capped(MAX_POINTS, SCALE);
    }

    /** Whether `rates`, the modes at the panel's current resolution, holds one at `hz`. */
    static boolean hasMode(float[] rates, float hz) {
        if (rates == null) return false;
        for (float r : rates) {
            if (Math.abs(r - hz) <= 1f) return true;
        }
        return false;
    }

    /**
     * The guest's and panel's refresh ceiling with the mode on. A panel that has a 120 Hz
     * mode at its current resolution is capped at 120 Hz: that gives the 120 fps target its
     * 8.33 ms budget and keeps the guest's beat and the panel's refresh aligned (on a
     * 144 Hz panel that has a 120 Hz mode, PanelView asks for the 120 Hz mode). A 120-only
     * panel stays 120, a 144-only panel stays 144 (pacing 120 content on a 144 Hz beat
     * without a 120 mode would misalign the two), and 90 or 60 Hz stays as advertised.
     */
    static float refreshHz(float allowed, float[] modesAtResolution) {
        if (allowed > MAX_HZ && hasMode(modesAtResolution, MAX_HZ)) return MAX_HZ;
        return allowed;
    }
}
