package app.paisen.ytfilter.extension.music;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Cached reflection helpers into Morphe's YouTube Music extension classes.
 */
public final class YtmLiteBridge {

    private static volatile boolean settingsInit;
    private static Class<?> musicSettingsClass;
    private static Class<?> sharedYouTubeSettingsClass;
    private static Method settingSaveMethod;

    private static volatile boolean formatInit;
    private static Method formatMimeTypeMethod;
    private static Method formatItagMethod;

    private YtmLiteBridge() {
    }

    private static void ensureSettingsInit() {
        if (settingsInit) {
            return;
        }
        synchronized (YtmLiteBridge.class) {
            if (settingsInit) {
                return;
            }
            try {
                musicSettingsClass = Class.forName("app.morphe.extension.music.settings.Settings");
            } catch (Throwable ignored) {
            }
            try {
                sharedYouTubeSettingsClass = Class.forName(
                        "app.morphe.extension.shared.settings.SharedYouTubeSettings");
            } catch (Throwable ignored) {
            }
            try {
                Class<?> settingClass = Class.forName("app.morphe.extension.shared.settings.Setting");
                settingSaveMethod = settingClass.getMethod("save", Object.class);
            } catch (Throwable ignored) {
            }
            settingsInit = true;
        }
    }

    private static void ensureFormatInit() {
        if (formatInit) {
            return;
        }
        synchronized (YtmLiteBridge.class) {
            if (formatInit) {
                return;
            }
            try {
                Class<?> fmtIf = Class.forName(
                        "app.morphe.extension.shared.patches.VideoFormat$FormatInterface");
                formatMimeTypeMethod = fmtIf.getMethod("patch_getMimeType");
                formatItagMethod = fmtIf.getMethod("patch_getItag");
            } catch (Throwable ignored) {
            }
            formatInit = true;
        }
    }

    private static Field findSettingField(String fieldName) {
        if (musicSettingsClass != null) {
            try {
                return musicSettingsClass.getField(fieldName);
            } catch (NoSuchFieldException ignored) {
            }
        }
        if (sharedYouTubeSettingsClass != null) {
            try {
                return sharedYouTubeSettingsClass.getField(fieldName);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    public static void saveSetting(String fieldName, Object value) {
        ensureSettingsInit();
        if (settingSaveMethod == null) {
            return;
        }
        try {
            Field field = findSettingField(fieldName);
            if (field == null) {
                return;
            }
            Object setting = field.get(null);
            if (setting != null) {
                settingSaveMethod.invoke(setting, value);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void saveEnumSetting(String fieldName, String enumClassName, String enumConstant) {
        ensureSettingsInit();
        if (settingSaveMethod == null) {
            return;
        }
        try {
            Field field = findSettingField(fieldName);
            if (field == null) {
                return;
            }
            Object setting = field.get(null);
            if (setting == null) {
                return;
            }
            Class<? extends Enum> enumCls = (Class<? extends Enum>) Class.forName(enumClassName);
            Enum<?> val = Enum.valueOf(enumCls, enumConstant);
            settingSaveMethod.invoke(setting, val);
        } catch (Throwable ignored) {
        }
    }

    public static String getFormatMimeType(Object format) {
        ensureFormatInit();
        if (format == null || formatMimeTypeMethod == null) {
            return null;
        }
        try {
            Object res = formatMimeTypeMethod.invoke(format);
            return res instanceof String ? (String) res : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static int getFormatItag(Object format) {
        ensureFormatInit();
        if (format == null || formatItagMethod == null) {
            return -1;
        }
        try {
            Object res = formatItagMethod.invoke(format);
            return res instanceof Integer ? (Integer) res : -1;
        } catch (Throwable t) {
            return -1;
        }
    }
}
