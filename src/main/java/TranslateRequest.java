// Klassen TranslateRequest används för att skicka en HTTP POST-förfrågan
// till LibreTranslate-servern med JSON-data om det som ska översättas.
public class TranslateRequest {
    private String q;               // Texten som ska översättas
    private String source;          // Från vilket språk (t.ex. "en" för engelska)
    private String target;          // Till vilket språk (t.ex. "sv" för svenska)
    private String format = "text"; // Format på texten (text, html, file etc)

    // Konstruktor för att enkelt skapa en förfrågan
    public TranslateRequest(String q, String source, String target) {
        this.q = q;
        this.source = source;
        this.target = target;
    }

    // Getters om man behöver läsa värdena
    public String getQ() { return q; }
    public String getSource() { return source; }
    public String getTarget() { return target; }
    public String getFormat() { return format; }
}
