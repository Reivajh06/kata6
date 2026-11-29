package reivajh06.kata6.sqlite.queries;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface Query<R> {

	List<?> params();

	String body();

	R map(ResultSet resultPointer) throws SQLException;
}
