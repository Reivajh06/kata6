package reivajh06.kata6.adapters.sqlite;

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

	public void addParam(String paramName, Object value) {
		params.put(paramName, value);
	}

	public Object getParam(String paramName) {
		return params.get(paramName);
	}
}
