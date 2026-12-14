package com.port.logistics.web;

import org.springframework.beans.BeansException;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/** Bean tiện ích dùng trong Thymeleaf: ${@crudHelper.get(row, 'vessel.name')} */
@Component("crudHelper")
public class CrudHelper {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter ISO_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private Object value(Object o, String path) {
        if (o == null) return null;
        try {
            return new BeanWrapperImpl(o).getPropertyValue(path);
        } catch (BeansException e) {
            return null;
        }
    }

    /** Giá trị hiển thị (đã định dạng) */
    public String get(Object o, String path) {
        Object v = value(o, path);
        if (v == null) return "";
        if (v instanceof LocalDateTime t) return t.format(DT);
        if (v instanceof LocalDate d) return d.format(D);
        if (v instanceof Boolean b) return b ? "✔" : "";
        if (v instanceof BigDecimal n) return new DecimalFormat("#,##0.##").format(n);
        return v.toString();
    }

    /** Giá trị thô để đổ vào ô input */
    public String raw(Object o, String path) {
        Object v = value(o, path);
        if (v == null) return "";
        if (v instanceof LocalDateTime t) return t.format(ISO_DT);
        return v.toString();
    }

    /** Tạo danh sách [id, nhãn] cho thẻ select */
    public <T> List<String[]> opts(Collection<T> items, Function<T, String> label) {
        List<String[]> r = new ArrayList<>();
        for (T i : items) r.add(new String[]{String.valueOf(value(i, "id")), label.apply(i)});
        return r;
    }
}
