# TP 13 : Web Service SOAP avec JAX-WS et Spring Boot

Service web SOAP **BanqueWS** construit avec **Spring Boot 3.2.5**, **Apache CXF 4.0.2**, **Spring Data JPA**, **H2 Database** et **Lombok**.

## Structure du projet

```text
demo/
├── pom.xml
├── docs/screenshots/
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── DemoApplication.java             # Point d'entrée Spring Boot
    │   │   ├── config/CxfConfig.java            # Publication EndpointImpl (/services/ws)
    │   │   ├── entities/
    │   │   │   ├── Compte.java                  # Entité JPA + annotations JAXB
    │   │   │   └── TypeCompte.java              # Enum COURANT / EPARGNE
    │   │   ├── repositories/CompteRepository.java
    │   │   └── ws/CompteSoapService.java        # Service SOAP (@WebService BanqueWS)
    │   └── resources/application.properties     # Port 8082 + H2 + console /h2-console
    └── test/java/com/example/demo/
        ├── DemoApplicationTests.java            # Chargement du contexte Spring
        └── SoapServiceTest.java                 # Tests SOAP CRUD end-to-end
```

## Exécution rapide (Windows CMD / PowerShell)

### 1. Lancer les tests
```cmd
.\mvnw.cmd test
```

### 2. Démarrer l'application Spring Boot (port `8082`)
```cmd
.\mvnw.cmd spring-boot:run
```
- **WSDL** : `http://localhost:8082/services/ws?wsdl`
- **Console H2** : `http://localhost:8082/h2-console` (`JDBC URL`: `jdbc:h2:mem:testdb`, `User Name`: `sa`, mot de passe vide)

---

## Captures d'écran d'exécution

### 1. Tests d'intégration et démarrage Spring Boot (`port 8082`)
![Tests et démarrage Spring Boot TP 13](docs/screenshots/01-tests-spring-boot.png)

### 2. Contrat WSDL exposé (`http://localhost:8082/services/ws?wsdl`)
![WSDL BanqueWS](docs/screenshots/02-wsdl-banquews.png)

### 3. Console H2 en mémoire (`http://localhost:8082/h2-console`)
![Console H2](docs/screenshots/03-h2-console.png)

### 4. Exécution des opérations SOAP CRUD (`createCompte`, `getComptes`, `getCompteById`, `deleteCompte`)
![Opérations SOAP CRUD BanqueWS](docs/screenshots/04-soap-crud-operations.png)

## Capture d'écran d'exécution

Commande exécutée : `.\mvnw.cmd test`

![Capture d'exécution - tp13-micro](screenshots/execution.png)
