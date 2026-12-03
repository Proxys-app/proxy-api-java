import java.io.IOException;
import java.io.InputStream;
import java.net.Authenticator;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ProxyTest {
    public static void main(String[] args) throws Exception {
        // Autenticação de proxy no Java é global, via Authenticator — não
        // dá pra passar usuário/senha direto no objeto Proxy.
        Authenticator.setDefault(new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("SEU_USUARIO", "SUA_SENHA".toCharArray());
            }
        });

        Proxy proxy = new Proxy(
            Proxy.Type.SOCKS,
            // createUnresolved: o endereco do PROXY nao e resolvido aqui;
            // e o destino tambem vai como hostname pro Proxy Movel resolver
            // (equivalente Java do socks5h — ver comentario de curlFlag).
            InetSocketAddress.createUnresolved("SEU_HOST", 12345)
        );

        String response = requestWithRetry(proxy, "https://api.ipify.org?format=json", 2);
        System.out.println(response);
    }

    // O IP do Proxy Móvel roda automaticamente a cada ~5 min (até 10s de
    // interrupção durante a troca) — uma nova tentativa evita erro só por
    // causa disso.
    static String requestWithRetry(Proxy proxy, String url, int tries) throws Exception {
        Exception lastError = null;
        for (int attempt = 0; attempt < tries; attempt++) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection(proxy);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                try (InputStream in = conn.getInputStream()) {
                    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
            } catch (IOException e) {
                lastError = e;
                if (attempt < tries - 1) Thread.sleep(2000);
            }
        }
        throw lastError;
    }
}
