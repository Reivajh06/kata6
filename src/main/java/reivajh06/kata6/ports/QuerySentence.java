package reivajh06.kata6.ports;

import reivajh06.kata6.adapters.sqlite.ResultMapper;

public interface QuerySentence<R> extends Sentence {

	ResultMapper<R> mapper();
}
