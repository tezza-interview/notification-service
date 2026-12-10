# notification-service

Spring Boot microservice for the [Tezza lending](https://github.com/tezza-interview) interview platform.

| Service | Responsibility |
|---------|----------------|
| auth-service | JWT login, users, roles |
| product-service | Loan products |
| customer-service | Customers and credit limits |
| loan-service | Origination, disbursement, repayments, schedules |
| notification-service | Event-driven notifications |

This repository is **notification-service**.

## Run the full stack

```bash
git clone https://github.com/tezza-interview/tezza-platform.git
cd tezza-platform
./scripts/clone-all.sh
cp .env.example .env
./scripts/start.sh
./scripts/seed.sh
```

Admin UI: http://127.0.0.1:13000 — demos `rubewafula` / `000` or `admin` / `Admin@123`

Full runbook: [tezza-platform/docs/RUNBOOK-INSTALL-DEPLOY-RUN.md](https://github.com/tezza-interview/tezza-platform/blob/main/docs/RUNBOOK-INSTALL-DEPLOY-RUN.md)
