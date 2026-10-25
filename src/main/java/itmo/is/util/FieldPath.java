package itmo.is.util;

public final class FieldPath {
    private FieldPath() {}

    public static String join(String prefix, String field) {
        return prefix.isEmpty() ? field : prefix + "." + field;
    }
}
