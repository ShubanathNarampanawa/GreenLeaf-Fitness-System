package database;

/** The logged-in staff member and what that role is allowed to open. */
public final class AppUser {

    public static int staffId;
    public static String name = "";
    public static String position = "";

    private AppUser() { }

    public static void set(int id, String n, String pos) { staffId = id; name = n; position = pos; }

    private static boolean is(String role) { return role.equalsIgnoreCase(position == null ? "" : position.trim()); }

    public static boolean isAdmin() { return is("Admin"); }

    public static boolean isManager() { return isAdmin() || is("Manager"); }

    public static boolean isAccountant() { return is("Accountant"); }

    public static boolean isReceptionist() { return is("Receptionist"); }

    // ------------------------------------------------------------------ which screens each role may open
    //   Admin        : everything
    //   Manager      : everything except Staff Hub
    //   Accountant   : Dashboard + Payments (member payments and staff payroll)
    //   Receptionist : Dashboard, Members, Live Sessions, Trainers & Equipment (view only), member payments

    /** Members screen. */
    public static boolean canMembers() { return isManager() || isReceptionist(); }

    /** Live Sessions screen. */
    public static boolean canSessions() { return isManager() || isReceptionist(); }

    /** Trainers and Equipment screens (add / edit / delete only for canManageGym). */
    public static boolean canViewGym() { return isManager() || isReceptionist(); }

    /** Payments screen (member payments). */
    public static boolean canPayments() { return isManager() || isAccountant() || isReceptionist(); }

    /** Staff Hub (accounts & roles): admin only. */
    public static boolean canStaff() { return isAdmin(); }

    /** Staff Payroll tab: admin, manager, accountant. */
    public static boolean canPayroll() { return isManager() || isAccountant(); }

    /** Add / edit / delete trainers and equipment: admin / manager. */
    public static boolean canManageGym() { return isManager(); }

    /** Is this Dashboard key (home, members, trainers, sessions, equipment, payments, staff) open to the current role? */
    public static boolean canOpen(String key) {
        switch (key) {
            case "members":   return canMembers();
            case "sessions":  return canSessions();
            case "trainers":
            case "equipment": return canViewGym();
            case "payments":  return canPayments();
            case "staff":     return canStaff();
            default:          return true;
        }
    }
}
