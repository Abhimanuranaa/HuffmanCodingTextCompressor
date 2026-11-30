import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import exceptions.CompressionException;
import exceptions.InvalidTextException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * ENTRY POINT. Starts the web server (built into the JDK, so no extra libraries) which
 *  1. serves the HTML/CSS/JS files from the "frontend" folder, and
 *  2. answers the /api/... requests sent by script.js (like servlets would do).
 *
 * Each compress / decompress request is executed by a CompressionTask on its own worker Thread.
 */
public class Main {

    private static final int MAX_BODY = 20 * 1024 * 1024;
    private static Path frontendRoot;
    private static int workerCounter = 0;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        frontendRoot = findFrontend(args.length > 1 ? args[1] : null);

        StringDemo.run();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", Main::handleStatic);
        server.createContext("/api/health", ex -> sendJson(ex, 200, ok(Map.of("status", "running"))));
        server.createContext("/api/compress", Main::handleCompress);
        server.createContext("/api/decompress", Main::handleDecompress);
        server.createContext("/api/visualize", Main::handleVisualize);
        server.createContext("/api/history/clear", Main::handleClear);
        server.createContext("/api/history", ex -> sendJson(ex, 200, ok(historyMap())));
        server.createContext("/api/stats", ex -> sendJson(ex, 200, ok(CompressionHistory.getInstance().getStats())));
        server.setExecutor(Executors.newFixedThreadPool(8));   // several requests can be served at once
        server.start();

        System.out.println();
        System.out.println("  HUFFMAN CODING TEXT COMPRESSOR is running");
        System.out.println("  Open: http://localhost:" + port);
        System.out.println("  Frontend folder: " + frontendRoot.toAbsolutePath());
        System.out.println("  Press Ctrl+C to stop.");
    }

    // ------------------------------------------------------------------ API handlers

    private static void handleCompress(HttpExchange ex) throws IOException {
        if (!requirePost(ex)) return;
        try {
            String text = new String(readBody(ex), StandardCharsets.UTF_8);
            CompressionTask task = new CompressionTask(text, fileNameHeader(ex, "pasted-text.txt"));
            runInWorker(task);
            if (task.getError() != null) { sendError(ex, task.getError()); return; }
            sendJson(ex, 200, ok(task.getCompressionResult().toMap(true)));
        } catch (IOException | RuntimeException e) {
            sendError(ex, e);
        }
    }

    private static void handleDecompress(HttpExchange ex) throws IOException {
        if (!requirePost(ex)) return;
        try {
            CompressionTask task = new CompressionTask(readBody(ex), fileNameHeader(ex, "compressed.hctc"));
            runInWorker(task);
            if (task.getError() != null) { sendError(ex, task.getError()); return; }
            sendJson(ex, 200, ok(task.getDecompressionResult().toMap()));
        } catch (IOException | RuntimeException e) {
            sendError(ex, e);
        }
    }

    /** Tree visualizer: runs the algorithm but does NOT add anything to the history. */
    private static void handleVisualize(HttpExchange ex) throws IOException {
        if (!requirePost(ex)) return;
        try {
            String text = new String(readBody(ex), StandardCharsets.UTF_8);
            CompressionResult r = new TextCompressor().compress(text, "visualizer-input.txt");
            sendJson(ex, 200, ok(r.toMap(false)));
        } catch (InvalidTextException | IOException | RuntimeException e) {
            sendError(ex, e);
        }
    }

    private static void handleClear(HttpExchange ex) throws IOException {
        if (!requirePost(ex)) return;
        CompressionHistory.getInstance().clear();
        sendJson(ex, 200, ok(Map.of("cleared", true)));
    }

    private static Map<String, Object> historyMap() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (CompressionRecord r : CompressionHistory.getInstance().snapshotNewestFirst()) {
            rows.add(r.toMap());
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("records", rows);
        return m;
    }

    // ------------------------------------------------------------------ threading

    /**
     * Runs a task on a separate worker thread and waits for it.
     *  start()  -> moves the thread from NEW to RUNNABLE and calls task.run()
     *  join()   -> the request thread waits until the worker is TERMINATED
     *  interrupt() -> asks a too-slow worker to stop
     */
    private static void runInWorker(CompressionTask task) {
        Thread worker = new Thread(task, "HCTC-Worker-" + nextWorkerNumber());
        worker.setDaemon(true);                               // daemon: never blocks JVM shutdown
        worker.setPriority(Thread.NORM_PRIORITY + 1);          // slightly higher priority (a hint only)
        System.out.println("[" + worker.getName() + "] state before start: " + worker.getState());   // NEW
        worker.start();
        try {
            worker.join(30_000);                               // wait max 30 s
            if (worker.isAlive()) worker.interrupt();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + worker.getName() + "] state after join: " + worker.getState());      // TERMINATED
    }

    private static synchronized int nextWorkerNumber() { return ++workerCounter; }   // synchronized static method

    // ------------------------------------------------------------------ static files

    private static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = frontendRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(frontendRoot) || !Files.isRegularFile(file)) {
            byte[] msg = "404 - Page not found".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(404, msg.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(msg); }
            return;
        }
        byte[] data = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", mimeType(file.toString()));
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    private static String mimeType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css"))  return "text/css; charset=utf-8";
        if (name.endsWith(".js"))   return "application/javascript; charset=utf-8";
        if (name.endsWith(".svg"))  return "image/svg+xml";
        return "application/octet-stream";
    }

    private static Path findFrontend(String custom) {
        String[] candidates = {custom, "frontend", "../frontend", "../../frontend"};
        for (String c : candidates) {
            if (c != null && Files.isDirectory(Paths.get(c))) return Paths.get(c).toAbsolutePath().normalize();
        }
        throw new CompressionException("Could not find the 'frontend' folder. Run the server from the project root.");
    }

    // ------------------------------------------------------------------ helpers

    private static boolean requirePost(HttpExchange ex) throws IOException {
        if ("POST".equals(ex.getRequestMethod())) return true;
        sendJson(ex, 405, fail("Use POST for this endpoint.", "MethodNotAllowed"));
        return false;
    }

    private static byte[] readBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            byte[] data = in.readNBytes(MAX_BODY + 1);
            if (data.length > MAX_BODY) throw new CompressionException("Upload is too large (limit 20 MB).");
            return data;
        }
    }

    private static String fileNameHeader(HttpExchange ex, String fallback) {
        String raw = ex.getRequestHeaders().getFirst("X-File-Name");
        if (raw == null || raw.isBlank()) return fallback;
        return URLDecoder.decode(raw, StandardCharsets.UTF_8);
    }

    private static Map<String, Object> ok(Map<String, ?> data) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", true);
        m.putAll(data);
        return m;
    }

    private static Map<String, Object> fail(String message, String type) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", false);
        m.put("error", message);
        m.put("type", type);
        return m;
    }

    /** Chooses an HTTP status from the exception type (polymorphism + instanceof). */
    private static void sendError(HttpExchange ex, Exception e) throws IOException {
        int status = (e instanceof InvalidTextException) ? 400
                   : (e instanceof CompressionException) ? 422 : 500;
        sendJson(ex, status, fail(String.valueOf(e.getMessage()), e.getClass().getSimpleName()));
    }

    private static void sendJson(HttpExchange ex, int status, Map<String, Object> body) throws IOException {
        byte[] bytes = JsonUtil.toJson(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
