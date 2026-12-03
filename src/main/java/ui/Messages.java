package ui;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

final class Messages {
    private static final ResourceBundle.Control PROPERTIES =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
    private static final List<String> COMMANDS = List.of("draw", "skip", "future", "shuffle", "favor",
            "soundcheck", "second", "attack", "pair", "hand");
    private final Locale locale;
    private final ResourceBundle bundle;

    Messages(Locale locale) {
        this.locale = locale;
        bundle = ResourceBundle.getBundle("i18n.Messages", locale, PROPERTIES);
    }

    static List<Messages> available() {
        ResourceBundle registry = ResourceBundle.getBundle("i18n.languages", Locale.ROOT, PROPERTIES);
        return Arrays.stream(registry.getString("available").split(","))
                .map(String::trim).map(Locale::forLanguageTag).map(Messages::new).collect(Collectors.toList());
    }

    String tag() {
        return locale.toLanguageTag();
    }

    String text(String key, Object... arguments) {
        return new MessageFormat(bundle.getString(key), locale).format(arguments);
    }

    String card(String id) {
        String key = "card." + id;
        return bundle.containsKey(key) ? bundle.getString(key) : id;
    }

    String cards(List<String> ids) {
        return ids.stream().map(this::card).collect(Collectors.joining(", ", "[", "]"));
    }

    String command(String input) {
        String token = input.strip().toLowerCase(Locale.ROOT);
        for (String id : COMMANDS) {
            if (token.equalsIgnoreCase(bundle.getString("command." + id))) {
                return id;
            }
        }
        return token;
    }

    boolean isNopeResponse(String input) {
        return input.strip().equalsIgnoreCase(text("command.nope"));
    }

    String menu() {
        List<String> words = COMMANDS.stream().map(id -> bundle.getString("command." + id))
                .collect(Collectors.toList());
        int last = words.size() - 1;
        return text("menu.last", String.join(", ", words.subList(0, last)), words.get(last));
    }
}
