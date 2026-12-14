package com.port.logistics.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.ui.Model;
import org.springframework.validation.DataBinder;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Controller CRUD dùng chung: chỉ cần khai báo cột (columns) và ô nhập (fields)
 * là có đủ danh sách / thêm / sửa / xóa.
 */
public abstract class CrudController<T> {

    @Autowired protected CrudHelper helper;
    @Autowired @Qualifier("mvcConversionService") protected ConversionService conversion;
    @PersistenceContext protected EntityManager em;

    protected final JpaRepository<T, Long> repo;
    protected final String path;
    protected final String title;

    protected CrudController(JpaRepository<T, Long> repo, String path, String title) {
        this.repo = repo;
        this.path = path;
        this.title = title;
    }

    protected abstract T newEntity();
    protected abstract List<Col> columns();
    protected abstract List<Field> fields();

    protected boolean hasDetail() { return false; }
    protected void beforeSave(T e, boolean isNew) {}
    protected List<T> rows() { return repo.findAll(Sort.by(Sort.Direction.DESC, "id")); }

    protected static Col c(String path, String label) { return new Col(path, label); }

    private void common(Model m) {
        m.addAttribute("title", title);
        m.addAttribute("path", path);
        m.addAttribute("detail", hasDetail());
    }

    @GetMapping
    public String list(Model m) {
        common(m);
        m.addAttribute("cols", columns());
        m.addAttribute("rows", rows());
        return "crud/list";
    }

    @GetMapping("/new")
    public String create(@RequestParam Map<String, String> p, Model m) {
        List<Field> fs = fields();
        T e = newEntity();
        bind(e, p, false, fs);
        return form(m, e, fs, p.get("returnUrl"));
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @RequestParam(required = false) String returnUrl, Model m) {
        List<Field> fs = fields();
        T e = repo.findById(id).orElseThrow();
        return form(m, e, fs, returnUrl);
    }

    private String form(Model m, T e, List<Field> fs, String returnUrl) {
        common(m);
        m.addAttribute("entity", e);
        m.addAttribute("fields", fs);
        m.addAttribute("returnUrl", safe(returnUrl));
        return "crud/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Map<String, String> p, RedirectAttributes ra) {
        List<Field> fs = fields();   // lấy trước khi sửa entity (tránh auto-flush sớm)
        String idStr = p.get("id");
        boolean isNew = idStr == null || idStr.isBlank();
        String ret = safe(p.get("returnUrl"));
        String back = path + (isNew ? "/new" : "/" + idStr + "/edit");
        try {
            T e = isNew ? newEntity() : repo.findById(Long.valueOf(idStr)).orElseThrow();
            String err = bind(e, p, true, fs);
            if (err != null) {
                ra.addFlashAttribute("error", err);
                return "redirect:" + back;
            }
            beforeSave(e, isNew);
            repo.save(e);
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:" + back;
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Không lưu được: dữ liệu bị trùng hoặc thiếu thông tin bắt buộc.");
            return "redirect:" + back;
        }
        ra.addFlashAttribute("success", "Đã lưu thành công.");
        return "redirect:" + (ret != null ? ret : path);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String returnUrl, RedirectAttributes ra) {
        try {
            repo.deleteById(id);
            ra.addFlashAttribute("success", "Đã xóa.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Không thể xóa: dữ liệu đang được sử dụng ở nơi khác.");
        }
        String r = safe(returnUrl);
        return "redirect:" + (r != null ? r : path);
    }

    /** Gán giá trị từ request vào entity. Trả về thông báo lỗi hoặc null nếu ổn. */
    protected String bind(T e, Map<String, String> p, boolean full, List<Field> fs) {
        BeanWrapper bw = new BeanWrapperImpl(e);
        DataBinder binder = new DataBinder(e);
        binder.setConversionService(conversion);
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        MutablePropertyValues pv = new MutablePropertyValues();
        for (Field f : fs) {
            String n = f.name();
            String v = p.get(n);
            if ("check".equals(f.type())) {
                if (full) pv.add(n, v != null ? "true" : "false");
                continue;
            }
            if (v == null || (!full && v.isBlank())) continue;
            if (n.endsWith(".id")) {                       // khóa ngoại
                String rel = n.substring(0, n.length() - 3);
                Object ref = null;
                if (!v.isBlank()) ref = em.getReference(bw.getPropertyType(rel), Long.valueOf(v));
                bw.setPropertyValue(rel, ref);
            } else {
                pv.add(n, v);
            }
        }
        binder.bind(pv);
        if (binder.getBindingResult().hasErrors()) {
            FieldError fe = binder.getBindingResult().getFieldError();
            return "Giá trị không hợp lệ ở trường: " + (fe != null ? fe.getField() : "");
        }
        return null;
    }

    protected static String safe(String u) {
        return (u != null && u.startsWith("/") && !u.startsWith("//")) ? u : null;
    }
}
