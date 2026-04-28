package com.ems.config;

import com.ems.entity.*;
import com.ems.repository.MemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MemoryStore memoryStore;

    @Override
    public void run(String... args) {
        initializePermissions();
        initializeRoles();
        initializeDepartments();
        initializePositions();
        initializeEmployees();
        initializeAssets();
    }

    private void initializePermissions() {
        LocalDateTime now = LocalDateTime.now();

        Permission p1 = createPermission("system", "系统管理", "system", "", "menu", "/system", "setting", 1, now);
        Permission p11 = createPermission("department", "部门管理", "department", "system", "menu", "/system/department", "apartment", 1, now);
        Permission p12 = createPermission("position", "岗位管理", "position", "system", "menu", "/system/position", "user", 2, now);
        Permission p13 = createPermission("role", "角色管理", "role", "system", "menu", "/system/role", "lock", 3, now);
        Permission p14 = createPermission("permission", "权限管理", "permission", "system", "menu", "/system/permission", "safety", 4, now);

        Permission p2 = createPermission("employee", "员工管理", "employee", "", "menu", "/employee", "user", 2, now);
        Permission p21 = createPermission("employee_list", "员工列表", "employee:list", "employee", "menu", "/employee/list", "", 1, now);
        Permission p22 = createPermission("employee_entry", "入职管理", "employee:entry", "employee", "menu", "/employee/entry", "", 2, now);
        Permission p23 = createPermission("employee_transfer", "调岗管理", "employee:transfer", "employee", "menu", "/employee/transfer", "", 3, now);
        Permission p24 = createPermission("employee_resign", "离职管理", "employee:resign", "employee", "menu", "/employee/resign", "", 4, now);

        Permission p3 = createPermission("asset", "资产管理", "asset", "", "menu", "/asset", "inbox", 3, now);
        Permission p31 = createPermission("asset_list", "资产列表", "asset:list", "asset", "menu", "/asset/list", "", 1, now);
        Permission p32 = createPermission("asset_assign", "资产分配", "asset:assign", "asset", "menu", "/asset/assign", "", 2, now);
        Permission p33 = createPermission("asset_return", "资产归还", "asset:return", "asset", "menu", "/asset/return", "", 3, now);

        Permission p4 = createPermission("attendance", "考勤管理", "attendance", "", "menu", "/attendance", "calendar", 4, now);
        Permission p41 = createPermission("attendance_record", "考勤记录", "attendance:record", "attendance", "menu", "/attendance/record", "", 1, now);
        Permission p42 = createPermission("attendance_leave", "请假管理", "attendance:leave", "attendance", "menu", "/attendance/leave", "", 2, now);

        Permission p5 = createPermission("salary", "薪资管理", "salary", "", "menu", "/salary", "money", 5, now);
        Permission p51 = createPermission("salary_record", "薪资记录", "salary:record", "salary", "menu", "/salary/record", "", 1, now);
        Permission p52 = createPermission("salary_calculate", "薪资计算", "salary:calculate", "salary", "menu", "/salary/calculate", "", 2, now);

        Permission p6 = createPermission("audit", "审计日志", "audit", "", "menu", "/audit", "file-text", 6, now);

        memoryStore.getPermissions().put(p1.getId(), p1);
        memoryStore.getPermissions().put(p11.getId(), p11);
        memoryStore.getPermissions().put(p12.getId(), p12);
        memoryStore.getPermissions().put(p13.getId(), p13);
        memoryStore.getPermissions().put(p14.getId(), p14);
        memoryStore.getPermissions().put(p2.getId(), p2);
        memoryStore.getPermissions().put(p21.getId(), p21);
        memoryStore.getPermissions().put(p22.getId(), p22);
        memoryStore.getPermissions().put(p23.getId(), p23);
        memoryStore.getPermissions().put(p24.getId(), p24);
        memoryStore.getPermissions().put(p3.getId(), p3);
        memoryStore.getPermissions().put(p31.getId(), p31);
        memoryStore.getPermissions().put(p32.getId(), p32);
        memoryStore.getPermissions().put(p33.getId(), p33);
        memoryStore.getPermissions().put(p4.getId(), p4);
        memoryStore.getPermissions().put(p41.getId(), p41);
        memoryStore.getPermissions().put(p42.getId(), p42);
        memoryStore.getPermissions().put(p5.getId(), p5);
        memoryStore.getPermissions().put(p51.getId(), p51);
        memoryStore.getPermissions().put(p52.getId(), p52);
        memoryStore.getPermissions().put(p6.getId(), p6);
    }

    private Permission createPermission(String id, String name, String code, String parentId, 
                                        String type, String path, String icon, int sort, LocalDateTime now) {
        Permission p = new Permission();
        p.setId(id);
        p.setName(name);
        p.setCode(code);
        p.setParentId(parentId);
        p.setType(type);
        p.setPath(path);
        p.setIcon(icon);
        p.setSort(sort);
        p.setEnabled(true);
        p.setCreateTime(now);
        p.setUpdateTime(now);
        return p;
    }

    private void initializeRoles() {
        LocalDateTime now = LocalDateTime.now();

        Role adminRole = new Role();
        adminRole.setId("role_admin");
        adminRole.setName("系统管理员");
        adminRole.setCode("ADMIN");
        adminRole.setDescription("系统最高权限角色");
        adminRole.setLevel(1);
        adminRole.setPermissionIds(Arrays.asList(
            "system", "department", "position", "role", "permission",
            "employee", "employee_list", "employee_entry", "employee_transfer", "employee_resign",
            "asset", "asset_list", "asset_assign", "asset_return",
            "attendance", "attendance_record", "attendance_leave",
            "salary", "salary_record", "salary_calculate",
            "audit"
        ));
        adminRole.setEnabled(true);
        adminRole.setIsDefault(false);
        adminRole.setCreateTime(now);
        adminRole.setUpdateTime(now);

        Role hrRole = new Role();
        hrRole.setId("role_hr");
        hrRole.setName("人力资源");
        hrRole.setCode("HR");
        hrRole.setDescription("人力资源部门角色");
        hrRole.setLevel(2);
        hrRole.setPermissionIds(Arrays.asList(
            "employee", "employee_list", "employee_entry", "employee_transfer", "employee_resign",
            "attendance", "attendance_record", "attendance_leave",
            "salary", "salary_record"
        ));
        hrRole.setEnabled(true);
        hrRole.setIsDefault(false);
        hrRole.setCreateTime(now);
        hrRole.setUpdateTime(now);

        Role staffRole = new Role();
        staffRole.setId("role_staff");
        staffRole.setName("普通员工");
        staffRole.setCode("STAFF");
        staffRole.setDescription("普通员工基础角色");
        staffRole.setLevel(5);
        staffRole.setPermissionIds(Arrays.asList(
            "attendance_record", "attendance_leave"
        ));
        staffRole.setEnabled(true);
        staffRole.setIsDefault(true);
        staffRole.setCreateTime(now);
        staffRole.setUpdateTime(now);

        Role managerRole = new Role();
        managerRole.setId("role_manager");
        managerRole.setName("部门经理");
        managerRole.setCode("MANAGER");
        managerRole.setDescription("部门管理角色");
        managerRole.setLevel(3);
        managerRole.setPermissionIds(Arrays.asList(
            "employee", "employee_list",
            "attendance", "attendance_record", "attendance_leave"
        ));
        managerRole.setEnabled(true);
        managerRole.setIsDefault(false);
        managerRole.setCreateTime(now);
        managerRole.setUpdateTime(now);

        memoryStore.getRoles().put(adminRole.getId(), adminRole);
        memoryStore.getRoles().put(hrRole.getId(), hrRole);
        memoryStore.getRoles().put(staffRole.getId(), staffRole);
        memoryStore.getRoles().put(managerRole.getId(), managerRole);
    }

    private void initializeDepartments() {
        LocalDateTime now = LocalDateTime.now();

        Department dept0 = new Department();
        dept0.setId("dept_root");
        dept0.setName("总公司");
        dept0.setCode("ROOT");
        dept0.setParentId("");
        dept0.setSort(0);
        dept0.setEnabled(true);
        dept0.setCreateTime(now);
        dept0.setUpdateTime(now);

        Department dept1 = new Department();
        dept1.setId("dept_hr");
        dept1.setName("人力资源部");
        dept1.setCode("HR");
        dept1.setParentId("dept_root");
        dept1.setSort(1);
        dept1.setEnabled(true);
        dept1.setCreateTime(now);
        dept1.setUpdateTime(now);

        Department dept2 = new Department();
        dept2.setId("dept_tech");
        dept2.setName("技术部");
        dept2.setCode("TECH");
        dept2.setParentId("dept_root");
        dept2.setSort(2);
        dept2.setEnabled(true);
        dept2.setCreateTime(now);
        dept2.setUpdateTime(now);

        Department dept3 = new Department();
        dept3.setId("dept_finance");
        dept3.setName("财务部");
        dept3.setCode("FINANCE");
        dept3.setParentId("dept_root");
        dept3.setSort(3);
        dept3.setEnabled(true);
        dept3.setCreateTime(now);
        dept3.setUpdateTime(now);

        Department dept4 = new Department();
        dept4.setId("dept_admin");
        dept4.setName("行政部");
        dept4.setCode("ADMIN");
        dept4.setParentId("dept_root");
        dept4.setSort(4);
        dept4.setEnabled(true);
        dept4.setCreateTime(now);
        dept4.setUpdateTime(now);

        Department dept21 = new Department();
        dept21.setId("dept_dev");
        dept21.setName("开发组");
        dept21.setCode("DEV");
        dept21.setParentId("dept_tech");
        dept21.setSort(1);
        dept21.setEnabled(true);
        dept21.setCreateTime(now);
        dept21.setUpdateTime(now);

        Department dept22 = new Department();
        dept22.setId("dept_test");
        dept22.setName("测试组");
        dept22.setCode("TEST");
        dept22.setParentId("dept_tech");
        dept22.setSort(2);
        dept22.setEnabled(true);
        dept22.setCreateTime(now);
        dept22.setUpdateTime(now);

        memoryStore.getDepartments().put(dept0.getId(), dept0);
        memoryStore.getDepartments().put(dept1.getId(), dept1);
        memoryStore.getDepartments().put(dept2.getId(), dept2);
        memoryStore.getDepartments().put(dept3.getId(), dept3);
        memoryStore.getDepartments().put(dept4.getId(), dept4);
        memoryStore.getDepartments().put(dept21.getId(), dept21);
        memoryStore.getDepartments().put(dept22.getId(), dept22);
    }

    private void initializePositions() {
        LocalDateTime now = LocalDateTime.now();

        Position pos1 = new Position();
        pos1.setId("pos_hr_manager");
        pos1.setName("人力资源经理");
        pos1.setCode("HR_MANAGER");
        pos1.setDepartmentId("dept_hr");
        pos1.setLevel(3);
        pos1.setBaseSalaryMin(new BigDecimal("15000"));
        pos1.setBaseSalaryMax(new BigDecimal("25000"));
        pos1.setDefaultRoleId("role_manager");
        pos1.setEnabled(true);
        pos1.setCreateTime(now);
        pos1.setUpdateTime(now);

        Position pos2 = new Position();
        pos2.setId("pos_hr_staff");
        pos2.setName("人事专员");
        pos2.setCode("HR_STAFF");
        pos2.setDepartmentId("dept_hr");
        pos2.setLevel(5);
        pos2.setBaseSalaryMin(new BigDecimal("6000"));
        pos2.setBaseSalaryMax(new BigDecimal("10000"));
        pos2.setDefaultRoleId("role_staff");
        pos2.setEnabled(true);
        pos2.setCreateTime(now);
        pos2.setUpdateTime(now);

        Position pos3 = new Position();
        pos3.setId("pos_tech_manager");
        pos3.setName("技术总监");
        pos3.setCode("TECH_MANAGER");
        pos3.setDepartmentId("dept_tech");
        pos3.setLevel(2);
        pos3.setBaseSalaryMin(new BigDecimal("25000"));
        pos3.setBaseSalaryMax(new BigDecimal("40000"));
        pos3.setDefaultRoleId("role_manager");
        pos3.setEnabled(true);
        pos3.setCreateTime(now);
        pos3.setUpdateTime(now);

        Position pos4 = new Position();
        pos4.setId("pos_developer");
        pos4.setName("开发工程师");
        pos4.setCode("DEVELOPER");
        pos4.setDepartmentId("dept_dev");
        pos4.setLevel(4);
        pos4.setBaseSalaryMin(new BigDecimal("12000"));
        pos4.setBaseSalaryMax(new BigDecimal("20000"));
        pos4.setDefaultRoleId("role_staff");
        pos4.setEnabled(true);
        pos4.setCreateTime(now);
        pos4.setUpdateTime(now);

        Position pos5 = new Position();
        pos5.setId("pos_tester");
        pos5.setName("测试工程师");
        pos5.setCode("TESTER");
        pos5.setDepartmentId("dept_test");
        pos5.setLevel(4);
        pos5.setBaseSalaryMin(new BigDecimal("10000"));
        pos5.setBaseSalaryMax(new BigDecimal("18000"));
        pos5.setDefaultRoleId("role_staff");
        pos5.setEnabled(true);
        pos5.setCreateTime(now);
        pos5.setUpdateTime(now);

        Position pos6 = new Position();
        pos6.setId("pos_finance_manager");
        pos6.setName("财务经理");
        pos6.setCode("FINANCE_MANAGER");
        pos6.setDepartmentId("dept_finance");
        pos6.setLevel(3);
        pos6.setBaseSalaryMin(new BigDecimal("18000"));
        pos6.setBaseSalaryMax(new BigDecimal("28000"));
        pos6.setDefaultRoleId("role_manager");
        pos6.setEnabled(true);
        pos6.setCreateTime(now);
        pos6.setUpdateTime(now);

        Position pos7 = new Position();
        pos7.setId("pos_admin_manager");
        pos7.setName("行政经理");
        pos7.setCode("ADMIN_MANAGER");
        pos7.setDepartmentId("dept_admin");
        pos7.setLevel(3);
        pos7.setBaseSalaryMin(new BigDecimal("12000"));
        pos7.setBaseSalaryMax(new BigDecimal("18000"));
        pos7.setDefaultRoleId("role_manager");
        pos7.setEnabled(true);
        pos7.setCreateTime(now);
        pos7.setUpdateTime(now);

        memoryStore.getPositions().put(pos1.getId(), pos1);
        memoryStore.getPositions().put(pos2.getId(), pos2);
        memoryStore.getPositions().put(pos3.getId(), pos3);
        memoryStore.getPositions().put(pos4.getId(), pos4);
        memoryStore.getPositions().put(pos5.getId(), pos5);
        memoryStore.getPositions().put(pos6.getId(), pos6);
        memoryStore.getPositions().put(pos7.getId(), pos7);
    }

    private void initializeEmployees() {
        LocalDateTime now = LocalDateTime.now();

        Employee emp1 = new Employee();
        emp1.setId("emp_admin");
        emp1.setEmployeeNo("EMP000001");
        emp1.setName("系统管理员");
        emp1.setGender("男");
        emp1.setPhone("13800138000");
        emp1.setEmail("admin@company.com");
        emp1.setDepartmentId("dept_root");
        emp1.setRoleId("role_admin");
        emp1.setStatus(Employee.EmployeeStatus.FORMAL);
        emp1.setEntryDate(LocalDate.of(2020, 1, 1));
        emp1.setBaseSalary(new BigDecimal("30000"));
        emp1.setSocialSecurityBase(new BigDecimal("30000"));
        emp1.setHousingFundBase(new BigDecimal("30000"));
        emp1.setAccountEnabled(true);
        emp1.setCreateTime(now);
        emp1.setUpdateTime(now);

        Employee emp2 = new Employee();
        emp2.setId("emp_hr_1");
        emp2.setEmployeeNo("EMP000002");
        emp2.setName("张三");
        emp2.setGender("男");
        emp2.setPhone("13800138001");
        emp2.setEmail("zhangsan@company.com");
        emp2.setDepartmentId("dept_hr");
        emp2.setPositionId("pos_hr_manager");
        emp2.setRoleId("role_manager");
        emp2.setStatus(Employee.EmployeeStatus.FORMAL);
        emp2.setEntryDate(LocalDate.of(2021, 3, 15));
        emp2.setBaseSalary(new BigDecimal("20000"));
        emp2.setSocialSecurityBase(new BigDecimal("20000"));
        emp2.setHousingFundBase(new BigDecimal("20000"));
        emp2.setAccountEnabled(true);
        emp2.setCreateTime(now);
        emp2.setUpdateTime(now);

        Employee emp3 = new Employee();
        emp3.setId("emp_tech_1");
        emp3.setEmployeeNo("EMP000003");
        emp3.setName("李四");
        emp3.setGender("男");
        emp3.setPhone("13800138002");
        emp3.setEmail("lisi@company.com");
        emp3.setDepartmentId("dept_tech");
        emp3.setPositionId("pos_tech_manager");
        emp3.setRoleId("role_manager");
        emp3.setStatus(Employee.EmployeeStatus.FORMAL);
        emp3.setEntryDate(LocalDate.of(2021, 5, 20));
        emp3.setBaseSalary(new BigDecimal("35000"));
        emp3.setSocialSecurityBase(new BigDecimal("35000"));
        emp3.setHousingFundBase(new BigDecimal("35000"));
        emp3.setAccountEnabled(true);
        emp3.setCreateTime(now);
        emp3.setUpdateTime(now);

        Employee emp4 = new Employee();
        emp4.setId("emp_dev_1");
        emp4.setEmployeeNo("EMP000004");
        emp4.setName("王五");
        emp4.setGender("男");
        emp4.setPhone("13800138003");
        emp4.setEmail("wangwu@company.com");
        emp4.setDepartmentId("dept_dev");
        emp4.setPositionId("pos_developer");
        emp4.setSupervisorId("emp_tech_1");
        emp4.setRoleId("role_staff");
        emp4.setStatus(Employee.EmployeeStatus.FORMAL);
        emp4.setEntryDate(LocalDate.of(2022, 2, 10));
        emp4.setBaseSalary(new BigDecimal("15000"));
        emp4.setSocialSecurityBase(new BigDecimal("15000"));
        emp4.setHousingFundBase(new BigDecimal("15000"));
        emp4.setAccountEnabled(true);
        emp4.setCreateTime(now);
        emp4.setUpdateTime(now);

        Employee emp5 = new Employee();
        emp5.setId("emp_dev_2");
        emp5.setEmployeeNo("EMP000005");
        emp5.setName("赵六");
        emp5.setGender("男");
        emp5.setPhone("13800138004");
        emp5.setEmail("zhaoliu@company.com");
        emp5.setDepartmentId("dept_dev");
        emp5.setPositionId("pos_developer");
        emp5.setSupervisorId("emp_tech_1");
        emp5.setRoleId("role_staff");
        emp5.setStatus(Employee.EmployeeStatus.PROBATION);
        emp5.setEntryDate(LocalDate.of(2024, 1, 15));
        emp5.setProbationMonths(3);
        emp5.setProbationEndDate(LocalDate.of(2024, 4, 15));
        emp5.setBaseSalary(new BigDecimal("12000"));
        emp5.setProbationBaseSalary(new BigDecimal("9600"));
        emp5.setSocialSecurityBase(new BigDecimal("12000"));
        emp5.setHousingFundBase(new BigDecimal("12000"));
        emp5.setAccountEnabled(true);
        emp5.setCreateTime(now);
        emp5.setUpdateTime(now);

        memoryStore.getEmployees().put(emp1.getId(), emp1);
        memoryStore.getEmployees().put(emp2.getId(), emp2);
        memoryStore.getEmployees().put(emp3.getId(), emp3);
        memoryStore.getEmployees().put(emp4.getId(), emp4);
        memoryStore.getEmployees().put(emp5.getId(), emp5);
    }

    private void initializeAssets() {
        LocalDateTime now = LocalDateTime.now();

        Asset asset1 = new Asset();
        asset1.setId("asset_1");
        asset1.setAssetNo("AST000001");
        asset1.setName("联想笔记本电脑");
        asset1.setCategory("电脑");
        asset1.setBrand("联想");
        asset1.setModel("ThinkPad X1 Carbon");
        asset1.setValue(new BigDecimal("8999"));
        asset1.setPurchaseDate(LocalDate.of(2023, 6, 15));
        asset1.setSerialNumber("LEN20230615001");
        asset1.setStatus(Asset.AssetStatus.ASSIGNED);
        asset1.setEmployeeId("emp_dev_1");
        asset1.setAssignDate(LocalDate.of(2023, 7, 1));
        asset1.setCreateTime(now);
        asset1.setUpdateTime(now);

        Asset asset2 = new Asset();
        asset2.setId("asset_2");
        asset2.setAssetNo("AST000002");
        asset2.setName("戴尔显示器");
        asset2.setCategory("外设");
        asset2.setBrand("戴尔");
        asset2.setModel("U2723QE");
        asset2.setValue(new BigDecimal("3999"));
        asset2.setPurchaseDate(LocalDate.of(2023, 6, 20));
        asset2.setSerialNumber("DEL20230620001");
        asset2.setStatus(Asset.AssetStatus.ASSIGNED);
        asset2.setEmployeeId("emp_dev_1");
        asset2.setAssignDate(LocalDate.of(2023, 7, 1));
        asset2.setCreateTime(now);
        asset2.setUpdateTime(now);

        Asset asset3 = new Asset();
        asset3.setId("asset_3");
        asset3.setAssetNo("AST000003");
        asset3.setName("MacBook Pro");
        asset3.setCategory("电脑");
        asset3.setBrand("苹果");
        asset3.setModel("MacBook Pro 16");
        asset3.setValue(new BigDecimal("18999"));
        asset3.setPurchaseDate(LocalDate.of(2023, 8, 10));
        asset3.setSerialNumber("MAC20230810001");
        asset3.setStatus(Asset.AssetStatus.ASSIGNED);
        asset3.setEmployeeId("emp_tech_1");
        asset3.setAssignDate(LocalDate.of(2023, 8, 15));
        asset3.setCreateTime(now);
        asset3.setUpdateTime(now);

        Asset asset4 = new Asset();
        asset4.setId("asset_4");
        asset4.setAssetNo("AST000004");
        asset4.setName("办公椅");
        asset4.setCategory("家具");
        asset4.setBrand("赫曼米勒");
        asset4.setModel("Aeron");
        asset4.setValue(new BigDecimal("8500"));
        asset4.setPurchaseDate(LocalDate.of(2023, 5, 1));
        asset4.setStatus(Asset.AssetStatus.AVAILABLE);
        asset4.setCreateTime(now);
        asset4.setUpdateTime(now);

        Asset asset5 = new Asset();
        asset5.setId("asset_5");
        asset5.setAssetNo("AST000005");
        asset5.setName("华为MateBook");
        asset5.setCategory("电脑");
        asset5.setBrand("华为");
        asset5.setModel("MateBook X Pro");
        asset5.setValue(new BigDecimal("12999"));
        asset5.setPurchaseDate(LocalDate.of(2024, 1, 20));
        asset5.setSerialNumber("HUA20240120001");
        asset5.setStatus(Asset.AssetStatus.AVAILABLE);
        asset5.setCreateTime(now);
        asset5.setUpdateTime(now);

        memoryStore.getAssets().put(asset1.getId(), asset1);
        memoryStore.getAssets().put(asset2.getId(), asset2);
        memoryStore.getAssets().put(asset3.getId(), asset3);
        memoryStore.getAssets().put(asset4.getId(), asset4);
        memoryStore.getAssets().put(asset5.getId(), asset5);
    }
}
