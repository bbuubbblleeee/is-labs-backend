package itmo.is.service;

final class FieldPath {
    private FieldPath() {
    }

    static String join(String prefix, String field) {
        return prefix.isEmpty() ? field : prefix + "." + field;
    }
}
