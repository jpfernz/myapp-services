# Database setup

Creates the per-service Oracle schemas this backend needs. The scripts are
sqlplus-style (they contain `WHENEVER SQLERROR EXIT` / `EXIT`), so pipe them
straight into `sqlplus` — no editing, no client install.

## Where the DB lives

Oracle AI Database 26ai runs in the `oracle-db` container on the **Mac Mini**
(`FREE` CDB, `FREEPDB1` app PDB). The container publishes the listener on the
Mini's own `localhost:1521`, so **on the Mini** the database is simply
`127.0.0.1:1521/FREEPDB1` — which is exactly what each service's
`application.yml` already points at. Nothing in the app config changes.

> Running from the MacBook instead of the Mini? The same `127.0.0.1:1521`
> works while the SSH tunnel is up, but you'd need an Oracle client. See the
> python-oracledb (thin, no install) note in the top-level `README.md`. The
> steps below assume you are **on the Mini**, where Docker is local.

## Prerequisite

The Oracle container must be up:

```bash
docker ps --filter name=oracle-db --format '{{.Names}} {{.Status}}'
# expect: oracle-db   Up ...
```

## Run the scripts (on the Mini, from the repo's `db/` directory)

Order matters — see "What each does" below.

```bash
cd db   # or adjust the paths to db/*.sql

docker exec -i oracle-db sqlplus -s sys/Or4cle_26ai_Mini@FREE as sysdba   < 01-create-users.sql
docker exec -i oracle-db sqlplus -s EMP_SVC/Emp_Svc_Local1@FREEPDB1        < 02-employee-schema.sql
docker exec -i oracle-db sqlplus -s DEPT_SVC/Dept_Svc_Local1@FREEPDB1      < 03-department-schema.sql
```

Each script exits non-zero on the first SQL error rather than continuing, so a
failure stops cleanly instead of half-applying.

### What each does

| # | Connect as | Creates |
|---|---|---|
| `01-create-users.sql` | `sys@FREE as sysdba` | The `EMP_SVC` and `DEPT_SVC` schema users inside `FREEPDB1` (grants `CONNECT`, `RESOURCE`, `UNLIMITED TABLESPACE`). |
| `02-employee-schema.sql` | `EMP_SVC@FREEPDB1` | `EMPLOYEES` table + 16 seed rows; restarts the identity above the seeded max id; grants `SELECT` on `EMPLOYEES` to `DEPT_SVC`. |
| `03-department-schema.sql` | `DEPT_SVC@FREEPDB1` | `DEPARTMENTS` table + 6 seed rows; the `EMPLOYEES_V` read-only view over `EMP_SVC.EMPLOYEES` used by the department summary. |

Dev-only credentials (no secrets management) — they match each service's
`application.yml` and the sys password in `server-infra`.

## Verify

```bash
docker exec -i oracle-db sqlplus -s EMP_SVC/Emp_Svc_Local1@FREEPDB1 <<'SQL'
SET HEADING OFF FEEDBACK OFF PAGESIZE 0
SELECT 'employees=' || COUNT(*) FROM EMPLOYEES;
EXIT
SQL

docker exec -i oracle-db sqlplus -s DEPT_SVC/Dept_Svc_Local1@FREEPDB1 <<'SQL'
SET HEADING OFF FEEDBACK OFF PAGESIZE 0
SELECT 'departments=' || COUNT(*) FROM DEPARTMENTS;
SELECT 'view_rows='   || COUNT(*) FROM EMPLOYEES_V;
EXIT
SQL
```

Expect `employees=16`, `departments=6`, `view_rows=16`.

## Re-run from scratch (teardown)

`CREATE USER` fails if the users already exist, so drop them first, then start
again at `01`:

```bash
docker exec -i oracle-db sqlplus -s sys/Or4cle_26ai_Mini@FREE as sysdba <<'SQL'
ALTER SESSION SET CONTAINER = FREEPDB1;
DROP USER EMP_SVC CASCADE;
DROP USER DEPT_SVC CASCADE;
EXIT
SQL
```
