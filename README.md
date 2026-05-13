# Apps Workflow Manager

Enterprise starter repository for a financial blockchain workflow application.

## Run

```bash
./gradlew bootRun
```

## Test

```bash
./gradlew test integrationTest
```

## Example requests

```bash
curl -i -X POST http://localhost:8080/api/core-bank/payment-instructions \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-correlation-id' \
  -d '{"coreBankId":"core-bank-a","messageId":"MSG-20260513-0001","messageType":"PACS_008","rawMessage":"<FIToFICstmrCdtTrf/>"}'
```

```bash
curl -i -X POST http://localhost:8080/api/liquidity/reserve \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-correlation-id' \
  -d '{"accountId":"ACC-001","amount":1000,"currency":"USD"}'
```
