package reivajh06.kata6.adapters.sqlite.queries;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface SQLSentence<R> {

	List<?> params();

	String sentence();

	R map(ResultSet resultPointer) throws SQLException;
}
