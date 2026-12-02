package reivajh06.kata6.ports;

import reivajh06.kata6.adapters.sql.ResultMapper;

public non-sealed interface NonRelationalQuery extends NonRelationalSentence{

	<R> ResultMapper<R> mapper();
}
