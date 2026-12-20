// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

public final class HighFpsModeTest {
    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    public static void main(String[] args) {
        // 390 pt @ 3x becomes 360 pt @ 2x: 1170x2532 -> 720x1560 on a 1080x2340 panel.
        PhoneDisplay stock = new PhoneDisplay(390, 3, false, 1080, 2340);
        PhoneDisplay fast = HighFpsMode.display(stock);
        check(fast.points == 360 && fast.scale == 2 && fast.quality == 2, "390@3 capped to 360@2");
        check(fast.width == 720 && fast.height == 1560, "capped pixels " + fast.spec());
        check(fast.spec().equals("720x1560@2"), fast.spec());
        check(fast.width * fast.height * 100 < stock.width * stock.height * 40,
                "fewer than 40% of the pixels");

        // A smaller width already chosen stays: 320 pt @ 3x -> 320 pt @ 2x, never wider.
        PhoneDisplay small = HighFpsMode.display(new PhoneDisplay(320, 3, false, 1080, 2340));
        check(small.points == 320 && small.scale == 2 && small.width == 640, small.spec());
        // 360 pt @ 2x is already what the mode asks for; Auto width fits 360 pt on a 1080p panel.
        PhoneDisplay same = new PhoneDisplay(360, 2, false, 1080, 2340);
        check(HighFpsMode.display(same) == same, "already at 360@2");
        PhoneDisplay auto = HighFpsMode.display(new PhoneDisplay(PhoneDisplay.AUTO, 3, false, 1080, 2340));
        check(auto.points == 360 && auto.scale == 2 && auto.spec().equals("720x1560@2"), auto.spec());
        check(HighFpsMode.display(null) == null, "null display");

        // Never adds pixels on any supported width or on a tall 1440p panel.
        for (int w : PhoneDisplay.WIDTHS) {
            for (int q : new int[] {2, 3}) {
                PhoneDisplay before = new PhoneDisplay(w, q, false, 1440, 3200);
                PhoneDisplay after = HighFpsMode.display(before);
                check(after.points <= before.points && after.scale <= before.scale, w + "@" + q);
                check(after.width * after.height <= before.width * before.height, w + "@" + q + " pixels");
            }
        }

        // The 120 Hz ceiling applies only where the panel has a 120 Hz mode at its resolution.
        check(HighFpsMode.hasMode(new float[] {60, 90, 120, 144}, 120), "120 mode listed");
        check(HighFpsMode.hasMode(new float[] {119.5f}, 120), "within one hertz");
        check(!HighFpsMode.hasMode(new float[] {60, 144}, 120), "no 120 mode");
        check(!HighFpsMode.hasMode(null, 120), "no modes");
        check(HighFpsMode.refreshHz(144, new float[] {60, 120, 144}) == 120f, "144 panel with 120 mode");
        check(HighFpsMode.refreshHz(165, new float[] {60, 120, 144, 165}) == 120f, "165 panel with 120 mode");
        check(HighFpsMode.refreshHz(144, new float[] {60, 144}) == 144f, "144-only panel kept aligned");
        check(HighFpsMode.refreshHz(120, new float[] {60, 120}) == 120f, "120 panel");
        check(HighFpsMode.refreshHz(90, new float[] {60, 90}) == 90f, "90 Hz panel");
        check(HighFpsMode.refreshHz(60, new float[] {60}) == 60f, "60 Hz panel");

        System.out.println("done");
    }
}
