package reivajh06.kata6.adapters.sqlite.queries;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface ResultMapper<R> {

	R map(ResultSet resultSet) throws SQLException;
}
