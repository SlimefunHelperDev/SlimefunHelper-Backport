package me.matl114.hacks.modules.inv;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import me.matl114.events.Event;
import me.matl114.events.Listener;
import me.matl114.hacks.api.BaseModule;
import me.matl114.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;

public class InventoryManager extends BaseModule {
    public int lastSyncId = 0;

    public AbstractContainerScreen<?> currentOpenScreen;
    public AbstractContainerMenu currentOpenScreenHandler;

    private static final int MAX_DEQUE_SIZE = 8;
    private final Deque<AbstractContainerMenu> historyScreens = new ArrayDeque<>();

    public static InventoryManager INSTANCE;

    public InventoryManager() {
        super("InventoryManager");
        INSTANCE = this;
    }

    @Override
    public void registerAll() {
        super.registerAll();
        registerListener(Listener.getPacketPoint().getChannel(ClientboundOpenScreenPacket.class), this::onOpenScreen);
        registerListener(
                Listener.getPacketPoint().getChannel(ClientboundMountScreenOpenPacket.class), this::onOpenMountScreen);
        registerListener(Listener.getPostOpenHandledScreen(), this::onOpenScreenCreate, Integer.MIN_VALUE);
        registerListener(Listener.getPostOpenHandledScreen(), this::onOpenHandledScreen, Integer.MIN_VALUE);
        registerListener(
                Listener.getPacketPoint().getChannel(ClientboundContainerClosePacket.class),
                this::onCloseScreen,
                Integer.MAX_VALUE);
        registerListener(
                Listener.getPacketPoint().getChannel(ServerboundContainerClosePacket.class),
                this::onCloseHandledScreen,
                Integer.MAX_VALUE);

        registerListener(
                Listener.getPacketPostHandlePoint().getChannel(ClientboundContainerSetSlotPacket.class),
                this::onScreenHandlerSlotUpdate,
                Integer.MIN_VALUE);
        registerListener(
                Listener.getPacketPostHandlePoint().getChannel(ClientboundContainerSetContentPacket.class),
                this::onInventoryUpdate,
                Integer.MIN_VALUE);

        registerListener(Listener.getGameJoinPoint(), this::onGameJoin);
        registerListener(Listener.getServerLeavePoint(), this::resetTrackedScreen);
        registerListener(Listener.getWorldSwitchPoint(), this::resetTrackedScreen);
    }

    public AbstractContainerMenu getCurrentServerScreenHandler(LocalPlayer player) {
        if (player == null) {
            return null;
        }
        return currentOpenScreenHandler != null ? currentOpenScreenHandler : player.containerMenu;
    }

    public Screen getCurrentServerScreen(LocalPlayer player) {
        return getCurrentServerOpeningScreen(player);
    }

    public AbstractContainerScreen<?> getCurrentServerOpeningScreen(LocalPlayer player) {
        if (player == null) {
            return null;
        }
        AbstractContainerScreen<?> nowScreen = currentOpenScreen;
        if (nowScreen == null && Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> handled) {
            nowScreen = handled;
        }
        return nowScreen instanceof CreativeModeInventoryScreen ? null : nowScreen;
    }

    private void resetTrackedScreen() {
        currentOpenScreen = null;
        currentOpenScreenHandler = null;
    }

    private void onOpenScreen(Event<ClientboundOpenScreenPacket> packet) {
        lastSyncId = packet.context.getContainerId();
    }

    private void onOpenMountScreen(Event<ClientboundMountScreenOpenPacket> packet) {
        lastSyncId = packet.context.getContainerId();
    }

    private void onOpenHandledScreen(Event<AbstractContainerScreen<?>> event) {
        resetTrackedScreen();
        AbstractContainerScreen<?> screen = event.context;
        if (screen instanceof CreativeModeInventoryScreen) {
            return;
        }
        currentOpenScreenHandler = screen.getMenu();
        if (screen.getMenu() == mc.player.containerMenu) {
            currentOpenScreen = screen;
        } else {
            currentOpenScreen = null;
        }
    }

    private void onOpenScreenCreate(Event<AbstractContainerScreen<?>> eventScreen) {
        if (eventScreen.context != null && eventScreen.context.getMenu() != null) {
            historyScreens.addLast(eventScreen.context.getMenu());
        }
        while (historyScreens.size() > MAX_DEQUE_SIZE) {
            historyScreens.removeFirst();
        }
    }

    private void onCloseScreen(Event<ClientboundContainerClosePacket> event) {
        if (event.isCancelled()) return;
        int syncId = event.context.getContainerId();
        if (currentOpenScreenHandler != null && currentOpenScreenHandler.containerId == syncId) {
            resetTrackedScreen();
        }
    }

    private void onCloseHandledScreen(Event<ServerboundContainerClosePacket> event) {
        if (event.isCancelled()) return;
        if (currentOpenScreenHandler != null
                && currentOpenScreenHandler.containerId == event.context.getContainerId()) {
            resetTrackedScreen();
        }
    }

    private void onScreenHandlerSlotUpdate(Event<ClientboundContainerSetSlotPacket> event) {
        LocalPlayer player = mc.player;
        AbstractContainerMenu handler = currentOpenScreenHandler;
        if (player != null
                && handler != null
                && handler != player.containerMenu
                && event.context.getContainerId() == handler.containerId) {
            handler.setItem(event.context.getSlot(), event.context.getStateId(), event.context.getItem());
        }
        if (player == null || mc.level == null) return;
        AbstractContainerMenu clientHandler = player.containerMenu;
        int syncId = event.context.getContainerId();
        if (mc.gameMode.getPlayerMode().isSurvival()
                && getCurrentServerScreenHandler(player).containerId != syncId
                && clientHandler.containerId != syncId
                && syncId != 0) {
            // maybe we click too fast that we miss something
            var pkt = event.context;
            for (var oldHandler : historyScreens) {
                if (oldHandler.containerId == syncId) {
                    oldHandler.setItem(pkt.getSlot(), pkt.getStateId(), pkt.getItem());
                    return;
                }
            }
        }
    }

    private void onInventoryUpdate(Event<ClientboundContainerSetContentPacket> event) {
        LocalPlayer player = mc.player;
        AbstractContainerMenu handler = currentOpenScreenHandler;
        if (player != null
                && handler != null
                && handler != player.containerMenu
                && event.context.containerId() == handler.containerId) {
            handler.initializeContents(event.context.stateId(), event.context.items(), event.context.carriedItem());
        }
        if (player == null || mc.level == null) return;
        AbstractContainerMenu clientHandler = player.containerMenu;
        int syncId = event.context.containerId();
        if (mc.gameMode.getPlayerMode().isSurvival()
                && getCurrentServerScreenHandler(player).containerId != syncId
                && clientHandler.containerId != syncId
                && syncId != 0) {
            // maybe we click too fast that we miss something
            var pkt = event.context;
            for (var oldHandler : historyScreens) {
                if (oldHandler.containerId == syncId) {
                    oldHandler.initializeContents(pkt.stateId(), pkt.items(), pkt.carriedItem());
                    return;
                }
            }
        }
    }

    private void onGameJoin() {
        lastSyncId = 0;
        historyScreens.clear();
        resetTrackedScreen();
    }

    public void executePredictInventoryAction(Container topInventory, Consumer<AbstractContainerMenu> callback) {
        int nextPredictedIndex = (lastSyncId % 100) + 1;
        LocalPlayer player = Minecraft.getInstance().player;
        AbstractContainerMenu fakeScreenHandler = new ChestMenu(
                ScreenUtils.getGenericScreenType(topInventory.getContainerSize()),
                nextPredictedIndex,
                player.getInventory(),
                topInventory,
                ((topInventory.getContainerSize() - 1) / 9) + 1);
        AbstractContainerMenu handler = player.containerMenu;
        try {
            player.containerMenu = fakeScreenHandler;
            callback.accept(fakeScreenHandler);
        } finally {
            player.containerMenu = handler;
        }
    }

    public void closeServerScreen() {
        if (mc.player == null) {
            return;
        }
        var handler = getCurrentServerScreenHandler(mc.player);
        closeServerScreen(handler.containerId);
    }

    public void closeServerScreen(int syncId) {
        if (syncId != mc.player.inventoryMenu.containerId) {
            mc.getConnection().send(new ServerboundContainerClosePacket(syncId));
            mc.player.containerMenu = mc.player.inventoryMenu;
        }
        // do not close other screen
        // close screen even if syncId mismatch.
        if (mc.gui.screen() instanceof AbstractContainerScreen<?> handledScreen
                && handledScreen.getMenu().containerId == syncId) {
            mc.gui.setScreen(null);
        }
    }

    public void closeLocalScreen() {
        var handler = mc.player.containerMenu;
        mc.getConnection().send(new ServerboundContainerClosePacket(handler.containerId));
        mc.player.containerMenu = mc.player.inventoryMenu;
        // do not match the handledScreen
        if (mc.gui.screen() instanceof AbstractContainerScreen<?> handled
                && handler.containerId == handled.getMenu().containerId) {
            mc.gui.setScreen(null);
        }
    }
}
