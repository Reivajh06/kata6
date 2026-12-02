package reivajh06.kata6.ports;

import java.util.List;

public sealed interface RelationalSentence permits RelationalUpdate, RelationalQuery {

	String content();

	List<?> params();
}
