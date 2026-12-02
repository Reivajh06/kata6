package reivajh06.kata6.ports;

import reivajh06.kata6.adapters.ResultMapper;

public interface QuerySentence<R> extends Sentence {

	ResultMapper<R> mapper();
}
