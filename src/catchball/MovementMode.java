package catchball;

public enum MovementMode {
    RANDOM("\u0441\u043b\u0443\u0447\u0430\u0439\u043d\u0430\u044f"),
    WAVE("\u0432\u043e\u043b\u043d\u043e\u043e\u0431\u0440\u0430\u0437\u043d\u0430\u044f");

    private final String title;

    MovementMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
