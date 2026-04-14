import java.util.List;

// Klassen Language representerar ett språk som servern kan översätta.
// JSON-svar från /languages: {"code": "sv", "name": "Swedish", "targets": ["en", "fi", ...]}
public class Language {
    private String code;        // Språkkoden, t.ex. "sv" för svenska
    private String name;        // Språkets namn på engelska, t.ex. "Swedish"
    private List<String> targets; // Lista av språk som detta språk kan översättas till

    // Tom konstruktor för Gson
    public Language() {}

    // Getters
    public String getCode() { return code; }
    public String getName() { return name; }
    public List<String> getTargets() { return targets; }

    @Override
    public String toString() {
        return code + " - " + name + " (kan översättas till: " + targets + ")";
    }
}
