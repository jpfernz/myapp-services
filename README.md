# myapp-services

Spring Boot microservices backend for the `cc-myapp` Angular app
(`~/Developer/workbox/ai-pocs/cc-myapp`), replacing its json-server backend.
Data lives in the Oracle AI Database 26ai on the Mac Mini, reached through the
always-on SSH tunnel at `127.0.0.1:1521/FREEPDB1` (see
`~/Developer/server-infra/README.md`).

## Stack

- Java 17 (Corretto), Spring Boot 4.1.0, Maven multi-module
- MyBatis (`mybatis-spring-boot-starter` 4.0.1), annotation-based mappers
- Spring Cloud Gateway (server-webmvc, Spring Cloud 2025.1.2)
- JUnit 5 + Mockito + `@WebMvcTest` + `@MybatisTest`/H2

## Services and ports

| Module | Port | Purpose |
|---|---|---|
| api-gateway | 8081 | Single front door for the UI; routes + CORS for `localhost:4200` |
| employee-service | 8082 | `/employees` CRUD (json-server-compatible contract) |
| department-service | 8083 | `/departments`, `/departments/summary` |

8080 is Keycloak, 9000 Jenkins, 3000 json-server (legacy), 4200 Angular dev —
all avoided. The UI talks only to the gateway: `apiUrl = http://localhost:8081`.

## Oracle schemas (FREEPDB1)

Schema per service, created by `db/*.sql` (run in order):

- `EMP_SVC` owns `EMPLOYEES` (seeded with the 16 rows from `db.json`)
- `DEPT_SVC` owns `DEPARTMENTS` + read-only view `EMPLOYEES_V` over
  `EMP_SVC.EMPLOYEES` (grant in `02-employee-schema.sql`) for the SQL
  `GROUP BY` department summary

Service credentials are in each module's `application.yml` (dev-only setup, no
secrets management). `01-create-users.sql` must run as `sys ... as sysdba`.

The scripts are sqlplus-style; when SSH to the Mini is unavailable but the
tunnel is up, run them through the tunnel with python-oracledb (thin, no
client install):

```bash
python3 -m venv .venv && .venv/bin/pip install oracledb
# a small runner that strips WHENEVER/EXIT and splits on ';' works fine
```

## Build, test, run

Maven needs JDK 17 (default `java` on this machine is fine; Homebrew Maven
defaults to a newer JDK):

```bash
export JAVA_HOME=~/Library/Java/JavaVirtualMachines/corretto-17.0.14/Contents/Home
mvn test                          # all modules
mvn -pl employee-service spring-boot:run     # 8082
mvn -pl department-service spring-boot:run   # 8083
mvn -pl api-gateway spring-boot:run          # 8081
```

Smoke checks:

```bash
curl http://localhost:8081/employees
curl http://localhost:8081/departments/summary
```

## API contract notes

- `/employees` mirrors json-server: GET list/one, POST → 201 + entity with
  generated id, PUT → 200 + entity (404 if missing), DELETE → 200.
- `hireDate` is accepted as `yyyy-MM-dd` **or** a full ISO timestamp (the
  add-employee modal sends the latter); it is stored/returned as `yyyy-MM-dd`.
- `/departments/summary` returns
  `{ department, totalEmployees, activeEmployees, avgSalary, avgPerformance, avgYearsOfService }`
  sorted by `totalEmployees` desc — the same result the UI used to compute
  client-side from `/employees`.
