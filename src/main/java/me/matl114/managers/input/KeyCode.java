package me.matl114.managers.input;

import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import javax.annotation.Nullable;
import me.matl114.accessors.access.KeyBindAccess;
import me.matl114.utils.Debug;
import me.matl114.utils.LegacyGLFW;
import net.minecraft.client.KeyMapping;

public class KeyCode {
    private static final Int2ObjectOpenHashMap<String> MAP_KEY_TO_NAME = new Int2ObjectOpenHashMap<>();
    private static final Object2IntOpenHashMap<String> MAP_NAME_TO_KEY = new Object2IntOpenHashMap<>();

    public static final int KEY_NONE = LegacyGLFW.GLFW_KEY_UNKNOWN;

    public static final int KEY_SPACE = LegacyGLFW.GLFW_KEY_SPACE;
    public static final int KEY_APOSTROPHE = LegacyGLFW.GLFW_KEY_APOSTROPHE;
    public static final int KEY_COMMA = LegacyGLFW.GLFW_KEY_COMMA;
    public static final int KEY_MINUS = LegacyGLFW.GLFW_KEY_MINUS;
    public static final int KEY_PERIOD = LegacyGLFW.GLFW_KEY_PERIOD;
    public static final int KEY_SLASH = LegacyGLFW.GLFW_KEY_SLASH;
    public static final int KEY_0 = LegacyGLFW.GLFW_KEY_0;
    public static final int KEY_1 = LegacyGLFW.GLFW_KEY_1;
    public static final int KEY_2 = LegacyGLFW.GLFW_KEY_2;
    public static final int KEY_3 = LegacyGLFW.GLFW_KEY_3;
    public static final int KEY_4 = LegacyGLFW.GLFW_KEY_4;
    public static final int KEY_5 = LegacyGLFW.GLFW_KEY_5;
    public static final int KEY_6 = LegacyGLFW.GLFW_KEY_6;
    public static final int KEY_7 = LegacyGLFW.GLFW_KEY_7;
    public static final int KEY_8 = LegacyGLFW.GLFW_KEY_8;
    public static final int KEY_9 = LegacyGLFW.GLFW_KEY_9;
    public static final int KEY_SEMICOLON = LegacyGLFW.GLFW_KEY_SEMICOLON;
    public static final int KEY_EQUAL = LegacyGLFW.GLFW_KEY_EQUAL;
    public static final int KEY_A = LegacyGLFW.GLFW_KEY_A;
    public static final int KEY_B = LegacyGLFW.GLFW_KEY_B;
    public static final int KEY_C = LegacyGLFW.GLFW_KEY_C;
    public static final int KEY_D = LegacyGLFW.GLFW_KEY_D;
    public static final int KEY_E = LegacyGLFW.GLFW_KEY_E;
    public static final int KEY_F = LegacyGLFW.GLFW_KEY_F;
    public static final int KEY_G = LegacyGLFW.GLFW_KEY_G;
    public static final int KEY_H = LegacyGLFW.GLFW_KEY_H;
    public static final int KEY_I = LegacyGLFW.GLFW_KEY_I;
    public static final int KEY_J = LegacyGLFW.GLFW_KEY_J;
    public static final int KEY_K = LegacyGLFW.GLFW_KEY_K;
    public static final int KEY_L = LegacyGLFW.GLFW_KEY_L;
    public static final int KEY_M = LegacyGLFW.GLFW_KEY_M;
    public static final int KEY_N = LegacyGLFW.GLFW_KEY_N;
    public static final int KEY_O = LegacyGLFW.GLFW_KEY_O;
    public static final int KEY_P = LegacyGLFW.GLFW_KEY_P;
    public static final int KEY_Q = LegacyGLFW.GLFW_KEY_Q;
    public static final int KEY_R = LegacyGLFW.GLFW_KEY_R;
    public static final int KEY_S = LegacyGLFW.GLFW_KEY_S;
    public static final int KEY_T = LegacyGLFW.GLFW_KEY_T;
    public static final int KEY_U = LegacyGLFW.GLFW_KEY_U;
    public static final int KEY_V = LegacyGLFW.GLFW_KEY_V;
    public static final int KEY_W = LegacyGLFW.GLFW_KEY_W;
    public static final int KEY_X = LegacyGLFW.GLFW_KEY_X;
    public static final int KEY_Y = LegacyGLFW.GLFW_KEY_Y;
    public static final int KEY_Z = LegacyGLFW.GLFW_KEY_Z;
    public static final int KEY_LEFT_BRACKET = LegacyGLFW.GLFW_KEY_LEFT_BRACKET;
    public static final int KEY_BACKSLASH = LegacyGLFW.GLFW_KEY_BACKSLASH;
    public static final int KEY_RIGHT_BRACKET = LegacyGLFW.GLFW_KEY_RIGHT_BRACKET;
    public static final int KEY_GRAVE_ACCENT = LegacyGLFW.GLFW_KEY_GRAVE_ACCENT;
    public static final int KEY_WORLD_1 = LegacyGLFW.GLFW_KEY_WORLD_1;
    public static final int KEY_WORLD_2 = LegacyGLFW.GLFW_KEY_WORLD_2;
    public static final int KEY_ESCAPE = LegacyGLFW.GLFW_KEY_ESCAPE;
    public static final int KEY_ENTER = LegacyGLFW.GLFW_KEY_ENTER;
    public static final int KEY_TAB = LegacyGLFW.GLFW_KEY_TAB;
    public static final int KEY_BACKSPACE = LegacyGLFW.GLFW_KEY_BACKSPACE;
    public static final int KEY_INSERT = LegacyGLFW.GLFW_KEY_INSERT;
    public static final int KEY_DELETE = LegacyGLFW.GLFW_KEY_DELETE;
    public static final int KEY_RIGHT = LegacyGLFW.GLFW_KEY_RIGHT;
    public static final int KEY_LEFT = LegacyGLFW.GLFW_KEY_LEFT;
    public static final int KEY_DOWN = LegacyGLFW.GLFW_KEY_DOWN;
    public static final int KEY_UP = LegacyGLFW.GLFW_KEY_UP;
    public static final int KEY_PAGE_UP = LegacyGLFW.GLFW_KEY_PAGE_UP;
    public static final int KEY_PAGE_DOWN = LegacyGLFW.GLFW_KEY_PAGE_DOWN;
    public static final int KEY_HOME = LegacyGLFW.GLFW_KEY_HOME;
    public static final int KEY_END = LegacyGLFW.GLFW_KEY_END;
    public static final int KEY_CAPS_LOCK = LegacyGLFW.GLFW_KEY_CAPS_LOCK;
    public static final int KEY_SCROLL_LOCK = LegacyGLFW.GLFW_KEY_SCROLL_LOCK;
    public static final int KEY_NUM_LOCK = LegacyGLFW.GLFW_KEY_NUM_LOCK;
    public static final int KEY_PRINT_SCREEN = LegacyGLFW.GLFW_KEY_PRINT_SCREEN;
    public static final int KEY_PAUSE = LegacyGLFW.GLFW_KEY_PAUSE;
    public static final int KEY_F1 = LegacyGLFW.GLFW_KEY_F1;
    public static final int KEY_F2 = LegacyGLFW.GLFW_KEY_F2;
    public static final int KEY_F3 = LegacyGLFW.GLFW_KEY_F3;
    public static final int KEY_F4 = LegacyGLFW.GLFW_KEY_F4;
    public static final int KEY_F5 = LegacyGLFW.GLFW_KEY_F5;
    public static final int KEY_F6 = LegacyGLFW.GLFW_KEY_F6;
    public static final int KEY_F7 = LegacyGLFW.GLFW_KEY_F7;
    public static final int KEY_F8 = LegacyGLFW.GLFW_KEY_F8;
    public static final int KEY_F9 = LegacyGLFW.GLFW_KEY_F9;
    public static final int KEY_F10 = LegacyGLFW.GLFW_KEY_F10;
    public static final int KEY_F11 = LegacyGLFW.GLFW_KEY_F11;
    public static final int KEY_F12 = LegacyGLFW.GLFW_KEY_F12;
    public static final int KEY_F13 = LegacyGLFW.GLFW_KEY_F13;
    public static final int KEY_F14 = LegacyGLFW.GLFW_KEY_F14;
    public static final int KEY_F15 = LegacyGLFW.GLFW_KEY_F15;
    public static final int KEY_F16 = LegacyGLFW.GLFW_KEY_F16;
    public static final int KEY_F17 = LegacyGLFW.GLFW_KEY_F17;
    public static final int KEY_F18 = LegacyGLFW.GLFW_KEY_F18;
    public static final int KEY_F19 = LegacyGLFW.GLFW_KEY_F19;
    public static final int KEY_F20 = LegacyGLFW.GLFW_KEY_F20;
    public static final int KEY_F21 = LegacyGLFW.GLFW_KEY_F21;
    public static final int KEY_F22 = LegacyGLFW.GLFW_KEY_F22;
    public static final int KEY_F23 = LegacyGLFW.GLFW_KEY_F23;
    public static final int KEY_F24 = LegacyGLFW.GLFW_KEY_F24;
    public static final int KEY_F25 = LegacyGLFW.GLFW_KEY_F25;
    public static final int KEY_KP_0 = LegacyGLFW.GLFW_KEY_KP_0;
    public static final int KEY_KP_1 = LegacyGLFW.GLFW_KEY_KP_1;
    public static final int KEY_KP_2 = LegacyGLFW.GLFW_KEY_KP_2;
    public static final int KEY_KP_3 = LegacyGLFW.GLFW_KEY_KP_3;
    public static final int KEY_KP_4 = LegacyGLFW.GLFW_KEY_KP_4;
    public static final int KEY_KP_5 = LegacyGLFW.GLFW_KEY_KP_5;
    public static final int KEY_KP_6 = LegacyGLFW.GLFW_KEY_KP_6;
    public static final int KEY_KP_7 = LegacyGLFW.GLFW_KEY_KP_7;
    public static final int KEY_KP_8 = LegacyGLFW.GLFW_KEY_KP_8;
    public static final int KEY_KP_9 = LegacyGLFW.GLFW_KEY_KP_9;
    public static final int KEY_KP_DECIMAL = LegacyGLFW.GLFW_KEY_KP_DECIMAL;
    public static final int KEY_KP_DIVIDE = LegacyGLFW.GLFW_KEY_KP_DIVIDE;
    public static final int KEY_KP_MULTIPLY = LegacyGLFW.GLFW_KEY_KP_MULTIPLY;
    public static final int KEY_KP_SUBTRACT = LegacyGLFW.GLFW_KEY_KP_SUBTRACT;
    public static final int KEY_KP_ADD = LegacyGLFW.GLFW_KEY_KP_ADD;
    public static final int KEY_KP_ENTER = LegacyGLFW.GLFW_KEY_KP_ENTER;
    public static final int KEY_KP_EQUAL = LegacyGLFW.GLFW_KEY_KP_EQUAL;
    public static final int KEY_LEFT_SHIFT = LegacyGLFW.GLFW_KEY_LEFT_SHIFT;
    public static final int KEY_LEFT_CONTROL = LegacyGLFW.GLFW_KEY_LEFT_CONTROL;
    public static final int KEY_LEFT_ALT = LegacyGLFW.GLFW_KEY_LEFT_ALT;
    public static final int KEY_LEFT_SUPER = LegacyGLFW.GLFW_KEY_LEFT_SUPER;
    public static final int KEY_RIGHT_SHIFT = LegacyGLFW.GLFW_KEY_RIGHT_SHIFT;
    public static final int KEY_RIGHT_CONTROL = LegacyGLFW.GLFW_KEY_RIGHT_CONTROL;
    public static final int KEY_RIGHT_ALT = LegacyGLFW.GLFW_KEY_RIGHT_ALT;
    public static final int KEY_RIGHT_SUPER = LegacyGLFW.GLFW_KEY_RIGHT_SUPER;
    public static final int KEY_MENU = LegacyGLFW.GLFW_KEY_MENU;

    public static final int MOUSE_BUTTON_1 = LegacyGLFW.GLFW_MOUSE_BUTTON_1 - 100;
    public static final int MOUSE_BUTTON_2 = LegacyGLFW.GLFW_MOUSE_BUTTON_2 - 100;
    public static final int MOUSE_BUTTON_3 = LegacyGLFW.GLFW_MOUSE_BUTTON_3 - 100;
    public static final int MOUSE_BUTTON_4 = LegacyGLFW.GLFW_MOUSE_BUTTON_4 - 100;
    public static final int MOUSE_BUTTON_5 = LegacyGLFW.GLFW_MOUSE_BUTTON_5 - 100;
    public static final int MOUSE_BUTTON_6 = LegacyGLFW.GLFW_MOUSE_BUTTON_6 - 100;
    public static final int MOUSE_BUTTON_7 = LegacyGLFW.GLFW_MOUSE_BUTTON_7 - 100;
    public static final int MOUSE_BUTTON_8 = LegacyGLFW.GLFW_MOUSE_BUTTON_8 - 100;

    @Nullable
    public static String getNameForKey(int keyCode) {
        return MAP_KEY_TO_NAME.get(keyCode);
    }

    public static int getKeyCodeFromName(String name) {
        return MAP_NAME_TO_KEY.getInt(name);
    }

    /**
     * 26.3 (SDL) native mouse button id -> legacy GLFW button id used by the mod.
     * native: left = 1, middle = 2, right = 3, side buttons from 4;
     * legacy: left = 0, right = 1, middle = 2, side buttons from 3.
     */
    public static int getLegacyMouseButton(int nativeButton) {
        return switch (nativeButton) {
            case InputConstants.MOUSE_BUTTON_LEFT -> LegacyGLFW.GLFW_MOUSE_BUTTON_1;
            case InputConstants.MOUSE_BUTTON_RIGHT -> LegacyGLFW.GLFW_MOUSE_BUTTON_2;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> LegacyGLFW.GLFW_MOUSE_BUTTON_3;
            default ->
                nativeButton >= InputConstants.MOUSE_BUTTON_4
                        ? nativeButton - InputConstants.MOUSE_BUTTON_4 + LegacyGLFW.GLFW_MOUSE_BUTTON_4
                        : nativeButton;
        };
    }

    /** Legacy GLFW button id used by the mod -> 26.3 (SDL) native mouse button id. */
    public static int getNativeMouseButton(int legacyButton) {
        return switch (legacyButton) {
            case LegacyGLFW.GLFW_MOUSE_BUTTON_1 -> InputConstants.MOUSE_BUTTON_LEFT;
            case LegacyGLFW.GLFW_MOUSE_BUTTON_2 -> InputConstants.MOUSE_BUTTON_RIGHT;
            case LegacyGLFW.GLFW_MOUSE_BUTTON_3 -> InputConstants.MOUSE_BUTTON_MIDDLE;
            default ->
                legacyButton >= LegacyGLFW.GLFW_MOUSE_BUTTON_4
                        ? legacyButton - LegacyGLFW.GLFW_MOUSE_BUTTON_4 + InputConstants.MOUSE_BUTTON_4
                        : legacyButton;
        };
    }

    public static int getKeyCodeFromMouseAction(int button) {
        return button >= 0 && button < 8 ? button - 100 : KEY_NONE;
    }

    public static int toInputScanCode(int keyCode) {
        String name = MAP_KEY_TO_NAME.get(keyCode);
        if (name == null) {
            return 0;
        }
        String inputName =
                switch (name) {
                    case "ENTER" -> "return";
                    case "LEFT_BRACKET" -> "left.bracket";
                    case "RIGHT_BRACKET" -> "right.bracket";
                    case "GRAVE_ACCENT" -> "grave.accent";
                    case "LEFT_CONTROL" -> "left.control";
                    case "RIGHT_CONTROL" -> "right.control";
                    case "LEFT_SHIFT" -> "left.shift";
                    case "RIGHT_SHIFT" -> "right.shift";
                    case "LEFT_ALT" -> "left.alt";
                    case "RIGHT_ALT" -> "right.alt";
                    case "LEFT_SUPER" -> "left.gui";
                    case "RIGHT_SUPER" -> "right.gui";
                    case "KP_DECIMAL" -> "keypad.period";
                    case "KP_DIVIDE" -> "keypad.divide";
                    case "KP_MULTIPLY" -> "keypad.multiply";
                    case "KP_SUBTRACT" -> "keypad.subtract";
                    case "KP_ADD" -> "keypad.add";
                    case "KP_ENTER" -> "keypad.enter";
                    case "KP_EQUAL" -> "keypad.equal";
                    case "MENU" -> "menu";
                    case "WORLD_1" -> "world.1";
                    case "WORLD_2" -> "world.2";
                    default ->
                        name.startsWith("KP_") ? "keypad." + name.substring(3).toLowerCase() : name.toLowerCase();
                };
        try {
            return InputConstants.getKey("key.keyboard." + inputName).getValue();
        } catch (IllegalArgumentException ignored) {
            return 0;
        }
    }

    public static int fromInputScanCode(int scanCode) {
        String name = InputConstants.Type.KEYBOARD.getOrCreate(scanCode).getName();
        if (!name.startsWith("key.keyboard.")) {
            return KEY_NONE;
        }
        String keyName = name.substring("key.keyboard.".length()).toUpperCase().replace('.', '_');
        keyName = switch (keyName) {
            case "RETURN" -> "ENTER";
            case "LEFT_BRACKET" -> "LEFT_BRACKET";
            case "RIGHT_BRACKET" -> "RIGHT_BRACKET";
            case "GRAVE_ACCENT" -> "GRAVE_ACCENT";
            case "LEFT_CONTROL" -> "LEFT_CONTROL";
            case "RIGHT_CONTROL" -> "RIGHT_CONTROL";
            case "LEFT_SHIFT" -> "LEFT_SHIFT";
            case "RIGHT_SHIFT" -> "RIGHT_SHIFT";
            case "LEFT_ALT" -> "LEFT_ALT";
            case "RIGHT_ALT" -> "RIGHT_ALT";
            case "LEFT_GUI" -> "LEFT_SUPER";
            case "RIGHT_GUI" -> "RIGHT_SUPER";
            case "KEYPAD_PERIOD" -> "KP_DECIMAL";
            case "KEYPAD_DIVIDE" -> "KP_DIVIDE";
            case "KEYPAD_MULTIPLY" -> "KP_MULTIPLY";
            case "KEYPAD_SUBTRACT" -> "KP_SUBTRACT";
            case "KEYPAD_ADD" -> "KP_ADD";
            case "KEYPAD_ENTER" -> "KP_ENTER";
            case "KEYPAD_EQUAL" -> "KP_EQUAL";
            case "WORLD_1" -> "WORLD_1";
            case "WORLD_2" -> "WORLD_2";
            default -> keyName.startsWith("KEYPAD_") ? "KP_" + keyName.substring(7) : keyName;
        };
        return MAP_NAME_TO_KEY.getInt(keyName);
    }

    public static int getKeyCodeFromBinding(KeyMapping keyBind) {
        InputConstants.Key key = KeyBindAccess.of(keyBind).getBoundKey();
        return switch (key.getType()) {
            case MOUSE -> getKeyCodeFromMouseAction(getLegacyMouseButton(key.getValue()));
            case KEYBOARD -> fromInputScanCode(key.getValue());
            default -> KEY_NONE;
        };
    }

    public static void init() {}

    public static Map<String, Integer> getKeyMap() {
        return Collections.unmodifiableMap(MAP_NAME_TO_KEY);
    }

    static {
        MAP_NAME_TO_KEY.defaultReturnValue(KEY_NONE);

        for (Field field : KeyCode.class.getDeclaredFields()) {
            try {
                String name = field.getName();
                int keyCode = KEY_NONE;

                if (name.startsWith("KEY_")) {
                    name = name.substring(4);
                    keyCode = field.getInt(null);
                } else if (name.startsWith("MOUSE_")) {
                    name = name.substring(6);
                    keyCode = field.getInt(null);
                }

                if (keyCode != KEY_NONE) {
                    MAP_KEY_TO_NAME.put(keyCode, name);
                    MAP_NAME_TO_KEY.put(name, keyCode);
                }
            } catch (Exception e) {
                Debug.info("Failed to initialize the key name lookup!", e);
            }
        }
    }
}
