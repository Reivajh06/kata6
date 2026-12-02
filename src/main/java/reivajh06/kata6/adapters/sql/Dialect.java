package reivajh06.kata6.adapters.sql;

public enum Dialect {

    SQLITE("jdbc:sqlite:");

    private final String tag;

    Dialect(String tag) {
        this.tag = tag;
    }

    public String tag() {
        return tag;
    }
}
