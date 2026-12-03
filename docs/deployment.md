# Deployment

| Environment | Purpose |
| --- | --- |
| Development | Local build and checks; see [setup](setup.md). |
| Integration | Product checks in GitHub Actions (pending). |
| Staging | Release candidate on the university VM, port 8081. |
| Production | Customer deployment on his own machine. |

The university VM is reachable over SSH from the university network. A team
member on campus deploys and verifies it. Staging
address is given to the customer through Moodle, the production address has the form
`http://<university-vm-ipv4>:8080`.

## Configuration

### Prepare the host and access

Install Docker with the Compose plugin and give the deployment operator access.
Use separate checkouts at `/opt/llm-gateway-staging` and
`/opt/llm-gateway-production`. Keep configuration outside them, for example
`/etc/llm-gateway/staging.env` and `/etc/llm-gateway/production.env`, readable only
by the operator (`chmod 600`).

Use a host reverse proxy or an existing ingress with browser-trusted HTTPS for
the UI and API.
The console includes a PKCE implementation that works over HTTP, but HTTP does
not protect passwords or tokens in transit. Use HTTPS for production access.
SSH forwarding to localhost is useful for operator checks, but does not provide
customer access.

Keep `BIND_ADDRESS=127.0.0.1` when the reverse proxy runs on the host. Route the
UI endpoint to its published UI port and the API endpoint to the gateway port.
The UI already proxies `/api/` to the gateway, so it needs no cross-origin API
configuration. For streaming clients, route directly to the gateway through a
proxy configured to preserve `Authorization`, disable response buffering and
allow long responses. The UI's built-in proxy is not configured for streaming.

If you bind app ports to another interface, restrict access with the host's
firewall. MongoDB, Plugin Manager and the gateway's management port are internal
only. MongoDB has no authentication in this Compose setup, so DO NOT publish its
port or attach untrusted containers to the deployment network.

### Configure external Keycloak

The integration uses Keycloak realm roles and its user-management API.
Configure a separate staging realm or instance so test users and changes do not
affect production. In each realm:

1. Create a public OIDC client, `ac-gateway-admin`: standard authorization-code
   flow enabled, PKCE `S256`, direct access grants disabled. Set redirect and
   post-logout URIs to the deployed UI URL followed by `/*`; set web origins to
   the exact UI origin. Do not retain localhost or unrestricted wildcard origins.
2. Create the realm roles `gateway-admin` and `chat-user`. Assign
   `gateway-admin` only to trusted operators, and include realm roles in access
   tokens under `realm_access.roles`. The current gateway requires a valid JWT
   for chat and the admin role for `/admin/**`; it does not enforce `chat-user`
   as a separate chat permission.
3. Create a confidential client, `gateway-admin-service`, with service accounts
   enabled and browser/password flows disabled. Give its service account the
   `realm-management` roles `view-users`, `query-users`, `manage-users` and
   `view-realm`. Put its generated secret in the corresponding environment file.
4. Configure public clients and their allowed login flows for users' API tools.
   `OPENCODE_CLIENT_ID` defaults to `gateway`; create that client if using the
   console's generated OpenCode setup. Register the callbacks those tools use.

The local realm JSON is a reference, not a production import. It includes demo
accounts, a password grant and wildcard redirects. Create real users in the
external realm. User management in the UI needs the service account in step 3.

The issuer in tokens must match
`KEYCLOAK_PUBLIC_URL/realms/KEYCLOAK_REALM` exactly. Leave `KEYCLOAK_BASE_URL`
empty to use that public server address from the gateway too, or set a private
address for the same Keycloak instance. Both the browser and the containers
must be able to reach their respective addresses and trust their TLS certificates.

### Create the environment files

Start from `.env.example`, then replace the local settings. This is the shape
of a production file; the example hosts and secrets must be replaced:

```dotenv
COMPOSE_PROJECT_NAME=gateway-production
COMPOSE_PROFILES=
IMAGE_TAG=v0.7.0

BIND_ADDRESS=127.0.0.1
GATEWAY_PORT=8080
ADMIN_UI_PORT=8092
ADMIN_UI_PUBLIC_URL=https://console.example.invalid
GATEWAY_PUBLIC_URL=https://api.example.invalid

LLM_PROVIDER=openai
LLM_URL=https://api.openai.com
OPENAI_API_KEY='replace-with-provider-key'

KEYCLOAK_PUBLIC_URL=https://identity.example.invalid
KEYCLOAK_BASE_URL=
KEYCLOAK_REALM=gateway
KEYCLOAK_CLIENT=ac-gateway-admin
KEYCLOAK_ADMIN_CLIENT_ID=gateway-admin-service
KEYCLOAK_ADMIN_CLIENT_SECRET='replace-with-service-account-secret'

GRAFANA_PUBLIC_URL=
```

| Setting | Operator guidance |
| --- | --- |
| `COMPOSE_PROFILES` | Explicitly empty. Do not copy `local` into production. |
| `IMAGE_TAG` | Published release tag, such as `v0.9.0`, or a `sha-…` tag from a successful image workflow for all three app images. Avoid `latest` and `local`. |
| `*_PORT`, `BIND_ADDRESS` | Control host listeners. They do not configure public URLs, TLS or Keycloak redirects. |
| `ADMIN_UI_PUBLIC_URL` | Used by the bundled realm import. With external Keycloak, configure the UI redirects there yourself. |
| `GATEWAY_PUBLIC_URL` | API URL placed in client setup instructions. It does not configure the server listener. |
| `KEYCLOAK_PUBLIC_URL`, `KEYCLOAK_BASE_URL` | Browser-visible issuer base versus container-reachable Keycloak address. Neither includes `/realms/…`. |
| `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT` | Match the configured realm and console's public client. |
| `KEYCLOAK_ADMIN_CLIENT_ID`, `KEYCLOAK_ADMIN_CLIENT_SECRET` | Credentials for the gateway's user-management service account. These are unrelated to the console user's password. |
| `LLM_PROVIDER` | `openai` enables the compatible HTTP upstream. `stub` is useful for deployment checks but returns synthetic responses. |
| `LLM_URL` | Upstream base URL without `/v1`. It must be reachable from the gateway container. |
| `OPENAI_API_KEY` | Server-side upstream bearer credential. Required for OpenAI, optional for compatible servers that accept unauthenticated requests. |
| `GRAFANA_PUBLIC_URL` | Optional link to an existing dashboard. Does not start or configure a collector. |

Keep the default same-origin UI API route, leave `ADMIN_UI_API_URL` unset.
`PYODIDE_URL` is optional if you self-host the Python runtime used by the browser's
plugin Test tab, otherwise it downloads from jsDelivr.

`PLUGIN_WORKERS` (default `4`) and `PLUGIN_TIMEOUT_SECONDS` (default `5`) tune plugin execution.

Other application environment variables are not automatically passed through by Compose,
check `compose.yml` before adding settings to this file.

Use `--env-file` on every operator command. Exported shell variables can override
file values; clear conflicting settings, especially `COMPOSE_PROFILES`,
`COMPOSE_PROJECT_NAME` and `IMAGE_TAG`. Use `config --quiet` to validate without
printing expanded secrets. Single-quote secret values containing literal `$`
characters. Do not commit environment files or paste full `docker compose config`
output into reports.

After an environment change, run `up -d --no-build --pull never --wait` to recreate
affected containers; `restart` alone does not apply new values. The UI reads
runtime configuration at startup, so URL changes do not require an image build.
Rotate provider keys and Keycloak secrets at their source, update the file, then
recreate the gateway. Editing a file does not rotate the external credential.

## Deploy, verify and roll back

### Select the release

Use the exact source commit whose image workflow succeeded for **all three**
packages: `service-gateway`, `plugin-manager` and `admin-ui`. The workflow runs
on pushes to `main`, published GitHub releases and manual dispatches. A release
publishes its exact Git tag, including the `v` prefix (for example `v0.9.0`);
all builds also publish a `sha-…` tag. Only builds of `main` update `latest`.
Copy the chosen published tag into both environment files after all three
image jobs succeed. Existing releases are not automatically backfilled, and the
release commit must contain the updated workflow. Do not assume every branch
commit has images.

The current workflow builds for its Linux runner's architecture, without a
multi-platform matrix. Check image support before deploying to an ARM host.
Keep the checked-out Compose file and images from the same release.

### Deploy to staging

From the staging checkout, fetch and check out the chosen commit, then run:

```sh
DEPLOY_ENV_FILE=/etc/llm-gateway/staging.env

docker compose --env-file "$DEPLOY_ENV_FILE" config --quiet
docker compose --env-file "$DEPLOY_ENV_FILE" config --services
```

The service list must contain exactly `mongo`, `plugin-manager`, `gateway` and
`admin-ui`. If it includes Keycloak, Prometheus or Grafana, fix the active profiles
before starting anything.

On the first installation, pull MongoDB as well as the app images:

```sh
docker compose --env-file "$DEPLOY_ENV_FILE" pull mongo
```

For an existing deployment, take the [backup](#back-up-and-restore) first.
Then pull and start the application:

```sh
docker compose --env-file "$DEPLOY_ENV_FILE" pull gateway plugin-manager admin-ui
docker compose --env-file "$DEPLOY_ENV_FILE" up -d --no-build --pull never --wait
docker compose --env-file "$DEPLOY_ENV_FILE" ps
docker compose --env-file "$DEPLOY_ENV_FILE" images
```

Routine app updates should not pull MongoDB. Its `mongo:8` tag can change;
review database updates separately and retain the image used for the last backup.
If migrating a plugin volume created by a gateway that ran as root, stop app
writes and, after backing up, change its ownership once:

```sh
docker compose --env-file "$DEPLOY_ENV_FILE" run --rm --no-deps \
  --user root --entrypoint chown gateway -R 10001 /data/plugins
```

New volumes already use the app's UID `10001`.

### Verify and promote

Container health does not test the identity provider, model provider or public
network path. From a campus client, verify:

1. Open the public UI, sign in with an operator account and open **Users**.
   Confirm the live gateway is selected, not the UI's demo data mode.
2. With a normal user's short-lived token obtained through its configured login
   flow, call `GET /models` and `POST /chat/completions`. Use a model available
   to that account. The request shape is in [setup](setup.md#send-a-request).
3. Enable a test request filter and send made-up data. Confirm the transformation,
   then remove the test filter. Test streaming separately if clients depend on it;
   enabled response filters cause streaming to be rejected by default.
4. Confirm unauthenticated requests return `401` and a normal user receives `403`
   on `/admin/plugins`. Check logs for provider or plugin errors.

Record the source commit, image tag and actual image IDs/digests, configuration
revision, verification time and results. An image tag can be republished, so its
name alone is not proof of identical image contents.

After staging passes, back up production, check out the same commit in its
checkout, and set `DEPLOY_ENV_FILE=/etc/llm-gateway/production.env`. Repeat the
configuration checks and start with `up -d --no-build --pull never --wait`.
On the same VM this uses the cached images you just tested; do not pull or rebuild
between staging verification and promotion. Confirm the recorded image IDs match,
then repeat the public-path checks before reopening traffic.

### Back up and restore

MongoDB stores application state; the `plugins` volume stores uploaded code.
Back them up together while writes are stopped. Keep the environment file and
release record with the backup under restricted access. External Keycloak needs
its own backup policy; an app backup does not contain its users or client secrets.
Keycloak's [realm export has backup limitations](https://www.keycloak.org/server/importExport).

The following commands assume the correct checkout and `DEPLOY_ENV_FILE` are
already selected. Put the public endpoint into maintenance mode first. Run each
step only after the previous one succeeds; leave MongoDB running for the dump.
Choose a fresh backup directory on protected storage:

```sh
umask 077
BACKUP_DIR="/var/backups/llm-gateway/$(date -u +%Y%m%dT%H%M%SZ)"
mkdir -p "$BACKUP_DIR"

docker compose --env-file "$DEPLOY_ENV_FILE" stop admin-ui gateway plugin-manager
docker compose --env-file "$DEPLOY_ENV_FILE" exec -T mongo \
  mongodump --db gateway --archive --gzip > "$BACKUP_DIR/mongo.archive.gz"
docker compose --env-file "$DEPLOY_ENV_FILE" run --rm --no-deps -T \
  --user root --entrypoint tar gateway \
  -C /data/plugins -czf - . > "$BACKUP_DIR/plugins.tar.gz"

cp "$DEPLOY_ENV_FILE" "$BACKUP_DIR/deployment.env"
git rev-parse HEAD > "$BACKUP_DIR/source-commit.txt"
docker compose --env-file "$DEPLOY_ENV_FILE" images > "$BACKUP_DIR/images.txt"
gzip -t "$BACKUP_DIR/mongo.archive.gz"
tar -tzf "$BACKUP_DIR/plugins.tar.gz" > /dev/null
```

Run from the existing release checkout and with its environment file before
selecting the new release. Save the image digests alongside `images.txt`, retain
the corresponding images, and copy backups to protected storage off the VM.
Archive validation checks file integrity; rehearse a restore into an isolated
staging deployment before relying on a backup. Resume with
`up -d --no-build --pull never --wait` when ready.

A restore replaces application data with the selected snapshot, losing later
writes. Check the target project name and backup before proceeding. Use the
matching MongoDB image/tools version; see MongoDB's
[restore compatibility guidance](https://www.mongodb.com/docs/database-tools/mongodump/mongodump-behavior/).
Stop the app services as above and ensure this deployment's MongoDB is running.
To replace the database and plugin files completely:

```sh
docker compose --env-file "$DEPLOY_ENV_FILE" exec -T mongo \
  mongosh --quiet gateway --eval 'db.dropDatabase()'
docker compose --env-file "$DEPLOY_ENV_FILE" exec -T mongo \
  mongorestore --archive --gzip --nsInclude='gateway.*' \
  < "$BACKUP_DIR/mongo.archive.gz"

docker compose --env-file "$DEPLOY_ENV_FILE" run --rm --no-deps -T \
  --user root --entrypoint sh gateway -ec \
  'find /data/plugins -mindepth 1 -delete; tar -xzf - -C /data/plugins; chown -R 10001 /data/plugins' \
  < "$BACKUP_DIR/plugins.tar.gz"
```

The database drop removes collections added after the snapshot too.
`mongorestore` reads the archive from standard input as described in its
[reference](https://www.mongodb.com/docs/database-tools/mongorestore/).
Start the matching application release and repeat verification before reopening
traffic. Keep the original backup until recovery is confirmed.

### Roll back a release

Keep the previous checkout commit, environment file and images until the new
release is accepted. If verification fails:

1. Stop incoming traffic and the app services. Restore the previous source
   commit and environment settings, keeping the same project name and ports.
2. If the previous release can use the current data, preserve it. Otherwise,
   restore the matching database and plugin backup together using the procedure
   above. Account for any identity changes made in external Keycloak separately.
3. Run `docker compose --env-file "$DEPLOY_ENV_FILE" up -d --no-build --pull never --wait`
   with the previous image tag. Verify the login, chat and plugin flow before
   reopening traffic. Record the failure and rollback outcome.

Do not use `down --volumes` during an upgrade or rollback. Avoid pruning retained
release images until the rollback window has passed.

## Initial verification

This is historical evidence for an earlier deployment, not verification of the
current Keycloak or live-provider setup.

On 31 October 2026, staging and production ran the `sha-47c725e` application
images with deployment configuration from commit `ba21cd9`. From a campus
machine, a chat request containing a made-up phone number returned
`[stub] Call [PHONE]` in each environment after enabling the `mask_phone`
request filter. Both Plugin Manager health checks passed. The provider was a
stub, so this did not test a real LLM. Carry this evidence into the release
record when REL-05 is published.

## Analytics Pipeline

The [Analytics Plan](analytics.md) defines the intended product metrics and
events. The current Compose setup provides optional Prometheus/Grafana support
for plugin metrics. It does not establish that the full event pipeline or the
plan's focus-metric dashboard has been deployed and verified.

### Environment scopes

For external collection, give staging and production separate scrape jobs and
environment labels, with dashboards that select one environment explicitly.
Keep test traffic in staging. Configure access and retention in the external
backend; the product environment file does not create these scopes.

### Configuration

Plugin Manager exposes `plugin-manager:8000/metrics` on the deployment network.
Its counters include calls, execution duration and worker restarts; plugins can
also define their own metrics. The optional local Prometheus configuration
scrapes every 15 seconds and retains 30 days by default.

`GRAFANA_PUBLIC_URL` sets the console link only. Variables such as
`PROMETHEUS_URL` or `GRAFANA_CREDENTIAL` are not consumed by this Compose file.
The console falls back to a Grafana link on its own host at port 3000 when the
URL is empty; that link will be unavailable without a separate Grafana service.

### Deployment steps

1. Have the monitoring operator configure a collector with private access to
   each deployment's Docker network. Service DNS names work only on the relevant
   network; a collector elsewhere needs an explicitly configured private route.
2. Add separate staging and production jobs for `/metrics` on Plugin Manager.
   Keep the monitoring profile off in the product stack.
3. Send a staging request through a plugin and confirm its counter increases in
   the correct dashboard. Record the query and result with the release evidence.

Share dashboard addresses and credentials through the private handoff. Treat
unimplemented analytics events and dashboards as remaining work, not as signals
provided by setting a URL.

## Observability Pipeline

The [Observability Plan](observability.md) defines the intended SLIs.
Today, containers write logs to stdout/stderr and provide health checks.
Plugin Manager exposes Prometheus metrics; there is no log collector or log
store in the product Compose stack.

### Environment scopes

Keep staging and production logs and metrics distinguishable by deployment.
Restrict access to logs: application errors and plugin code can include request
content. Do not assume the current output is uniformly structured JSON or that
all events carry a request ID.

### Configuration

The gateway scrape target is `gateway:9090/actuator/prometheus`. The image includes
the Prometheus registry and exposes JVM and HTTP metrics without a user token
on the internal management port. The health endpoint is
`gateway:9090/actuator/health`, neither endpoint is published to the host by default.
Verify the scrape target and each dashboard query before using the metrics as an SLI.

Compose sets gateway application logging to `INFO`. Configure container log
rotation on the host, and collection, retention and access in the external log
backend. No `LOG_STORE_URL` or log-exporter interval is wired into this stack.

### Deployment steps

1. Connect the external monitoring service to the private targets described
   above. Check the actual scrape status, not just whether Grafana loads.
2. Configure the host's log collector to read these containers and label their
   environment. Verify one known staging request can be found in the log backend.
3. Check each promised SLI against an emitted signal and a working query.
   Record missing signals explicitly before handing the deployment over.

Uploaded plugins execute Python code, so restrict upload rights to trusted
operators. Plugin timeouts and most execution failures currently **skip the
plugin and continue the request as of now**. Do not treat a masking plugin as a guaranteed
privacy boundary, verify failure behavior for the intended use before sending
sensitive data to an upstream provider.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Unexpected Keycloak or Grafana containers | `COMPOSE_PROFILES` in both the environment file and shell. Disable profiles and deliberately remove leftover optional containers from any previous setup. |
| Login fails at the VM address | Match client redirects, web origins and logout URLs to the deployed UI. Check Keycloak's HTTPS policy and browser access to its public URL. Use HTTPS for production. |
| API returns `401` | Token expiry, exact issuer, correct realm and gateway access to Keycloak's certificate endpoint. |
| Admin API returns `403` | User's `gateway-admin` realm role and its presence in a newly issued access token. |
| Users page fails while login works | Service-account ID, secret and `realm-management` permissions. Missing configuration can produce `503`. |
| Live provider fails | Provider key, allowed model, container network access and `LLM_URL` without `/v1`. `localhost` inside a container is that container. |
| Plugin upload reports permission denied | Shared volume ownership; see the UID `10001` migration step. |
| Streaming fails | Enabled response filters, proxy buffering and read timeouts. Test through the same URL used by clients. |
| Gateway panels have no data | Use an image with the Prometheus registry, check the `gateway:9090/actuator/prometheus` scrape target and the panel's query. See [Observability Pipeline](#observability-pipeline). |
| Environment edits seem ignored | Use `up` to recreate containers, check shell overrides, and update external Keycloak separately where needed. |

Start with `docker compose --env-file "$DEPLOY_ENV_FILE" ps` and
`docker compose --env-file "$DEPLOY_ENV_FILE" logs --tail=100 gateway plugin-manager`.
Sanitize logs before sharing them.
