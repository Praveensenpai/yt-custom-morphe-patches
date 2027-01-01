package app.paisen.myjiolite.extension;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Filters only explicitly optional display labels, retaining unknown or mixed account content. */
public final class MyJioLiteFilter {
    private MyJioLiteFilter() { }

    static boolean optionalTitle(String title) {
        if (title == null) return false;
        switch (title.trim().toLowerCase(Locale.ROOT)) {
            case "stories":
            case "curated for you":
            case "news":
            case "entertainment":
            case "games":
            case "music":
            case "shopping":
            case "movies":
            case "tv":
            case "fiber":
            case "jiofiber":
            case "jio fiber":
            case "airfiber":
            case "jioairfiber":
            case "jio airfiber":
            case "jiohome":
            case "jio home":
            case "jiocloud":
            case "jio cloud":
            case "jio ai cloud":
            case "jioai cloud":
            case "jiosaavn":
            case "jio saavn":
            case "jiotv":
            case "jio tv":
            case "jiohotstar":
            case "jio hotstar":
            case "jiocinema":
            case "jio cinema":
            case "jiogames":
            case "jio games":
            case "jiomart":
            case "jio mart":
            case "jiotunes":
            case "jio tunes":
                return true;
            default:
                return false;
        }
    }

    private static String readTitle(Object item) {
        if (item == null) return null;
        String type = item.getClass().getName();
        switch (type) {
            case "com.jio.myjio.dashboard.pojo.home.HomeMainContent":
            case "com.jio.myjio.dashboard.pojo.home.HomeItem":
            case "com.jio.myjio.dashboard.pojo.Item":
            case "com.jio.myjio.myjionavigation.ui.topnavigation.data.navigation.NavigationBean":
                break;
            default:
                return null;
        }
        try {
            Method title = item.getClass().getMethod("getTitle");
            Object value = title.invoke(item);
            return value instanceof String ? (String) value : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    static <T> List<T> filter(List<T> source, Function<? super T, String> titleReader) {
        if (source == null || source.isEmpty()) return source;
        List<T> kept = new ArrayList<>(source.size());
        for (T item : source) {
            if (!optionalTitle(titleReader.apply(item))) kept.add(item);
        }
        // Some host adapters assume at least one item. Preserve a wholly optional list.
        if (kept.isEmpty() || kept.size() == source.size()) return source;
        return kept;
    }

    public static List<?> filterDisplayList(List<?> source) {
        return filter(source, MyJioLiteFilter::readTitle);
    }

    public static List<?> hideNewsBriefs(List<?> source) {
        return source == null || source.isEmpty() ? source : new ArrayList<>();
    }
}
