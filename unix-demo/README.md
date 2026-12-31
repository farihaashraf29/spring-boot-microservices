# Unix Demo — Deployment Health Check

A small shell script of the kind used in release / deployment work: after a
service is deployed, before anyone calls it "done", you prove it is up.

## What it is

`health-check.sh` checks a running Spring Boot service four ways:

1. **Actuator health** — `GET /actuator/health` must return HTTP 200 and `"status":"UP"`.
2. **A real API call** — `GET /api/orders` must return 200 (health alone is not proof the API works).
3. **Disk space** — fails the check if the root filesystem is 90%+ full, a common hidden cause of outages.
4. **Log scan** — counts `ERROR` lines in the last 200 lines of the app log and prints the most recent ones.

Exit code is `0` when healthy and `1` when any check fails, so it can gate a
deployment pipeline or run from cron with an alert on failure.

## Run it

```bash
chmod +x health-check.sh

# defaults: http://localhost:8080 and ./orders-service.log
./health-check.sh

# explicit target and log file
./health-check.sh http://localhost:8080 /var/log/orders-service/app.log
```

## Commands it demonstrates

`curl` (HTTP status capture), `grep`, `tail`, `awk`, `df -h`, `date`,
exit codes, and basic Bash conditionals and counters — everyday tools from
deployment and production-support work.
