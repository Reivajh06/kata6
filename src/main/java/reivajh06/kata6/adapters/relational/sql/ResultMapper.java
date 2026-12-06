package reivajh06.kata6.adapters.relational.sql;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface ResultMapper<R> {

	R map(ResultSet resultSet) throws SQLException;
}
