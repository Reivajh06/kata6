package reivajh06.kata6.ports;

import reivajh06.kata6.adapters.sql.ResultMapper;

public non-sealed interface RelationalQuery extends RelationalSentence{

	<R> ResultMapper<R> mapper();
}
