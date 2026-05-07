package com.okestro.cephvibe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;

@Configuration
public class CephRestClientConfig {

    @Bean
    RestClient cephRestClient(CephProperties cephProperties) throws GeneralSecurityException {
        SimpleClientHttpRequestFactory simple = new SimpleClientHttpRequestFactory();
        simple.setConnectTimeout((int) Duration.ofSeconds(30).toMillis());

        if (cephProperties.insecureSsl()) {
            SSLContext sslContext = trustAllSslContext();
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        }

        /* 일부 Ceph Dashboard 는 GET 에도 Content-Length 를 요구한다 — Spring #32816 참고 */
        ClientHttpRequestFactory requestFactory = new BufferingClientHttpRequestFactory(simple);

        return RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(cephProperties.baseUrl())
                .build();
    }

    private static SSLContext trustAllSslContext() throws GeneralSecurityException {
        TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        };
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, trustAll, new SecureRandom());
        return ctx;
    }
}
