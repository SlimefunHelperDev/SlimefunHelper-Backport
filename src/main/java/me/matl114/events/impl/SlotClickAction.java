package me.matl114.events.impl;

import net.minecraft.world.inventory.ClickType;

public record SlotClickAction(ClickType actionType, int syncId, int slotId, int button) {}
