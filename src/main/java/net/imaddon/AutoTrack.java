package net.imaddon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Підбирає доріжки пісні за їхніми назвами. Порожній список: мод грає все, як раніше. */
public final class AutoTrack {
    private static String regex(String id) {
        return switch (id) {
            case "acoustic_guitar" -> "acoustic (guitar|gtr)|acoustic(?!.*(bass|piano))|nylon|steel (guitar|string)";
            case "electric_guitar" -> "electric (guitar|gtr)|overdriv|distort|(clean|muted|jazz|lead|rhythm|elec\\.?) ?(guitar|gtr)";
            case "bass_guitar" -> "\\bbass\\b(?!.*drum)";
            case "violin" -> "violin|viola|fiddle|strings";
            case "saxophone" -> "sax";
            case "harp" -> "\\bharp\\b";
            case "accordion" -> "accordion|bandoneon";
            case "xylophone" -> "xylophone|marimba|glockenspiel|vibraphone";
            case "drums" -> "drum|percussion";
            default -> "(?!)";
        };
    }

    public static List<Integer> pick(String id, List<String> names) {
        List<Integer> found = match(regex(id), names);
        if (found.isEmpty() && id.endsWith("_guitar") && !id.startsWith("bass")) {
            // доріжки названі просто "Guitar 1", "Guitar 2": перша акустиці, решта електро
            List<Integer> any = match("^(?!.*bass).*(guitar|gtr)", names);
            if (!any.isEmpty()) {
                found = id.startsWith("acoustic") || any.size() == 1 ? any.subList(0, 1) : any.subList(1, any.size());
            }
        }
        return new ArrayList<>(found);
    }

    private static List<Integer> match(String regex, List<String> names) {
        Pattern pattern = Pattern.compile(regex);
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            if (pattern.matcher(names.get(i).toLowerCase(Locale.ROOT)).find()) result.add(i);
        }
        return result;
    }
}
