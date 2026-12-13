package lk.ijse.vidanage_transport.util;

public final class SessionContext {

    private static int userId = 1;
    private static String username = "admin";
    private static String fullName = "Owner";
    private static String role = "OWNER";

    private SessionContext() {
    }

    public static void setSession(int id, String user, String name, String userRole) {
        userId = id;
        username = user;
        fullName = name;
        role = userRole == null ? "EMPLOYEE" : userRole.toUpperCase();
    }

    public static void clear() {
        userId = 0;
        username = "";
        fullName = "";
        role = "EMPLOYEE";
    }

    public static int getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static String getFullName() {
        return fullName;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isOwner() {
        return "OWNER".equalsIgnoreCase(role);
    }
}
