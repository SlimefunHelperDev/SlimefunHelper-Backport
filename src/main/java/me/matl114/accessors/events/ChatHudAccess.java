package me.matl114.accessors.events;

import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;

public interface ChatHudAccess {
    public void setUniqueMessageId(String id);

    public void addPendingUniqueMessageId(String id);

    public void clearPendingUniqueMessageIds();

    public List<GuiMessage.Line> getVisibleLines();

    public void clearUniqueMessages(String id);

    public static ChatHudAccess of(ChatComponent chatHud) {
        return (ChatHudAccess) chatHud;
    }
}
