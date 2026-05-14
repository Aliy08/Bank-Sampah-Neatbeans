package utils;

import model.user;

public class Sessions {

    private static user current;

    public static void set(user u) {
        current = u;
    }

    public static user get() {
        return current;
    }

    public static void clear() {
        current = null;
    }
}
