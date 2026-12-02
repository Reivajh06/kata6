package reivajh06.kata6.ports;

import java.util.List;

public sealed interface NonRelationalSentence permits NonRelationalUpdate, NonRelationalQuery {

	<I, O> O operate(I input);

	List<?> params();
}
