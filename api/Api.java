import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Api {
    static final String BASE = "https://proxys.app/api/public";
    static final String API_TOKEN = "SEU_TOKEN_DE_API";        // Meu painel -> APIs
    static final String ROTATE_TOKEN = "SEU_TOKEN_DE_ROTACAO"; // Meu painel -> APIs

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        for (String path : new String[] {"/proxy-status/" + API_TOKEN, "/rotate/" + ROTATE_TOKEN, "/current-ip/" + API_TOKEN}) {
            HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + path)).build();
            System.out.println(client.send(req, HttpResponse.BodyHandlers.ofString()).body());
        }
    }
}
