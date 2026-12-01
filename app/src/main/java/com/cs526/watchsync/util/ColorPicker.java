package com.cs526.watchsync.util;

import android.graphics.Bitmap;
import android.view.View;
import android.widget.TextView;

import com.cs526.watchsync.R;

/** The 4 avatar colours row (used in Sign up and Edit profile). Can also preview a profile photo. */
public class ColorPicker {
    public interface NameSource {
        String name();
    }

    private final View root;
    private final TextView avatar;
    private final View[] dots = new View[4];
    private final NameSource nameSource;
    private String selected;
    private Bitmap photo;   // shown instead of the colour when set
    private Runnable onColorTapped;

    public ColorPicker(View root, String startColor, NameSource nameSource) {
        this.root = root;
        this.nameSource = nameSource;
        this.avatar = root.findViewById(R.id.tvAvatar);
        dots[0] = root.findViewById(R.id.color0);
        dots[1] = root.findViewById(R.id.color1);
        dots[2] = root.findViewById(R.id.color2);
        dots[3] = root.findViewById(R.id.color3);
        for (int i = 0; i < dots.length; i++) {
            final String color = Ui.AVATAR_COLORS[i];
            dots[i].setOnClickListener(v -> {
                // tell the screen first, so it can drop the photo and show the colour
                if (onColorTapped != null) onColorTapped.run();
                select(color);
            });
        }
        select(startColor == null || startColor.isEmpty() ? Ui.AVATAR_COLORS[0] : startColor);
    }

    /** Called when the user taps one of the colours (Edit profile uses it to switch from photo to colour). */
    public void setOnColorTapped(Runnable r) {
        onColorTapped = r;
    }

    public void select(String color) {
        selected = color;
        highlight();
        refresh();
    }

    /** The chosen colour is bigger; while a photo is used no colour is highlighted. */
    private void highlight() {
        for (int i = 0; i < dots.length; i++) {
            boolean on = photo == null && Ui.AVATAR_COLORS[i].equalsIgnoreCase(selected);
            dots[i].setScaleX(on ? 1.15f : 0.85f);
            dots[i].setScaleY(on ? 1.15f : 0.85f);
            dots[i].setAlpha(on ? 1f : 0.55f);
        }
    }

    public void refresh() {
        Ui.avatar(avatar, nameSource.name(), selected, photo);
    }

    /** null = no photo, show the colour. */
    public void setPhoto(Bitmap photo) {
        this.photo = photo;
        highlight();
        refresh();
    }

    public String selected() {
        return selected;
    }
}
