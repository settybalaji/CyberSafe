import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Checker {
    record Rule(Pattern pattern, String reason) {}

    static Rule rule(String regex, String reason) {
        return new Rule(Pattern.compile(regex, Pattern.CASE_INSENSITIVE), reason);
    }

    static final List<Rule> RULES = List.of(
        rule("\\b(otp|pin|password|cvv)\\b", "Mentions a secret code"),
        rule("urgent|immediately|blocked|suspended|expire", "Creates pressure to act fast"),
        rule("lottery|prize|winner|reward|cashback", "Promises a prize or reward"),
        rule("https?://|www\\.|bit\\.ly", "Contains a link"),
        rule("kyc|registration fee|processing fee", "Asks for KYC or a fee")
    );

    static String check(String text) {
        List<String> found = new ArrayList<>();
        for (Rule r : RULES)
            if (r.pattern().matcher(text).find()) found.add("\"" + r.reason() + "\"");
        String risk = found.size() >= 3 ? "High" : found.isEmpty() ? "Low" : "Medium";
        return "{\"risk\":\"" + risk + "\",\"reasons\":[" + String.join(",", found) + "]}";
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        server.createContext("/check", ex -> {
            String text = new String(ex.getRequestBody().readNBytes(8000), StandardCharsets.UTF_8);
            byte[] out = check(text).getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(200, out.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(out); }
        });
        server.start();
        System.out.println("Checker running on port 8081");
    }
}
