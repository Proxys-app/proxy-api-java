[![proxys.app: Proxy Móvel brasileiro dedicado](assets/banner.png)](https://proxys.app)

# API Proxy Java: Proxy Móvel brasileiro (proxys.app)

[English](README.en.md)

Exemplos em Java para usar o [Proxy Móvel brasileiro da proxys.app](https://proxys.app): conexão por HTTP e por SOCKS5, com nova tentativa durante a troca automática de IP, e chamadas da API para trocar o IP e consultar o estado da proxy.

Cada Proxy Móvel é dedicado (o IP não é dividido com outro cliente) e sai por IP de operadora móvel brasileira real.

## Planos

| Plano | Preço | Banda |
|---|---|---|
| Diário | R$ 24,99 | Ilimitada |
| Semanal | R$ 119,99 | Ilimitada |
| Mensal | R$ 349,99 | Ilimitada, com troca de IP sob demanda |
| Por GB | a partir de R$ 4,99 | Limitada ao total de GB contratado |

Pix ou cartão, liberação em minutos. Preços de dezembro de 2026; os atuais estão sempre em [proxys.app/planos](https://proxys.app/planos).

## Conectar pelo proxy

Troque `SEU_HOST`, `12345`, `SEU_USUARIO` e `SUA_SENHA` pelos dados de **Meu painel → Como usar**. Com o Proxy Móvel ativo, o painel mostra esses mesmos exemplos já preenchidos.

**HTTP** ([http/ProxyTest.java](http/ProxyTest.java))

```java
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
            Proxy.Type.HTTP,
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
```

**SOCKS5** ([socks5/ProxyTest.java](socks5/ProxyTest.java))

```java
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
```

Para rodar:

```sh
java ProxyTest.java   # Java 11+
```

## API: trocar o IP e consultar o estado

Não precisa de login: o token na URL é a credencial (trate como senha). Os tokens ficam em **Meu painel → APIs**.

| Ação | Endpoint | Limite |
|---|---|---|
| Trocar o IP | `GET /api/public/rotate/{token_de_rotacao}` | 1 por minuto por proxy |
| IP atual | `GET /api/public/current-ip/{token_de_api}` | 1 a cada 3 s |
| Estado da proxy | `GET /api/public/proxy-status/{token_de_api}` | 10 a cada 10 s |

[api/Api.java](api/Api.java):

```java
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
```

Respostas e erros detalhados: [proxys.app/integracao](https://proxys.app/integracao).

## Outros repositórios

- **Linguagens:** [Python](https://github.com/Proxys-app/proxy-api-python) · [Node.js](https://github.com/Proxys-app/proxy-api-node) · [PHP](https://github.com/Proxys-app/proxy-api-php) · [Go](https://github.com/Proxys-app/proxy-api-go) · [Java](https://github.com/Proxys-app/proxy-api-java) · [C#](https://github.com/Proxys-app/proxy-api-csharp) · [cURL](https://github.com/Proxys-app/proxy-api-curl)
- **Navegadores antidetect:** [AdsPower](https://github.com/Proxys-app/proxy-adspower) · [BitBrowser](https://github.com/Proxys-app/proxy-bitbrowser) · [DICloak](https://github.com/Proxys-app/proxy-dicloak) · [Dolphin Anty](https://github.com/Proxys-app/proxy-dolphin-anty) · [GeeLark](https://github.com/Proxys-app/proxy-geelark) · [GoLogin](https://github.com/Proxys-app/proxy-gologin) · [HideMyAcc](https://github.com/Proxys-app/proxy-hidemyacc) · [Incogniton](https://github.com/Proxys-app/proxy-incogniton) · [ixBrowser](https://github.com/Proxys-app/proxy-ixbrowser) · [Kameleo](https://github.com/Proxys-app/proxy-kameleo) · [Linken Sphere](https://github.com/Proxys-app/proxy-linken-sphere) · [MoreLogin](https://github.com/Proxys-app/proxy-morelogin) · [Multilogin](https://github.com/Proxys-app/proxy-multilogin) · [Octo Browser](https://github.com/Proxys-app/proxy-octo-browser) · [Undetectable](https://github.com/Proxys-app/proxy-undetectable) · [Vision Browser](https://github.com/Proxys-app/proxy-vision-browser) · [VMLogin](https://github.com/Proxys-app/proxy-vmlogin)
- **Todos os exemplos:** [api-examples](https://github.com/Proxys-app/api-examples)

## Suporte

[suporte@proxys.app](mailto:suporte@proxys.app) · [Telegram](https://t.me/proxysapp_suporte) · [proxys.app](https://proxys.app)

Licença MIT.
