import com.parking.util.DBUtil;
import java.sql.Connection;
import java.sql.SQLException;

public class DBTest {

    public static void main(String[] args) {

        try (Connection conn = DBUtil.getConnection()) {

            System.out.println("数据库连接成功！");
            System.out.println("当前数据库：" +
                    conn.getCatalog());

        } catch (SQLException e) {

            System.out.println("数据库连接失败！");
            e.printStackTrace();

        }
    }
}