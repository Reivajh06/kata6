package reivajh06.kata6.adapters.relational;

import reivajh06.kata6.adapters.relational.sql.ResultMapper;

public non-sealed interface RelationalQuery extends RelationalSentence{

	<R> ResultMapper<R> mapper();
}
