package me.matl114.gui;

import com.google.common.collect.ImmutableMap;
import java.awt.*;
import java.util.List;
import java.util.Map;
import me.matl114.plugins.MainPlugin;
import me.matl114.utils.ChatUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

public interface Constants {
    // fixme: value wrong
    Color SLOT_COLOR = new Color(139, 139, 139);
    ////    Color SLOT_HIGHLIGHT =;
    //    Colors.
    // fixme : value wrong
    Color SLOT_HIGHLIGHT_COLOR = new Color(128, 128, 128);
    int SLOT_HIGHLIGHT_INT = -2130706433;

    public static final ResourceLocation SEARCH_TEXTURE_SPRITE = MainPlugin.identifier("gui/search");

    public static final ResourceLocation FORMATTING_TEXTURE_SPRITE = MainPlugin.identifier("gui/format");

    public static final ResourceLocation LIST_TAG_SPRITE = MainPlugin.identifier("gui/list_tag");

    public static final ResourceLocation EDITOR_SPRITE = MainPlugin.identifier("gui/editor");

    public static final ResourceLocation RUN_SPRITE = MainPlugin.identifier("gui/run");

    public static final ResourceLocation REMOVE_SPRITE = MainPlugin.identifier("gui/remove");

    public static final ResourceLocation SHIFT_UP_SPRITE = MainPlugin.identifier("gui/move_up");
    public static final ResourceLocation SHIFT_DOWN_SPRITE = MainPlugin.identifier("gui/move_down");

    public static final ResourceLocation ADD_SPRITE = MainPlugin.identifier("gui/add");

    public static final ResourceLocation RESET_BUTTON_SPRITE = MainPlugin.identifier("gui/reset");

    public static final ResourceLocation EDIT_SPRITE = MainPlugin.identifier("gui/edit");

    public static final ResourceLocation SAVE_SPRITE = MainPlugin.identifier("gui/save");
    public static final ResourceLocation COPY_COMMAND_SPRITE = MainPlugin.identifier("gui/copy_command");
    public static final ResourceLocation SNBT_EDITOR_SPRITE = MainPlugin.identifier("gui/snbt_editor");

    public static final ResourceLocation TRADE_ARROW_SPRITE = MainPlugin.identifier("gui/trade_arrow");

    public static final ResourceLocation ARROW_LEFT_SPRITE = MainPlugin.identifier("gui/arrow_left");
    public static final ResourceLocation ARROW_RIGHT_SPRITE = MainPlugin.identifier("gui/arrow_right");

    public static final ResourceLocation BUTTON_SPRITE = MainPlugin.identifier("gui/button");
    public static final ResourceLocation BUTTON_HIGHLIGHT_SPRITE = MainPlugin.identifier("gui/button_highlighted");
    public static final ResourceLocation BUTTON_INACTIVE_SPRITE = MainPlugin.identifier("gui/button_disabled");

    public static final ResourceLocation LOCK_ENABLE_SPRITE = MainPlugin.identifier("gui/lock_enable");
    public static final ResourceLocation LOCK_DISABLE_SPRITE = MainPlugin.identifier("gui/lock_disable");

    public static List<Component> searchRegistryTooltips() {
        return ChatUtils.parseTooltipsTranslation("widget.gui.constants.search-registry.tooltips", "");
    }

    public static final String OPEN_LIST_EDIT_KEY = "widget.gui.constants.open-list-edit";

    public static final Component OPEN_LIST_EDIT_TEXT = Component.translatable("widget.gui.constants.open-list-edit");

    public static List<Component> openListEditTooltips() {
        return ChatUtils.parseTooltipsTranslation("widget.gui.constants.open-list-edit.tooltips", "");
    }

    public static List<Component> openListPreviewTooltips() {
        return ChatUtils.parseTooltipsTranslation("widget.gui.constants.open-list-preview.tooltips", "");
    }

    public static final ResourceLocation EXPAND_GUI_ON_SPRITE = MainPlugin.identifier("gui/triangle");
    public static final ResourceLocation EXPAND_GUI_OFF_SPRITE = MainPlugin.identifier("gui/triangle_90");

    public static final Map<EquipmentSlot, ResourceLocation> EMPTY_SLOT_TO_SPRITE =
            ImmutableMap.<EquipmentSlot, ResourceLocation>builder()
                    .put(EquipmentSlot.MAINHAND, MainPlugin.identifier("gui/empty_main_hand_slot"))
                    .put(EquipmentSlot.OFFHAND, MainPlugin.identifier("gui/empty_armor_slot_shield"))
                    .put(EquipmentSlot.FEET, MainPlugin.identifier("gui/empty_armor_slot_boots"))
                    .put(EquipmentSlot.LEGS, MainPlugin.identifier("gui/empty_armor_slot_leggings"))
                    .put(EquipmentSlot.CHEST, MainPlugin.identifier("gui/empty_armor_slot_chestplate"))
                    .put(EquipmentSlot.HEAD, MainPlugin.identifier("gui/empty_armor_slot_helmet"))
                    .build();
}
