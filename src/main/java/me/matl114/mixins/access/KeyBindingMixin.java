package me.matl114.mixins.access;

import com.mojang.blaze3d.platform.InputConstants;
import me.matl114.accessors.access.KeyBindAccess;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(KeyMapping.class)
public abstract class KeyBindingMixin implements KeyBindAccess {
    @Shadow
    private InputConstants.Key key;

    public InputConstants.Key getBoundKey() {
        return key;
    }

    @Unique
    private static final Minecraft mc = Minecraft.getInstance();

    public void resetKeyState() {
        int code = key.getValue();
        if (key.getType() == InputConstants.Type.MOUSE) {
            setDown(
                    switch (code) {
                        case InputConstants.MOUSE_BUTTON_LEFT -> mc.mouseHandler.isLeftPressed();
                        case InputConstants.MOUSE_BUTTON_MIDDLE -> mc.mouseHandler.isMiddlePressed();
                        case InputConstants.MOUSE_BUTTON_RIGHT -> mc.mouseHandler.isRightPressed();
                        default -> false;
                    });
        } else {
            setDown(InputConstants.isKeyDown(code));
        }
    }

    @Shadow
    public abstract void setDown(boolean b);
}
