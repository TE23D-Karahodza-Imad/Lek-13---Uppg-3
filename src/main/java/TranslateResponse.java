// Klassen TranslateResponse används för att ta emot svaret från servern.
// Variabelnamnet måste matcha JSON-svaret exakt för att Gson ska kunna tolka det.
public class TranslateResponse {
    // Variabelnamnet matchar JSON-fältet "translatedText" exakt
    private String translatedText;

    // Tom konstruktor krävs av Gson vid deserialisering
    public TranslateResponse() {}

    // Getter för att hämta den översatta texten
    public String getTranslatedText() {
        return translatedText;
    }
}
