package net.imaddon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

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
        List<Integer> result = match(regex(id), names);
        if (result.isEmpty() && id.endsWith("_guitar") && !id.startsWith("bass")) {
            List<Integer> guitars = match("^(?!.*bass).*(guitar|gtr)", names);
            if (!guitars.isEmpty()) {
                result = id.startsWith("acoustic") || guitars.size() == 1
                        ? guitars.subList(0, 1) : guitars.subList(1, guitars.size());
            }
        }
        return new ArrayList<>(result);
    }

    private static List<Integer> match(String regex, List<String> names) {
        Pattern pattern = Pattern.compile(regex);
        List<Integer> found = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            if (pattern.matcher(names.get(i).toLowerCase(Locale.ROOT)).find()) found.add(i);
        }
        return found;
    }
}
