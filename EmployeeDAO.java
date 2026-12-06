import java.sql.*;
import java.util.*;

public class EmployeeDAO {

    private static final String URL =
        "jdbc:mysql://localhost:3306/employee_management";
    private static final String USER = "root";
    private static final String PASSWORD = "AMMU3333";

    private Connection connect() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ADD EMPLOYEE
    public boolean addEmployee(String name, String email,
            String phone, String department,
            String designation, double salary, String password) {

        String sql = "INSERT INTO employees "
            + "(name,email,phone,department,designation,salary,password) "
            + "VALUES (?,?,?,?,?,?,?)";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, department);
            ps.setString(5, designation);
            ps.setDouble(6, salary);
            ps.setString(7, password);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // VIEW EMPLOYEES
    public List<Map<String, Object>> viewEmployees() {

        List<Map<String, Object>> employees = new ArrayList<>();

        String sql = "SELECT emp_id,name,email,phone,department,"
                   + "designation,salary FROM employees";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> emp = new LinkedHashMap<>();

                emp.put("emp_id", rs.getInt("emp_id"));
                emp.put("name", rs.getString("name"));
                emp.put("email", rs.getString("email"));
                emp.put("phone", rs.getString("phone"));
                emp.put("department", rs.getString("department"));
                emp.put("designation", rs.getString("designation"));
                emp.put("salary", rs.getDouble("salary"));

                employees.add(emp);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return employees;
    }

    // UPDATE EMPLOYEE
    public boolean updateEmployee(int id, String name, String email,
            String phone, String department,
            String designation, double salary) {

        String sql = "UPDATE employees SET name=?,email=?,phone=?,"
            + "department=?,designation=?,salary=? WHERE emp_id=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, department);
            ps.setString(5, designation);
            ps.setDouble(6, salary);
            ps.setInt(7, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE EMPLOYEE
    public boolean deleteEmployee(int id) {

        String sql = "DELETE FROM employees WHERE emp_id=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}