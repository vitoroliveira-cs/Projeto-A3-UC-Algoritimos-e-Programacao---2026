# Alerta Vida

Sistema de alertas de doação de sangue. Instituições aprovadas publicam alertas de necessidade por tipo sanguíneo; o doador consulta apenas os alertas compatíveis com ele. Projeto em grupo de Algoritmos e Programação, UNA Sete Lagoas, 2026/02 (profs. Fabrício Valadares e Jardel Garcia).

## Duas versões do mesmo sistema

| | Versão manual | Versão POO |
|---|---|---|
| Ponto de entrada | `src/main/java/Main.java` | `br.una.alertavida.AlertavidaApplication` |
| Paradigma | Estruturado: arrays estáticos, métodos e laços | POO em camadas (model, service, repository, controller) |
| Servidor web | `com.sun.net.httpserver` (embutido no JDK) | Spring Boot (Spring Web) |
| Interface | Terminal (menus) ou site | Site |
| Autoria | Escrita à mão por integrante do grupo | Gerada com apoio de IA e revisada pelo grupo |

As duas usam o mesmo front (`src/main/resources/static`) e as mesmas regras de negócio. **Não rode as duas ao mesmo tempo**: ambas usam a porta 8080.

## Funcionalidades
- **Doador:** cadastro, ficha, atualização de dados, registro da última doação e consulta de alertas compatíveis
- **Instituição:** cadastro com CNPJ, publicação e consulta de alertas (somente após aprovação)
- **Administrador:** listar, aprovar e rejeitar instituições
- **Regras de doação:** requisitos básicos, impedimentos temporários e intervalos

## Regras de compatibilidade
Um alerta aparece para o doador quando as três condições são verdadeiras:
1. o tipo sanguíneo atende ao tipo solicitado;
2. o doador mora na mesma cidade do alerta;
3. já se passaram 90 dias desde a última doação.

Idade para doar: 16 a 69 anos.

## Como executar

Requisito: JDK 21.

**Versão POO (Spring Boot)**
```
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
Ou execute `AlertavidaApplication` no IntelliJ. Acesse http://localhost:8080

**Versão manual**
```
javac -d out src/main/java/Main.java
java -cp out Main              # escolha 1 (terminal) ou 2 (site)
java -cp out Main --web        # sobe direto o site
```
Execute a partir da raiz do projeto, para o `Main` encontrar a pasta `static`. No IntelliJ, basta rodar `Main`.

## Endpoints da API
| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/doadores` | Cadastra doador |
| GET / PUT | `/api/doadores/{id}` | Consulta / atualiza |
| PUT | `/api/doadores/{id}/ultima-doacao` | Registra doação |
| GET | `/api/doadores/{id}/alertas` | Alertas compatíveis |
| POST | `/api/instituicoes` | Cadastra instituição |
| GET | `/api/instituicoes/buscar` | Busca por CNPJ |
| POST / GET | `/api/instituicoes/{id}/alertas` | Publica / lista alertas |
| GET | `/api/admin/instituicoes` | Lista instituições |
| POST | `/api/admin/instituicoes/{id}/aprovar` | Aprova |
| POST | `/api/admin/instituicoes/{id}/rejeitar` | Rejeita |
| GET | `/api/regras` | Regras de doação |

## Estrutura
```
src/main/java/Main.java                 # versão manual
src/main/java/br/una/alertavida/        # versão POO
src/main/resources/static/              # front (HTML, CSS, JS)
```

## Limitações conhecidas
- Dados apenas em memória: ao reiniciar, tudo se perde.
- Sem autenticação: qualquer pessoa acessa fichas de doadores e a área do administrador. Uso restrito a demonstração, com dados fictícios.
- CNPJs de exemplo são válidos apenas matematicamente.
- Valores das regras de doação são referências e devem ser conferidos com o Hemominas.

## Integrantes
Filipe Gabriel, Gabriel Silva, José Guilherme e Vitor Hugo
