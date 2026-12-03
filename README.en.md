[![proxys.app: dedicated Brazilian mobile proxy](assets/banner-en.png)](https://proxys.app/en)

# Java Proxy API: Brazilian mobile proxy (proxys.app)

[Português](README.md)

Java examples for the [proxys.app Brazilian mobile proxy](https://proxys.app/en): connect over HTTP and SOCKS5 with a retry during the automatic IP rotation, and call the API to rotate the IP and check the proxy status.

Each Mobile Proxy is dedicated (the IP is never shared with another customer) and exits through a real Brazilian mobile carrier IP.

## Plans

| Plan | Price | Bandwidth |
|---|---|---|
| Daily | $4.99 | Unlimited |
| Weekly | $23.99 | Unlimited |
| Monthly | $67.99 | Unlimited, with on-demand IP rotation |
| Pay-as-you-go | from $0.99 | Limited to the GB purchased |

Card or Pix, active within minutes. Prices as of December 2026; current prices at [proxys.app/en/plans](https://proxys.app/en/plans).

## Connect through the proxy

Replace `SEU_HOST`, `12345`, `SEU_USUARIO` (user) and `SUA_SENHA` (password) with the details under **Dashboard → How to use**. Once your Mobile Proxy is active, the dashboard shows these same examples already filled in.

**HTTP**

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
        // Proxy authentication in Java is global, via Authenticator — you
        // can't pass username/password directly on the Proxy object.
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

    // The Mobile Proxy's IP rotates automatically about every 5 min (up to
    // 10s of interruption during the switch) — a retry avoids an error
    // that's only caused by that.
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

**SOCKS5**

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
        // Proxy authentication in Java is global, via Authenticator — you
        // can't pass username/password directly on the Proxy object.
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

    // The Mobile Proxy's IP rotates automatically about every 5 min (up to
    // 10s of interruption during the switch) — a retry avoids an error
    // that's only caused by that.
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

The files in this repository have Portuguese comments; the code is the same.

```sh
java ProxyTest.java   # Java 11+
```

## API: rotate the IP and check status

No login: the token in the URL is the credential (treat it like a password). Tokens are under **Dashboard → APIs**.

| Action | Endpoint | Limit |
|---|---|---|
| Rotate IP | `GET /api/public/rotate/{rotation_token}` | 1 per minute per proxy |
| Current IP | `GET /api/public/current-ip/{api_token}` | 1 every 3 s |
| Proxy status | `GET /api/public/proxy-status/{api_token}` | 10 every 10 s |

See [api/Api.java](api/Api.java). Full responses and errors: [proxys.app/en/integration](https://proxys.app/en/integration).

## Other repositories

- **Languages:** [Python](https://github.com/Proxys-app/proxy-api-python) · [Node.js](https://github.com/Proxys-app/proxy-api-node) · [PHP](https://github.com/Proxys-app/proxy-api-php) · [Go](https://github.com/Proxys-app/proxy-api-go) · [Java](https://github.com/Proxys-app/proxy-api-java) · [C#](https://github.com/Proxys-app/proxy-api-csharp) · [cURL](https://github.com/Proxys-app/proxy-api-curl)
- **Antidetect browsers:** [AdsPower](https://github.com/Proxys-app/proxy-adspower) · [BitBrowser](https://github.com/Proxys-app/proxy-bitbrowser) · [DICloak](https://github.com/Proxys-app/proxy-dicloak) · [Dolphin Anty](https://github.com/Proxys-app/proxy-dolphin-anty) · [GeeLark](https://github.com/Proxys-app/proxy-geelark) · [GoLogin](https://github.com/Proxys-app/proxy-gologin) · [HideMyAcc](https://github.com/Proxys-app/proxy-hidemyacc) · [Incogniton](https://github.com/Proxys-app/proxy-incogniton) · [ixBrowser](https://github.com/Proxys-app/proxy-ixbrowser) · [Kameleo](https://github.com/Proxys-app/proxy-kameleo) · [Linken Sphere](https://github.com/Proxys-app/proxy-linken-sphere) · [MoreLogin](https://github.com/Proxys-app/proxy-morelogin) · [Multilogin](https://github.com/Proxys-app/proxy-multilogin) · [Octo Browser](https://github.com/Proxys-app/proxy-octo-browser) · [Undetectable](https://github.com/Proxys-app/proxy-undetectable) · [Vision Browser](https://github.com/Proxys-app/proxy-vision-browser) · [VMLogin](https://github.com/Proxys-app/proxy-vmlogin)
- **All examples:** [api-examples](https://github.com/Proxys-app/api-examples)

## Support

[suporte@proxys.app](mailto:suporte@proxys.app) · [Telegram](https://t.me/proxysapp_suporte) · [proxys.app](https://proxys.app/en)

MIT License.
