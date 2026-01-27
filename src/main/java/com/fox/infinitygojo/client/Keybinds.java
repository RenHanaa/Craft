package com.fox.infinitygojo.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

public class Keybinds {
    public static final String CATEGORY = "key.categories.infinitygojo";
    public static final KeyMapping TOGGLE_INFINITY = new KeyMapping(
            "key.infinitygojo.toggle",
            KeyConflictContext.IN_GAME,
            KeyModifier.SHIFT,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            CATEGORY
    );

    private Keybinds() {}
}
