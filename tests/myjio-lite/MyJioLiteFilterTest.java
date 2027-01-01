package app.paisen.myjiolite.extension;

import com.jio.myjio.dashboard.pojo.home.HomeMainContent;
import java.util.ArrayList;
import java.util.List;

final class MyJioLiteFilterTest {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        List<String> source = List.of("Mobile", "Recharge", "Stories", "JioSaavn", "My plans", "Usage", "JioCare");
        List<String> filtered = MyJioLiteFilter.filter(source, value -> value);
        require(filtered.equals(List.of("Mobile", "Recharge", "My plans", "Usage", "JioCare")), "known non-telecom only");
        require(source.size() == 7, "input list unchanged");
        require(!MyJioLiteFilter.optionalTitle("JioFiber bill payment"), "do not use substring matching");
        require(MyJioLiteFilter.optionalTitle("  Jio Games  "), "trim and case normalize");
        List<String> unknown = List.of("Unknown widget", "Manage account", "Pay", "Active plans");
        require(MyJioLiteFilter.filter(unknown, value -> value) == unknown, "unknown items preserved");
        List<String> allOptional = List.of("Games", "Music");
        require(MyJioLiteFilter.filter(allOptional, value -> value) == allOptional, "avoid empty host lists");
        require(MyJioLiteFilter.filterDisplayList(unknown) == unknown, "unrecognized model classes unchanged");
        require(MyJioLiteFilter.hideNewsBriefs(null) == null, "preserve nullable news state");
        require(MyJioLiteFilter.hideNewsBriefs(new ArrayList<>(source)).isEmpty(), "news-only list hidden");
        var mobile = new HomeMainContent("Mobile");
        var news = new HomeMainContent("News");
        List<HomeMainContent> models = List.of(mobile, news);
        require(MyJioLiteFilter.filterDisplayList(models).equals(List.of(mobile)), "verified model contract");
        require(models.size() == 2, "verified model list unchanged");
        System.out.println("MyJio Lite filter: all 11 assertions passed");
    }
}
