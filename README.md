# Apps Workflow Manager

Enterprise starter repository for a financial blockchain workflow application.

## Run

```bash
./gradlew bootRun
```

If port `8080` is already in use, run on another port:

```bash
SERVER_PORT=8081 ./gradlew bootRun
```

## Test

```bash
./gradlew test integrationTest
```

## Example requests

```bash
curl -i -X POST http://localhost:8081/api/core-bank/payment-messages/pacs008 \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-correlation-id' \
  -d '{"coreBankId":"core-bank-a","messageId":"MffSG-20260515-0001","rawMessage":"<Document><FIToFICstmrCdtTrf/></Document>"}'
```

```bash
curl -i -X POST http://localhost:8080/api/liquidity/reserve \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-correlation-id' \
  -d '{"accountId":"ACC-001","amount":1000,"currency":"USD"}'
```
