package reivajh06.kata6.adapters.relational;

import java.util.List;

public sealed interface RelationalSentence permits RelationalUpdate, RelationalQuery {

	String content();

	List<?> params();
}
