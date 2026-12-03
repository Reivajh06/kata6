package reivajh06.kata6.ports;

import reivajh06.kata6.domain.model.GameObject;

import java.util.List;

public sealed interface NonRelationalSentence permits NonRelationalUpdate, NonRelationalQuery {

	List<GameObject> operate(List<GameObject> currentContent);

	List<?> params();
}
