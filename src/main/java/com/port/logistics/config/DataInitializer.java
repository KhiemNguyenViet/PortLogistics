package com.port.logistics.config;

import com.port.logistics.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Nạp dữ liệu mẫu lần chạy đầu tiên (khi bảng roles còn trống). */
@Component
public class DataInitializer implements CommandLineRunner {

    @PersistenceContext private EntityManager em;
    private final PasswordEncoder encoder;

    public DataInitializer(PasswordEncoder encoder) { this.encoder = encoder; }

    private <T> T save(T e) { em.persist(e); return e; }

    @Override
    @Transactional
    public void run(String... args) {
        Long count = em.createQuery("select count(r) from Role r", Long.class).getSingleResult();
        if (count > 0) return;

        // ---------- Vai trò & người dùng ----------
        Role admin = role("ROLE_ADMIN", "Quản trị hệ thống");
        Role manager = role("ROLE_MANAGER", "Quản lý cảng");
        Role staff = role("ROLE_STAFF", "Nhân viên điều độ");
        Role gate = role("ROLE_GATE", "Nhân viên cổng");
        Role acc = role("ROLE_ACCOUNTANT", "Kế toán");
        user("admin", "admin123", "Quản trị viên", admin);
        user("manager", "manager123", "Trần Quản Lý", manager);
        user("staff", "staff123", "Nguyễn Văn An", staff);
        user("gate", "gate123", "Lê Cổng", gate);
        user("ketoan", "ketoan123", "Phạm Kế Toán", acc);

        // ---------- Đối tác ----------
        Customer msk = customer("MSK", "Maersk Line Vietnam", Customer.Type.SHIPPING_LINE, "0301234567", "TP.HCM");
        Customer evg = customer("EVG", "Evergreen Marine VN", Customer.Type.SHIPPING_LINE, "0302223334", "Hải Phòng");
        Customer abc = customer("ABC", "Công ty XNK ABC", Customer.Type.SHIPPER, "0109876543", "Hà Nội");
        Customer xyz = customer("XYZ", "Công ty TNHH XYZ", Customer.Type.CONSIGNEE, "0105558888", "Hải Phòng");
        Customer fwd = customer("FWD", "Gemadept Logistics", Customer.Type.FORWARDER, "0100112233", "Hà Nội");

        // ---------- Tàu, bến, chuyến ----------
        Vessel v1 = vessel("9321483", "MAERSK HANOI", "Singapore", msk, 8000);
        Vessel v2 = vessel("9456123", "EVER GOLDEN", "Panama", evg, 6500);
        Berth b1 = berth("B01", "Bến số 1", 300, 12.5);
        Berth b2 = berth("B02", "Bến số 2", 350, 14.0);
        voyage("MH2611E", v1, b1, LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(2), Voyage.Status.ARRIVED);
        Voyage vy2 = voyage("EG2612W", v2, b2, LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(5), Voyage.Status.SCHEDULED);
        Voyage vy1 = em.createQuery("select v from Voyage v where v.voyageNo = 'MH2611E'", Voyage.class).getSingleResult();

        // ---------- Bãi & ô bãi ----------
        Yard ya = yard("Y-A", "Bãi container A", Yard.Type.CONTAINER, 20);
        Yard yr = yard("Y-R", "Bãi lạnh", Yard.Type.COLD, 6);
        List<YardSlot> slotsA = new ArrayList<>();
        for (int bay = 1; bay <= 5; bay++) for (int row = 1; row <= 4; row++) slotsA.add(slot(ya, "A", bay, row));
        List<YardSlot> slotsR = new ArrayList<>();
        for (int bay = 1; bay <= 3; bay++) for (int row = 1; row <= 2; row++) slotsR.add(slot(yr, "R", bay, row));

        // ---------- Loại container / hàng / biểu phí / xe ----------
        ContainerType t20 = ctype("20GP", 20, "Container khô 20 feet", 2300, 28000);
        ContainerType t40 = ctype("40HC", 40, "Container cao 40 feet", 3900, 26500);
        ContainerType t20rf = ctype("20RF", 20, "Container lạnh 20 feet", 3000, 27000);
        CargoType general = cargo("Hàng tổng hợp", CargoType.Category.GENERAL);
        CargoType reefer = cargo("Thủy sản đông lạnh", CargoType.Category.REEFER);
        CargoType elec = cargo("Hàng điện tử", CargoType.Category.GENERAL);
        tariff("THC", "Phí xếp dỡ container (THC)", "CONT", 1200000, 0);
        tariff("STORAGE", "Phí lưu bãi", "DAY", 150000, 3);
        tariff("GATE", "Phí qua cổng", "CONT", 100000, 0);
        truck("29C-123.45", "Vận tải Bắc Nam", "Nguyễn Văn Tài", "0901000001");
        truck("15C-678.90", "Vận tải Hải Phòng", "Trần Văn Xế", "0901000002");
        truck("51D-246.80", "Vận tải Sài Gòn", "Lê Văn Lái", "0901000003");

        // ---------- Container ----------
        Container c1 = container("MSKU1234567", t20, msk, Container.Status.ON_VESSEL);
        Container c2 = container("MSKU7654321", t40, msk, Container.Status.ON_VESSEL);
        Container c3 = container("TCLU2345678", t20, evg, Container.Status.EXPECTED);
        Container c4 = container("TGHU8765432", t20rf, msk, Container.Status.EXPECTED);
        Container c5 = container("CMAU1111111", t40, evg, Container.Status.EXPECTED);
        Container c6 = container("OOLU2222222", t20, evg, Container.Status.EXPECTED);
        // 2 container đã nằm sẵn trong bãi (lưu bãi vài ngày để demo tính phí)
        putInYard(c5, slotsA.get(0), 6);
        putInYard(c6, slotsA.get(5), 2);
        Container c7 = container("HLXU3333333", t20, msk, Container.Status.EXPECTED);
        putInYard(c7, slotsA.get(10), 8);

        // ---------- Lô hàng ----------
        Shipment s1 = shipment("BL-MSK-0001", vy1, Shipment.Direction.IMPORT, abc, xyz, "Singapore", "Hải Phòng");
        item(s1, elec, c1, "Linh kiện điện tử", 500, "CTN", 8200);
        item(s1, general, c2, "Máy móc thiết bị", 40, "PKG", 18000);
        Shipment s2 = shipment("BL-EVG-0002", vy2, Shipment.Direction.IMPORT, abc, xyz, "Kaohsiung", "Hải Phòng");
        item(s2, general, c5, "Vải cuộn", 300, "ROLL", 14000);
        item(s2, general, c6, "Phụ kiện may mặc", 800, "CTN", 6000);
        Shipment s3 = shipment("BL-EXP-0003", vy2, Shipment.Direction.EXPORT, xyz, abc, "Hải Phòng", "Kaohsiung");
        s3.setStatus(Shipment.Status.REGISTERED);
        item(s3, reefer, c4, "Cá tra fillet đông lạnh", 1200, "CTN", 18000);
        item(s3, general, c3, "Gạo đóng bao", 600, "BAG", 24000);
        item(s3, general, c7, "Hàng thủ công mỹ nghệ", 200, "PKG", 5000);
        s2.setStatus(Shipment.Status.IN_YARD);
        s3.setStatus(Shipment.Status.IN_YARD);
    }

    // ================= helper =================
    private Role role(String n, String d) { Role r = new Role(); r.setName(n); r.setDescription(d); return save(r); }

    private void user(String u, String pw, String full, Role r) {
        User x = new User(); x.setUsername(u); x.setPasswordHash(encoder.encode(pw)); x.setFullName(full);
        x.setEmail(u + "@port.vn"); x.setRole(r); save(x);
    }

    private Customer customer(String code, String name, Customer.Type t, String tax, String addr) {
        Customer c = new Customer(); c.setCode(code); c.setName(name); c.setType(t); c.setTaxCode(tax); c.setAddress(addr); return save(c);
    }

    private Vessel vessel(String imo, String name, String flag, Customer line, int teu) {
        Vessel v = new Vessel(); v.setImoNumber(imo); v.setName(name); v.setFlag(flag); v.setShippingLine(line);
        v.setCapacityTeu(teu); v.setLengthM(new BigDecimal("300")); return save(v);
    }

    private Berth berth(String code, String name, double len, double draft) {
        Berth b = new Berth(); b.setCode(code); b.setName(name); b.setLengthM(BigDecimal.valueOf(len)); b.setMaxDraftM(BigDecimal.valueOf(draft)); return save(b);
    }

    private Voyage voyage(String no, Vessel v, Berth b, LocalDateTime eta, LocalDateTime etd, Voyage.Status st) {
        Voyage x = new Voyage(); x.setVoyageNo(no); x.setVessel(v); x.setBerth(b); x.setEta(eta); x.setEtd(etd); x.setStatus(st);
        if (st == Voyage.Status.ARRIVED) x.setAta(eta);
        return save(x);
    }

    private Yard yard(String code, String name, Yard.Type t, int cap) {
        Yard y = new Yard(); y.setCode(code); y.setName(name); y.setType(t); y.setCapacity(cap); return save(y);
    }

    private YardSlot slot(Yard y, String block, int bay, int row) {
        YardSlot s = new YardSlot(); s.setYard(y); s.setBlock(block); s.setBay(bay); s.setRowNo(row); s.setTier(1); return save(s);
    }

    private ContainerType ctype(String code, int size, String desc, int tare, int payload) {
        ContainerType t = new ContainerType(); t.setCode(code); t.setSizeFt(size); t.setDescription(desc); t.setTareKg(tare); t.setMaxPayloadKg(payload); return save(t);
    }

    private CargoType cargo(String name, CargoType.Category c) { CargoType t = new CargoType(); t.setName(name); t.setCategory(c); return save(t); }

    private void tariff(String code, String name, String unit, long price, int free) {
        ServiceTariff t = new ServiceTariff(); t.setCode(code); t.setName(name); t.setUnit(unit); t.setUnitPrice(BigDecimal.valueOf(price)); t.setFreeDays(free); save(t);
    }

    private void truck(String plate, String company, String driver, String phone) {
        Truck t = new Truck(); t.setPlateNo(plate); t.setCompany(company); t.setDriverName(driver); t.setDriverPhone(phone); save(t);
    }

    private Container container(String no, ContainerType t, Customer owner, Container.Status st) {
        Container c = new Container(); c.setContainerNo(no); c.setType(t); c.setOwner(owner); c.setStatus(st); return save(c);
    }

    private void putInYard(Container c, YardSlot s, int daysAgo) {
        s.setStatus(YardSlot.Status.OCCUPIED);
        c.setCurrentSlot(s); c.setStatus(Container.Status.IN_YARD); c.setGateInTime(LocalDateTime.now().minusDays(daysAgo));
        ContainerMovement m = new ContainerMovement();
        m.setContainer(c); m.setMoveType(ContainerMovement.MoveType.GATE_IN); m.setToSlot(s);
        m.setMovedAt(c.getGateInTime()); m.setPerformedBy("admin"); m.setNote("Dữ liệu mẫu");
        save(m);
    }

    private Shipment shipment(String bl, Voyage v, Shipment.Direction d, Customer shipper, Customer consignee, String from, String to) {
        Shipment s = new Shipment(); s.setBlNo(bl); s.setVoyage(v); s.setDirection(d); s.setShipper(shipper); s.setConsignee(consignee);
        s.setOriginPort(from); s.setDestPort(to); s.setCreatedBy("admin"); return save(s);
    }

    private void item(Shipment s, CargoType ct, Container c, String desc, int qty, String unit, double kg) {
        ShipmentItem i = new ShipmentItem(); i.setShipment(s); i.setCargoType(ct); i.setContainer(c); i.setDescription(desc);
        i.setQuantity(qty); i.setUnit(unit); i.setWeightKg(BigDecimal.valueOf(kg)); save(i);
    }
}
