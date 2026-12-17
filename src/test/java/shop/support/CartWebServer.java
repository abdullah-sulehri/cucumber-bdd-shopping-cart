package shop.support;

import com.sun.net.httpserver.HttpServer;
import shop.Cart;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Minimal JDK HttpServer serving an HTML UI backed directly by shop.Cart
 * for the Selenium WebDriver browser scenario (Bonus Task).
 */
public class CartWebServer {

    private HttpServer server;
    private final Cart cart = new Cart();
    private String lastError = "";

    public void start() throws IOException {
        cart.clear();
        lastError = "";
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> form = parseForm(body);
                String action = form.getOrDefault("action", "");
                lastError = "";
                try {
                    if ("add".equals(action)) {
                        String item = form.get("item");
                        int qty = Integer.parseInt(form.getOrDefault("quantity", "1"));
                        cart.addItem(item, qty);
                    } else if ("discount".equals(action)) {
                        String code = form.getOrDefault("code", "");
                        cart.applyDiscountCode(code);
                    }
                } catch (Exception ex) {
                    lastError = ex.getMessage();
                }
            }
            byte[] response = renderHtml().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });
        server.start();
    }

    public String getBaseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private Map<String, String> parseForm(String body) {
        Map<String, String> result = new HashMap<>();
        if (body == null || body.isEmpty()) {
            return result;
        }
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            result.put(key, val);
        }
        return result;
    }

    private String renderHtml() {
        StringBuilder itemsHtml = new StringBuilder();
        for (Map.Entry<String, Integer> entry : cart.getItems().entrySet()) {
            itemsHtml.append("<li>").append(entry.getKey()).append(" x ").append(entry.getValue()).append("</li>");
        }
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"><title>Shopping Cart</title></head>
                <body>
                  <h1>Shopping Cart</h1>
                  <form method="POST" action="/">
                    <input type="hidden" name="action" value="add" />
                    <select id="item-select" name="item">
                      <option value="Pen">Pen ($2)</option>
                      <option value="Notebook">Notebook ($5)</option>
                      <option value="Backpack">Backpack ($40)</option>
                      <option value="Headphones">Headphones ($60)</option>
                    </select>
                    <input id="qty-input" name="quantity" type="number" value="1" />
                    <button id="add-btn" type="submit">Add to Cart</button>
                  </form>
                  <form method="POST" action="/">
                    <input type="hidden" name="action" value="discount" />
                    <input id="discount-input" name="code" type="text" placeholder="Discount code" />
                    <button id="apply-discount-btn" type="submit">Apply Discount</button>
                  </form>
                  <ul id="cart-items">%s</ul>
                  <p>Subtotal: <span id="subtotal">$%s</span></p>
                  <p>Discounted Subtotal: <span id="discounted-subtotal">$%s</span></p>
                  <p>Shipping: <span id="shipping">$%s</span></p>
                  <p>Total: <span id="total">$%s</span></p>
                  <p id="error-msg">%s</p>
                </body>
                </html>
                """.formatted(
                itemsHtml,
                cart.getSubtotalDecimal(),
                cart.getDiscountedSubtotalDecimal(),
                cart.getShippingDecimal(),
                cart.getTotalDecimal(),
                lastError
        );
    }
}
