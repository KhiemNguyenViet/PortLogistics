package com.port.logistics.web;

import java.util.ArrayList;
import java.util.List;

/** Mô tả 1 ô nhập liệu trong form CRUD chung. type: text|number|date|datetime-local|email|password|area|check|select */
public record Field(String name, String label, String type, List<String[]> options, boolean required) {

    public static Field of(String n, String l, String type) { return new Field(n, l, type, null, true); }
    public static Field text(String n, String l) { return of(n, l, "text"); }
    public static Field number(String n, String l) { return of(n, l, "number"); }
    public static Field date(String n, String l) { return of(n, l, "date"); }
    public static Field datetime(String n, String l) { return of(n, l, "datetime-local"); }
    public static Field email(String n, String l) { return of(n, l, "email"); }
    public static Field area(String n, String l) { return of(n, l, "area"); }
    public static Field password(String n, String l) { return new Field(n, l, "password", null, false); }
    public static Field check(String n, String l) { return new Field(n, l, "check", null, false); }
    public static Field select(String n, String l, List<String[]> opts) { return new Field(n, l, "select", opts, true); }

    public static <E extends Enum<E>> Field enumSelect(String n, String l, Class<E> e) {
        List<String[]> opts = new ArrayList<>();
        for (E c : e.getEnumConstants()) opts.add(new String[]{c.name(), c.name()});
        return select(n, l, opts);
    }

    public Field optional() { return new Field(name, label, type, options, false); }
}
