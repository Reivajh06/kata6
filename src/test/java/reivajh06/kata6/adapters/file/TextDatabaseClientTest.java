package reivajh06.kata6.adapters.file;

class TextDatabaseClientTest extends FileDatabaseClientTest {

	@Override
	protected String delimiter() {
		return ":";
	}
}
