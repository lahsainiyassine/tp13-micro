package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.demo.repositories.CompteRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SoapServiceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private CompteRepository compteRepository;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void cleanDatabase() {
        compteRepository.deleteAll();
    }

    private String endpointUrl() {
        return "http://localhost:" + port + "/services/ws";
    }

    private HttpResponse<String> sendSoapRequest(String bodyXml) throws Exception {
        String envelope = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:ws="http://ws.demo.example.com/">
                   <soapenv:Header/>
                   <soapenv:Body>
                      %s
                   </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(bodyXml);

        HttpRequest request = HttpRequest.newBuilder(URI.create(endpointUrl()))
                .header("Content-Type", "text/xml;charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(envelope))
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String extractFirstTagValue(String xml, String tag) {
        Matcher matcher = Pattern.compile("<" + tag + ">([^<]+)</" + tag + ">").matcher(xml);
        assertTrue(matcher.find(), "Expected tag <" + tag + "> in XML: " + xml);
        return matcher.group(1);
    }

    @Test
    void wsdlIsPublishedAndExposesBanqueWSOperations() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpointUrl() + "?wsdl"))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        String wsdl = response.body();
        assertTrue(wsdl.contains("BanqueWS"));
        assertTrue(wsdl.contains("getComptes"));
        assertTrue(wsdl.contains("getCompteById"));
        assertTrue(wsdl.contains("createCompte"));
        assertTrue(wsdl.contains("deleteCompte"));
    }

    @Test
    void soapCrudLifecycleWorksEndToEnd() throws Exception {
        HttpResponse<String> createResp1 = sendSoapRequest("""
                <ws:createCompte>
                   <solde>4000</solde>
                   <type>COURANT</type>
                </ws:createCompte>
                """);
        assertEquals(200, createResp1.statusCode());
        assertTrue(createResp1.body().contains("<solde>4000.0</solde>"));
        assertTrue(createResp1.body().contains("<type>COURANT</type>"));
        String id1 = extractFirstTagValue(createResp1.body(), "id");

        HttpResponse<String> createResp2 = sendSoapRequest("""
                <ws:createCompte>
                   <solde>1500.5</solde>
                   <type>EPARGNE</type>
                </ws:createCompte>
                """);
        assertEquals(200, createResp2.statusCode());
        assertTrue(createResp2.body().contains("<type>EPARGNE</type>"));
        String id2 = extractFirstTagValue(createResp2.body(), "id");

        HttpResponse<String> listResp = sendSoapRequest("<ws:getComptes/>");
        assertEquals(200, listResp.statusCode());
        assertTrue(listResp.body().contains("<id>" + id1 + "</id>"));
        assertTrue(listResp.body().contains("<id>" + id2 + "</id>"));

        HttpResponse<String> byIdResp = sendSoapRequest("""
                <ws:getCompteById>
                   <id>%s</id>
                </ws:getCompteById>
                """.formatted(id1));
        assertEquals(200, byIdResp.statusCode());
        assertTrue(byIdResp.body().contains("<solde>4000.0</solde>"));
        assertTrue(byIdResp.body().contains("<type>COURANT</type>"));

        HttpResponse<String> deleteResp = sendSoapRequest("""
                <ws:deleteCompte>
                   <id>%s</id>
                </ws:deleteCompte>
                """.formatted(id1));
        assertEquals(200, deleteResp.statusCode());
        assertTrue(deleteResp.body().contains("<return>true</return>"));

        HttpResponse<String> deleteAgainResp = sendSoapRequest("""
                <ws:deleteCompte>
                   <id>%s</id>
                </ws:deleteCompte>
                """.formatted(id1));
        assertEquals(200, deleteAgainResp.statusCode());
        assertTrue(deleteAgainResp.body().contains("<return>false</return>"));
    }
}
