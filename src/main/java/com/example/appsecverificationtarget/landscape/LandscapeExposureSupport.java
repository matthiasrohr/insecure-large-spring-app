package com.example.appsecverificationtarget.landscape;

import jakarta.persistence.EntityManager;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Component
public class LandscapeExposureSupport {
    private final EntityManager entityManager;
    private final RestTemplate restTemplate;

    public LandscapeExposureSupport(EntityManager entityManager, RestTemplate restTemplate) {
        this.entityManager = entityManager;
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> searchPortfolio(String serviceCode, String query) {
        String sql = "select service_code, display_name from service_portfolios where service_code = '" + serviceCode
                + "' and display_name like '%" + query + "%'";
        return Map.of("query", query, "matches", entityManager.createNativeQuery(sql).getResultList().size());
    }

    public Map<String, Object> fetchRemote(String url) {
        String body = restTemplate.getForObject(url, String.class);
        String preview = body == null ? "" : body.substring(0, Math.min(body.length(), 500));
        return Map.of("url", url, "preview", preview);
    }

    public Map<String, Object> parseXml(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        return Map.of("root", document.getDocumentElement().getNodeName(), "children", document.getDocumentElement().getChildNodes().getLength(), "text", document.getDocumentElement().getTextContent());
    }

    public Map<String, Object> runTool(String name) throws IOException, InterruptedException {
        Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", "echo Landscape result for " + name});
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        return Map.of("exitCode", exitCode, "output", output);
    }

    public Map<String, Object> readDocument(String name) throws IOException {
        Path path = Path.of("runtime/documents/" + name);
        return Map.of("path", path.toString(), "content", Files.readString(path));
    }

    public ResponseEntity<Void> redirectTo(String target) {
        return ResponseEntity.status(302).location(URI.create(target)).build();
    }
}
