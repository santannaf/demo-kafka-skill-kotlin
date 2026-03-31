# Demo Kafka Skill Kotlin

Projeto de demonstracao da biblioteca `com.tanna.spring:kafka` em uma aplicacao Spring Boot 4.x com Kotlin.
A aplicacao expoe um endpoint REST que publica mensagens em um topico Kafka usando Avro (GenericRecord) e consome essas mesmas mensagens automaticamente.

## Stack

- **Kotlin 2.3** / **Java 25** (GraalVM)
- **Spring Boot 4.0.5**
- **com.tanna.spring:kafka 1.0.0** — wrapper opinado sobre Spring Kafka com Avro, SSL e error handling
- **Apache Avro 1.12.1** — serializacao de mensagens via Schema Registry
- **Docker Compose** — ambiente local com Kafka, Zookeeper, Schema Registry e Control Center

## Estrutura do projeto

```
src/main/kotlin/santannaf/kafka/demo/skill/
├── DemoKafkaSkillKotlinApplication.kt   # @EnabledArchKafka(appName = "demo-kafka-skill-kotlin")
├── model/Post.kt                         # Data class: id, title, userId, body
├── producer/PostsKafkaProducer.kt        # Producer — converte Post em GenericRecord e envia via KafkaTemplate
├── consumer/PostEventConsumer.kt         # Consumer — @KafkaListener com ACK manual
└── controller/PostController.kt          # REST — POST /posts dispara o envio
```

## Pre-requisitos

- Docker e Docker Compose
- JDK 25+ (GraalVM recomendado)
- Biblioteca `com.tanna.spring:kafka:1.0.0` instalada no Maven Local (`~/.m2`)

## Subindo o ambiente Kafka

```bash
docker compose -f docker-compose.kafka.yaml up -d
```

Servicos disponiveis:

| Servico         | URL                     | Descricao                         |
|-----------------|-------------------------|-----------------------------------|
| Kafka PLAINTEXT | `localhost:29092`       | Conexao sem SSL (host)            |
| Kafka SSL       | `localhost:9093`        | Conexao com SSL (host)            |
| Schema Registry | `http://localhost:8081` | Gerenciamento de schemas Avro     |
| Control Center  | `http://localhost:9021` | UI de monitoramento do cluster    |

Para parar:

```bash
docker compose -f docker-compose.kafka.yaml down
```

## Rodando a aplicacao

### Modo PLAINTEXT (padrao)

```bash
./gradlew bootRun --args='--spring.profiles.active=plaintext'
```

Conecta no broker em `localhost:29092` sem SSL.

### Modo SSL

```bash
./gradlew bootRun --args='--spring.profiles.active=ssl'
```

Conecta no broker em `localhost:9093` com SSL usando certificados auto-assinados (diretorio `certs/`).

## Testando

Com a aplicacao rodando, envie uma mensagem:

```bash
curl -X POST http://localhost:8080/posts \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "title": "Hello Kafka", "userId": "user-1", "body": "Primeira mensagem via Avro"}'
```

No console da aplicacao voce vera:

```
Event sent successfully to topic [posts-events]
[PostEventConsumer] Event received: id=1, title=Hello Kafka, userId=user-1, body=Primeira mensagem via Avro
```

## Profiles de configuracao

| Profile     | Arquivo                           | Bootstrap Server  | SSL  |
|-------------|-----------------------------------|-------------------|------|
| `plaintext` | `application-plaintext.properties`| `localhost:29092` | Nao  |
| `ssl`       | `application-ssl.properties`      | `localhost:9093`  | Sim  |

## Certificados SSL

Os certificados estao no diretorio `certs/` na raiz do projeto:

```
certs/
├── kafka.keystore.p12     # Keystore com chave privada + certificado auto-assinado
├── kafka.truststore.p12   # Truststore com o certificado do broker importado
└── ssl_credentials        # Arquivo com a senha ("changeit")
```

Para regenerar:

```bash
cd certs

keytool -genkeypair -alias kafka-broker -keyalg RSA -keysize 2048 -validity 365 \
  -dname "CN=localhost,OU=Test,O=Test,L=Test,ST=Test,C=BR" \
  -ext "SAN=DNS:localhost,DNS:kafka,IP:127.0.0.1" \
  -keystore kafka.keystore.p12 -storetype PKCS12 \
  -storepass changeit -keypass changeit

keytool -exportcert -alias kafka-broker -keystore kafka.keystore.p12 \
  -storepass changeit -file kafka-broker.crt

keytool -importcert -alias kafka-broker -file kafka-broker.crt \
  -keystore kafka.truststore.p12 -storetype PKCS12 \
  -storepass changeit -noprompt

rm kafka-broker.crt
```

Depois copie o truststore e keystore para o classpath da aplicacao:

```bash
cp certs/kafka.truststore.p12 src/main/resources/certs/truststore.p12
cp certs/kafka.keystore.p12 src/main/resources/certs/keystore.p12
```

E reinicie o Docker para que o broker use os novos certificados:

```bash
docker compose -f docker-compose.kafka.yaml down && docker compose -f docker-compose.kafka.yaml up -d
```

## IntelliJ IDEA

Ao rodar via Debug/Run no IntelliJ, adicione nas **VM options** da Run Configuration:

```
--enable-native-access=ALL-UNNAMED
```

Isso evita o warning do Snappy (compressao nativa).
