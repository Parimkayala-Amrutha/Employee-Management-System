import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminLogin {

    public static boolean checkLogin(String username, String password) {

        String url = "jdbc:mysql://localhost:3306/employee_management";
        String dbUser = "root";
        String dbPassword = "AMMU3333";

        String sql = "SELECT * FROM admins WHERE username=? AND password=?";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                url, dbUser, dbPassword
            );

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            boolean valid = rs.next();

            rs.close();
            ps.close();
            con.close();

            return valid;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}