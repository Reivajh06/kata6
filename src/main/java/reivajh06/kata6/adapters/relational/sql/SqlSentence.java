package reivajh06.kata6.adapters.relational.sql;

import java.util.HashMap;
import java.util.Map;

public abstract class SqlSentence<R> {

	private final ResultMapper<R> resultMapper;
	protected final Map<String, Object> params;

	public SqlSentence(ResultMapper<R> resultMapper) {
		this.params = new HashMap<>();
		this.resultMapper = resultMapper;
	}

	public SqlSentence() {
		this(null);
	}

	public SqlSentence<R> addParam(String paramName, Object value) {
		params.put(paramName, value);
		return this;
	}

	public Object getParam(String paramName) {
		return params.get(paramName);
	}
}
