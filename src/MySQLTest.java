import utils.DBUtil;
import java.sql.Connection;
import java.sql.SQLException;

public class MySQLTest {
    public static void main(String[] args) {
        try {
            Connection con = DBUtil.getConnection();
            System.out.println("Connection successful!");
            con.close();
        } catch (SQLException e) {
            System.out.println("Connection failed.");
            e.printStackTrace();
        }
    }
}
