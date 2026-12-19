package com.astral.asttweaks.feature.starprompt;

import com.astral.asttweaks.feature.updatechecker.GitHubApiClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.function.BooleanSupplier;

/**
 * GitHub の Device Flow でログインしてもらい、リポジトリにスターを付ける。
 * アクセストークンはこのクラスの呼び出しの間だけ使い、保存しない。
 */
final class GitHubStarClient {

    /**
     * Device Flow を有効にした GitHub App の Client ID（公開してよい値）。
     * 権限は Account permissions の Starring: Read and write と、必須の Metadata: Read-only だけ。
     * 空のあいだはログインせず、リポジトリのページを開くだけにする。
     */
    static final String CLIENT_ID = "";

    private static final String REPO = "ASTRAL-SMP/AST-Tweaks";
    private static final String DEVICE_CODE_URL = "https://github.com/login/device/code";
    private static final String ACCESS_TOKEN_URL = "https://github.com/login/oauth/access_token";
    private static final String STARRED_URL = "https://api.github.com/user/starred/" + REPO;

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    record DeviceCode(String deviceCode, String userCode, String verificationUri, int intervalSeconds, int expiresInSeconds) {}

    /** ユーザーが許可しなかった、コードの期限が切れた、またはキャンセルした */
    static final class AuthorizationAbortedException extends Exception {
        AuthorizationAbortedException(String reason) {
            super(reason);
        }
    }

    private GitHubStarClient() {}

    static boolean isConfigured() {
        return !CLIENT_ID.isEmpty();
    }

    static DeviceCode requestDeviceCode() throws IOException, InterruptedException {
        JsonObject json = postForm(DEVICE_CODE_URL, "client_id=" + encode(CLIENT_ID));
        if (!json.has("device_code")) {
            throw new IOException("GitHub did not return a device code: " + json);
        }
        return new DeviceCode(
                json.get("device_code").getAsString(),
                json.get("user_code").getAsString(),
                json.get("verification_uri").getAsString(),
                json.has("interval") ? json.get("interval").getAsInt() : 5,
                json.has("expires_in") ? json.get("expires_in").getAsInt() : 900);
    }

    /** ユーザーがブラウザで許可するまで待ち、アクセストークンを返す */
    static String pollAccessToken(DeviceCode code, BooleanSupplier cancelled)
            throws IOException, InterruptedException, AuthorizationAbortedException {
        long deadline = System.currentTimeMillis() + code.expiresInSeconds() * 1000L;
        int interval = Math.max(code.intervalSeconds(), 1);
        String body = "client_id=" + encode(CLIENT_ID)
                + "&device_code=" + encode(code.deviceCode())
                + "&grant_type=" + encode("urn:ietf:params:oauth:grant-type:device_code");
        while (System.currentTimeMillis() < deadline) {
            Thread.sleep(interval * 1000L);
            if (cancelled.getAsBoolean()) {
                throw new AuthorizationAbortedException("cancelled");
            }
            JsonObject json = postForm(ACCESS_TOKEN_URL, body);
            if (json.has("access_token")) {
                return json.get("access_token").getAsString();
            }
            String error = json.has("error") ? json.get("error").getAsString() : "unknown";
            switch (error) {
                case "authorization_pending" -> { }
                // GitHub に間隔を広げるよう言われたら、返ってきた間隔（無ければ +5 秒）に従う
                case "slow_down" -> interval = json.has("interval") ? json.get("interval").getAsInt() : interval + 5;
                case "expired_token", "access_denied" -> throw new AuthorizationAbortedException(error);
                default -> throw new IOException("GitHub returned " + error);
            }
        }
        throw new AuthorizationAbortedException("expired_token");
    }

    /** スター済みならそのまま、まだなら付ける。どちらも確認できなければ例外 */
    static void ensureStarred(String token) throws IOException, InterruptedException {
        int status = send(api(STARRED_URL, token).GET().build());
        if (status == 204) {
            return;
        }
        if (status != 404) {
            throw new IOException("GitHub API returned status " + status);
        }
        int putStatus = send(api(STARRED_URL, token)
                .header("Content-Length", "0")
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build());
        if (putStatus != 204) {
            throw new IOException("GitHub API returned status " + putStatus);
        }
    }

    private static HttpRequest.Builder api(String url, String token) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", GitHubApiClient.USER_AGENT)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("Authorization", "Bearer " + token)
                .timeout(Duration.ofSeconds(15));
    }

    private static int send(HttpRequest request) throws IOException, InterruptedException {
        return HTTP.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private static JsonObject postForm(String url, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", GitHubApiClient.USER_AGENT)
                .header("Accept", "application/json")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("GitHub returned status " + response.statusCode());
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
