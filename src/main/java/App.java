import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Uppgift lek 13 uppg 3: Översättning
// Kommunicerar med LibreTranslate-servern på skolan för att översätta texter.
// Bygger vidare på uppg 1 och övning 2 (REST API med Unirest + Gson).

public class App {

    // Serverns basadress och endpoint för översättning
    static final String API_URL = "http://10.151.168.5:5000/translate";
    static final String LANGUAGES_URL = "http://10.151.168.5:5000/languages";

    public static void main(String[] args) {
        Gson gson = new Gson();
        Scanner sc = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println("   ÖVERSÄTTNINGSPROGRAM");
        System.out.println("   LibreTranslate API");
        System.out.println("=================================");

        boolean kör = true;

        // Huvudmeny - loopen fortsätter tills användaren väljer att avsluta
        while (kör) {
            System.out.println("\nVad vill du göra?");
            System.out.println("1. Översätt text");
            System.out.println("2. Visa tillgängliga språk");
            System.out.println("3. Avsluta");
            System.out.print("Val: ");

            String val = sc.nextLine().trim();

            switch (val) {
                case "1":
                    // Hanterar textöversättning
                    översättText(gson, sc);
                    break;
                case "2":
                    // Visar lista av tillgängliga språk från servern
                    visaSpråk(gson);
                    break;
                case "3":
                    kör = false;
                    System.out.println("Avslutar programmet. Hej då!");
                    break;
                default:
                    System.out.println("Ogiltigt val. Försök igen.");
            }
        }

        // Stäng ned Unirest-klienten när programmet avslutas
        Unirest.shutDown();
        sc.close();
    }

    // Metod: frågar användaren om text och språkval, sedan anropar API:et
    private static void översättText(Gson gson, Scanner sc) {
        System.out.println("\n--- ÖVERSÄTT TEXT ---");

        // Hämta texten som ska översättas
        System.out.print("Skriv in texten som ska översättas: ");
        String text = sc.nextLine().trim();

        if (text.isEmpty()) {
            System.out.println("Texten kan inte vara tom.");
            return;
        }

        // Välj källspråk
        System.out.print("Från vilket språk? (t.ex. 'en' för engelska, 'sv' för svenska): ");
        String frånSpråk = sc.nextLine().trim().toLowerCase();

        // Välj målspråk
        System.out.print("Till vilket språk? (t.ex. 'sv' för svenska, 'en' för engelska): ");
        String tillSpråk = sc.nextLine().trim().toLowerCase();

        // Skapa ett TranslateRequest-objekt med informationen
        TranslateRequest förfrågan = new TranslateRequest(text, frånSpråk, tillSpråk);

        // Gör om Java-objektet till JSON-text med Gson
        String jsonBody = gson.toJson(förfrågan);

        System.out.println("Översätter... vänta lite...");

        try {
            // Skicka HTTP POST-anrop till servern med JSON i kroppen
            HttpResponse<String> svar = Unirest.post(API_URL)
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .asString();

            // Kontrollera statuskoden från servern
            int status = svar.getStatus();

            if (status == 200 || status == 201) {
                // Fånga upp JSON-svaret och tolka det till ett TranslateResponse-objekt
                TranslateResponse översättning = gson.fromJson(svar.getBody(), TranslateResponse.class);

                // Skriv ut det färdiga resultatet
                System.out.println("\nOriginal (" + frånSpråk + "): " + text);
                System.out.println("Översatt (" + tillSpråk + "): " + översättning.getTranslatedText());

            } else {
                // Något gick fel med förfrågan
                System.out.println("Något gick fel! Servern svarade med status: " + status);
                System.out.println("Felmeddelande: " + svar.getBody());
            }

        } catch (Exception e) {
            // Nätverksfel - servern kan inte nås
            System.out.println("Kunde inte nå översättningsservern. Är den igång på 10.151.168.5?");
            System.out.println("Fel: " + e.getMessage());
        }
    }

    // Metod: hämtar och skriver ut alla tillgängliga språk från servern
    private static void visaSpråk(Gson gson) {
        System.out.println("\n--- TILLGÄNGLIGA SPRÅK ---");
        System.out.println("Hämtar språklista från servern...");

        try {
            // Hämta listan av språk med HTTP GET-anrop
            HttpResponse<String> svar = Unirest.get(LANGUAGES_URL).asString();

            if (svar.getStatus() == 200) {
                // Tolka JSON-arrayen till en lista av Language-objekt
                Type listTyp = TypeToken.getParameterized(ArrayList.class, Language.class).getType();
                List<Language> språk = gson.fromJson(svar.getBody(), listTyp);

                System.out.printf("%-8s %-20s %s%n", "KOD", "NAMN", "KAN ÖVERSÄTTAS TILL");
                System.out.println("-".repeat(60));

                // Skriv ut varje språk med kod, namn och möjliga målspråk
                for (Language l : språk) {
                    System.out.printf("%-8s %-20s %s%n",
                        l.getCode(),
                        l.getName(),
                        l.getTargets() != null ? l.getTargets().toString() : "inga");
                }

                System.out.println("\nAntal tillgängliga språk: " + språk.size());

            } else {
                System.out.println("Kunde inte hämta språklistan. Status: " + svar.getStatus());
            }

        } catch (Exception e) {
            System.out.println("Kunde inte nå servern: " + e.getMessage());
        }
    }
}
