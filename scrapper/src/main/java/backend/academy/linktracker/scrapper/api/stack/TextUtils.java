package backend.academy.linktracker.scrapper.api.stack;

public class TextUtils {
    public static String truncateHtmlToText(String html, int maxLength) {
        if (html == null) return "";
        String text = html.replaceAll("<[^>]*>", "");
        text = text.replaceAll("\\s+", " ").trim();
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
