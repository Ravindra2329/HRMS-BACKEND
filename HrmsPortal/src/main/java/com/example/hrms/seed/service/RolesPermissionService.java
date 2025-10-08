package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.perm.PermissionDto;
import com.example.hrms.seed.model.Role;
import com.example.hrms.seed.model.RolePermission;
import com.example.hrms.seed.repository.RolePermissionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolesPermissionService {

    private final RolePermissionRepository repo;

    // Keep in sync with UI
    public static final List<String> MODULES = List.of(
            "Employee Management","Recruitment","Attendance","Leave","Payroll","Performance",
            "Training","Expenses","Announcements","Policies","Documents","Assets","Compliance",
            "Rewards","Org Chart","Surveys","Helpdesk"
    );

    /** canonical (lower -> UI-canonical) map to avoid case/spacing dupes */
    private static final Map<String, String> CANONICAL_MODULES = MODULES.stream()
            .collect(Collectors.toMap(m -> m.toLowerCase(Locale.ROOT), m -> m));

    private static String canonicalModule(String name) {
        String raw = Objects.requireNonNullElse(name, "").trim();
        String lower = raw.toLowerCase(Locale.ROOT);
        return CANONICAL_MODULES.getOrDefault(lower, raw);
    }

    // ---------------- public API ----------------

    @Transactional(readOnly = true)
    public Map<String, Map<String, PermissionDto>> getAll() {
        Map<String, Map<String, PermissionDto>> out = new LinkedHashMap<>();
        for (Role r : rolesInUiOrder()) out.put(toRoleKey(r), getForRoleInternal(r));
        return out;
    }

    @Transactional(readOnly = true)
    public Map<String, PermissionDto> getForRole(String roleStr) {
        Role role = parseRoleLenient(roleStr);
        return getForRoleInternal(role);
    }

    @Transactional
    public Map<String, PermissionDto> saveForRole(String roleStr, Map<String, PermissionDto> matrix) {
        Role role = parseRoleLenient(roleStr);

        // replace-all semantics (UI sends full matrix)
        repo.deleteByRole(role);
        repo.flush(); // IMPORTANT: ensure deletes are committed before inserts to prevent unique collisions

        // union of known modules + any extra from client (case-insensitive)
        Set<String> modules = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        modules.addAll(MODULES);
        if (matrix != null) modules.addAll(matrix.keySet());

        List<RolePermission> toSave = new ArrayList<>();
        for (String mod : modules) {
            String canon = canonicalModule(mod);
            PermissionDto dto = safe(dtoOrDefault(matrix, mod));

            RolePermission rp = new RolePermission();
            rp.setRole(role);
            rp.setModuleName(canon);                 // <- store canonical name
            rp.setCanView(dto.isView());
            rp.setCanCreate(dto.isCreate());
            rp.setCanEdit(dto.isEdit());
            rp.setCanRemove(dto.isRemove());
            toSave.add(rp);
        }
        repo.saveAll(toSave);
        return getForRoleInternal(role);
    }

    @Transactional
    public Map<String, Map<String, PermissionDto>> resetAllToDefaults() {
        repo.deleteAll();
        repo.flush();
        seedDefaults();
        return getAll();
    }

    // ---------------- init / defaults ----------------

    @PostConstruct
    @Transactional
    public void initIfEmpty() {
        if (repo.count() == 0) seedDefaults();
    }

    private void seedDefaults() {
        Map<Role, Map<String, PermissionDto>> defaults = defaultsMatrix();
        List<RolePermission> rows = new ArrayList<>();
        for (var e : defaults.entrySet()) {
            Role role = e.getKey();
            var perRole = e.getValue();
            for (String mod : unionModules(perRole.keySet())) {
                String canon = canonicalModule(mod);
                PermissionDto dto = safe(perRole.get(mod));
                RolePermission rp = new RolePermission();
                rp.setRole(role);
                rp.setModuleName(canon);             // <- canonical here too
                rp.setCanView(dto.isView());
                rp.setCanCreate(dto.isCreate());
                rp.setCanEdit(dto.isEdit());
                rp.setCanRemove(dto.isRemove());
                rows.add(rp);
            }
        }
        repo.saveAll(rows);
    }

    private Map<Role, Map<String, PermissionDto>> defaultsMatrix() {
        Map<String, PermissionDto> all = full(true,true,true,true);
        Map<String, PermissionDto> base = full(true,false,false,false);

        Map<String, PermissionDto> hr = copy(base);
        grant(hr, List.of("Employee Management","Recruitment","Attendance","Leave","Payroll","Performance",
                        "Training","Expenses","Announcements","Policies","Documents","Org Chart","Surveys"),
                true,true,true,true);

        Map<String, PermissionDto> manager = copy(base);
        grant(manager, List.of("Employee Management","Recruitment","Attendance","Leave","Performance",
                        "Training","Expenses","Announcements","Policies","Documents","Org Chart"),
                true,true,true,false);

        Map<String, PermissionDto> employee = copy(base);
        grant(employee, List.of("Attendance","Leave","Announcements","Policies","Documents","Org Chart","Rewards","Surveys","Helpdesk"),
                true,true,false,false);

        Map<Role, Map<String, PermissionDto>> map = new LinkedHashMap<>();
        // your enum constants are lower-case
        map.put(Role.admin, all);
        map.put(Role.hr, hr);
        map.put(Role.manager, manager);
        map.put(Role.employee, employee);
        return map;
    }

    // ---------------- helpers ----------------

    private Map<String, PermissionDto> getForRoleInternal(Role role) {
        List<RolePermission> rows = repo.findByRole(role);
        Map<String, PermissionDto> current = rows.stream().collect(Collectors.toMap(
                RolePermission::getModuleName,
                rp -> new PermissionDto(rp.isCanView(), rp.isCanCreate(), rp.isCanEdit(), rp.isCanRemove()),
                (a,b) -> a,
                () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER)
        ));
        // ensure all modules exist (at least view=true baseline)
        for (String m : MODULES) current.putIfAbsent(m, new PermissionDto(true,false,false,false));
        return current;
    }

    private static PermissionDto dtoOrDefault(Map<String, PermissionDto> matrix, String mod) {
        if (matrix == null) return new PermissionDto(true,false,false,false);
        return matrix.getOrDefault(mod, new PermissionDto(true,false,false,false));
    }

    /** if any of create/edit/remove is true, view must be true */
    private static PermissionDto safe(PermissionDto in) {
        PermissionDto d = (in == null) ? new PermissionDto(true,false,false,false) : in;
        boolean anyWrite = d.isCreate() || d.isEdit() || d.isRemove();
        if (anyWrite) d.setView(true);
        return d;
    }

    private static Set<String> unionModules(Collection<String> extra) {
        Set<String> s = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        s.addAll(MODULES);
        if (extra != null) s.addAll(extra);
        return s;
    }

    private static Map<String, PermissionDto> full(boolean v, boolean c, boolean e, boolean r) {
        Map<String, PermissionDto> m = new LinkedHashMap<>();
        for (String mod : MODULES) m.put(mod, new PermissionDto(v,c,e,r));
        return m;
    }
    private static Map<String, PermissionDto> copy(Map<String, PermissionDto> src) {
        Map<String, PermissionDto> m = new LinkedHashMap<>();
        for (var e : src.entrySet()) {
            PermissionDto d = e.getValue();
            m.put(e.getKey(), new PermissionDto(d.isView(), d.isCreate(), d.isEdit(), d.isRemove()));
        }
        return m;
    }
    private static void grant(Map<String, PermissionDto> base, List<String> mods,
                              boolean v, boolean c, boolean e, boolean r) {
        for (String mod : mods) base.put(mod, new PermissionDto(v,c,e,r));
    }

    private static List<Role> rolesInUiOrder() { return List.of(Role.admin, Role.hr, Role.manager, Role.employee); }
    private static String toRoleKey(Role r) { return r.name().toLowerCase(Locale.ROOT); }

    /** Lenient parser for your lowercase enum constants */
    private Role parseRoleLenient(String input) {
        String raw = Objects.requireNonNullElse(input, "").trim();
        if (raw.isEmpty()) throw new IllegalArgumentException("Role is required");

        String norm = raw.replace('-', '_').toLowerCase(Locale.ROOT);
        for (Role r : Role.values()) if (r.name().equalsIgnoreCase(norm)) return r;

        if (equalsAny(norm, "administrator","admin")) return findOrThrowCi("admin");
        if (equalsAny(norm, "human_resources","hr"))  return findOrThrowCi("hr");
        if (equalsAny(norm, "manager","mgr"))         return findOrThrowCi("manager");
        if (equalsAny(norm, "employee","user","staff","emp")) return findOrThrowCi("employee");

        throw new IllegalArgumentException("Unknown role: " + raw + " (allowed: " + allowedRoles() + ")");
    }
    private boolean equalsAny(String v, String... opts) { for (String o: opts) if (v.equalsIgnoreCase(o)) return true; return false; }
    private Role findOrThrowCi(String name) {
        for (Role r : Role.values()) if (r.name().equalsIgnoreCase(name)) return r;
        throw new IllegalArgumentException("Role not supported by server: " + name +
                " (available: " + allowedRoles() + ")");
    }
    private String allowedRoles() {
        return Arrays.stream(Role.values())
                .map(x -> x.name().toLowerCase(Locale.ROOT))
                .sorted().collect(Collectors.joining(", "));
    }
}
