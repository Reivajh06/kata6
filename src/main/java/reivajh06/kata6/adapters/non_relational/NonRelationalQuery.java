package reivajh06.kata6.adapters.non_relational;

import reivajh06.kata6.adapters.relational.sql.ResultMapper;

public non-sealed interface NonRelationalQuery extends NonRelationalSentence{

	<R> ResultMapper<R> mapper();
}
