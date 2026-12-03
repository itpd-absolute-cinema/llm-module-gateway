# Setup and Run Instructions

Deploy the gateway on a VM, then open it from your computer and send your first
request. You need SSH access and Git and Docker with the Compose plugin on the
VM. The request examples use `curl` and `jq` on your computer.
Docker builds the application, so the VM does not need Java, Python or Node installed.

For production identity, HTTPS, monitoring, updates and backups, use the
[deployment guide](deployment.md).

## Run with Docker Compose

Run the installation commands below **on the VM**:

```sh
git clone https://github.com/itpd-absolute-cinema/llm-module-gateway.git
cd llm-module-gateway
cp .env.example .env
chmod 600 .env
```

This first run uses bundled Keycloak and a stub model on a private network.
Allow access only from the people trying the deployment. Use made-up data;
HTTP does not encrypt passwords or tokens. For an Internet-facing installation,
use the [production configuration](deployment.md#configuration) with HTTPS and
external Keycloak instead.

### Set the VM addresses

Edit `.env` before starting. Replace `192.168.10.20` below with the VM's private
IPv4 address, reachable from your computer. You can set `BIND_ADDRESS=0.0.0.0`
to listen on all interfaces, but the public URLs must still use the VM's address:

```dotenv
COMPOSE_PROFILES=local
IMAGE_TAG=local
BIND_ADDRESS=192.168.10.20
ADMIN_UI_PUBLIC_URL=http://192.168.10.20:8092
GATEWAY_PUBLIC_URL=http://192.168.10.20:8080
KEYCLOAK_PUBLIC_URL=http://192.168.10.20:8091
KEYCLOAK_BASE_URL=http://keycloak:8080
```

The profile is named `local`, but it means “include the bundled development
Keycloak”; Docker still runs everything on the VM. The `local` image tag labels
images built from this checkout.

The gateway, UI and bundled Keycloak all use `BIND_ADDRESS`. Allow TCP ports
`8080`, `8091` and `8092` through the VM firewall from your trial users' network.
Setting a public URL does not publish a port. Likewise, `localhost` in your
browser refers to your computer, not the VM.

### Start and sign in

On the VM:

```sh
docker compose up --build -d --wait
docker compose ps
```

The first build downloads dependencies and can take several minutes.
On your computer, open the URL you set in `ADMIN_UI_PUBLIC_URL`, for example
`http://192.168.10.20:8092`, and sign in with `admin` / `admin`.
Leave the console's **Demo data** setting off. A fresh installation has an empty
plugin list.

You now have the three application services, MongoDB and bundled Keycloak.
The model provider is a stub: it echoes your message and needs no API key.
Nothing is sent to OpenAI.

### Send a request

Run these commands **on your computer**, using the browser-visible addresses
configured for the deployment:

```sh
GATEWAY_URL=http://192.168.10.20:8080
KEYCLOAK_URL=http://192.168.10.20:8091
```

Get a token for the bundled test user. This password-based login is a shortcut
for this trial, production clients should use the login flow configured by
their Keycloak administrator.

```sh
TOKEN=$(curl -fsS "$KEYCLOAK_URL/realms/gateway/protocol/openid-connect/token" \
  --data-urlencode grant_type=password \
  --data-urlencode client_id=gateway \
  --data-urlencode username=test \
  --data-urlencode password=12345 | jq -er .access_token)

curl -fsS "$GATEWAY_URL/chat/completions" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"model":"demo","messages":[{"role":"user","content":"Hello"}]}' \
  | jq -r '.choices[0].message.content'
```

Expect `[stub] Hello`. If the token expires, run the token command again.
Requests without a valid token return `401`.

### Try a filter

In **Plugins**, create a request filter named `mask_demo`, paste this code, save
it and enable it:

```python
from plugin_api import RequestFilter


class MaskDemo(RequestFilter):
    def apply(self, request: dict) -> dict:
        for message in request["messages"]:
            message["content"] = message["content"].replace("555-0100", "[PHONE]")
        return request
```

Repeat the chat request with `Call 555-0100` instead of `Hello`.
Expect `[stub] Call [PHONE]`. Disable the filter and repeat to see the difference.

### Use a real model

Edit these values in `.env` **on the VM**:

```dotenv
LLM_PROVIDER=openai
LLM_URL=https://api.openai.com
OPENAI_API_KEY=replace-with-your-key
```

Apply the change on the VM:

```sh
docker compose up -d --wait gateway
```

Then list models from your computer:

```sh
curl -fsS "$GATEWAY_URL/models" -H "Authorization: Bearer $TOKEN" | jq
```

Use a chat-capable model available to your account in place of `demo`.
Requests now reach the provider and may incur charges.
For another OpenAI-compatible server, change `LLM_URL` and its key as needed.
The URL must omit `/v1`; the gateway appends `/v1/chat/completions` and `/v1/models`.

### What belongs in `.env`

Keep `.env` on the VM and private. Edit it as a file, do not source it into
your shell. After changing it, run `docker compose up -d --wait` on the VM to
recreate affected containers. The address settings above are required for
remote access; the remaining defaults are sufficient for this trial.

| Variable | What it controls |
| --- | --- |
| `COMPOSE_PROFILES` | `local` starts Keycloak; `local,monitoring` also starts Prometheus and Grafana. Empty starts only the app and MongoDB. |
| `IMAGE_TAG` | Keep `local` for source builds. Production uses a published release tag, such as `v0.9.0`, or a `sha-…` tag. |
| `COMPOSE_PROJECT_NAME` | Names the deployment's network and volumes. Keep it stable to keep using your data. |
| `BIND_ADDRESS`, `GATEWAY_PORT`, `ADMIN_UI_PORT` | Host interfaces and ports. Use the VM interface. The default loopback binding is not reachable remotely. Ports default to `8080` and `8092`. |
| `ADMIN_UI_PUBLIC_URL`, `GATEWAY_PUBLIC_URL` | Addresses users open. The former feeds the bundled Keycloak import, the latter appears in generated client configuration. |
| `LLM_PROVIDER`, `LLM_URL`, `OPENAI_API_KEY` | Stub or real upstream, its base URL and its server-side credential. The provider key is separate from users' login tokens. |
| `KEYCLOAK_PUBLIC_URL` | Browser-visible Keycloak address and token issuer base. Use the VM address and Keycloak port, not your computer’s localhost. |
| `KEYCLOAK_BASE_URL` | Keycloak address reached by the gateway container. For bundled Keycloak this stays `http://keycloak:8080`, `localhost` would point back into the gateway container. |
| `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT` | Realm and public client used for console sign-in. Defaults match the bundled realm. |
| `KEYCLOAK_ADMIN_CLIENT_ID`, `KEYCLOAK_ADMIN_CLIENT_SECRET` | Service account used by the gateway to manage users in Keycloak. |
| `KEYCLOAK_PORT`, `KEYCLOAK_ADMIN_PASSWORD` | Bundled Keycloak port and initial bootstrap administrator password. |
| `GRAFANA_PUBLIC_URL`, `GRAFANA_PORT`, `GRAFANA_ADMIN_PASSWORD` | Console link, bundled Grafana port and initial Grafana password. The URL alone does not start monitoring. |

### Keycloak caveats

The bundled Keycloak runs in development mode and imports demo accounts:
`admin` / `admin` for the application administrator and `test` / `12345` for a
regular user. Its separate administration console is at
`KEYCLOAK_PUBLIC_URL` followed by `/admin`, initially `admin` / `admin`.
Select the `gateway` realm to change the demo users or their passwords.

Changing `KEYCLOAK_ADMIN_PASSWORD` does not change those users or an existing
bootstrap administrator. Changing the client secret or redirect URL in `.env`
does not update an already imported realm: edit it in Keycloak too.
[Startup import skips existing realms](https://www.keycloak.org/server/importExport).

Change the demo passwords in Keycloak before inviting other trial users, and
use the new test password in the token command. `KEYCLOAK_ADMIN_PASSWORD` controls
only the initial bootstrap administrator. For production, turn off the `local`
profile and connect external Keycloak; see [production setup](deployment.md#configuration).

### Optional monitoring

Set `COMPOSE_PROFILES=local,monitoring` in the VM's `.env` and run
`docker compose up -d --wait`. Grafana uses the same `BIND_ADDRESS`; allow port
`3000` from your trial users' network and open `http://192.168.10.20:3000`, replacing
the example IP with your VM's address. The initial login is `admin` / `admin`;
change the password on first login. Set `GRAFANA_PUBLIC_URL` if the dashboard
uses a different address, such as an existing HTTPS endpoint.

Prometheus collects Plugin Manager metrics and gateway JVM/HTTP metrics.
The gateway exposes them on its internal management port; there is no bundled log store.
Without the monitoring profile, the console's default Grafana link leads to an
unavailable service; set `GRAFANA_PUBLIC_URL` to use an existing installation.

### Stop or inspect the stack

Run on the VM:

```sh
docker compose ps
docker compose logs --tail=100 gateway plugin-manager keycloak
docker compose down
```

`down` preserves data. Adding `--volumes` deletes this deployment's database,
plugins, bundled Keycloak accounts and monitoring data. Use it only for a deliberate reset.

## Expected Result

You can sign in, send an authenticated request and see an enabled plugin change
its content. With the stub, this verifies the gateway and filter path; it does
not verify connectivity to a real model.

## Recording a quick demo

Use the stub and disposable demo accounts on a VM. Prepare the network addresses
and download/build dependencies before recording; mention that preparation.
Keep real keys and token values out of the recording.

1. Start an asciinema recording. Connect to the VM over SSH, show the sanitized
   URL settings, then run `docker compose up -d --wait` and `docker compose ps`.
2. Return to your computer's terminal and run the token and chat commands without
   printing `$TOKEN`. Show `[stub] Hello` from the VM's network address.
3. Switch to a short browser recording: sign in, create `mask_demo` and enable it.
   Asciinema captures only the terminal, so use a separate browser clip or still.
4. Return to the terminal. Send `Call 555-0100` and show `[stub] Call [PHONE]`.
5. End with the three settings for a real provider and a link to the deployment
   guide. Leave the key blank on screen. Run `unset TOKEN` before ending the session.

Aim for two to three minutes of recorded interaction, excluding downloads.

## Local development without Compose

This optional developer reference runs individual services on your workstation.
It is separate from the VM installation above.

### 1. Prerequisites

Install JDK 25, Python 3.12, Node.js 22 and MongoDB 8 as needed for the services
you run. You also need a configured Keycloak instance for authenticated requests.

### 2. Clone the Repository

Use the checkout from [Run with Docker Compose](#run-with-docker-compose).
Run the following commands from its root unless a directory is specified.

### 3. Configure the Environment

Give the gateway and Plugin Manager the same absolute plugin directory through
`GATEWAY_PLUGINS_DIR` and `PLUGINS_DIR`. Set `MONGODB_URI`, `PLUGIN_MANAGER_URL`,
`KEYCLOAK_ISSUER_URI` and `KEYCLOAK_JWK_SET_URI` to addresses reachable from the
host. Export the service-account and provider settings for the gateway too.
Compose's `.env` file is not automatically loaded by these processes.

### 4. Set Up the Python Environment

```sh
cd code/plugin-manager
python3 -m venv .venv
. .venv/bin/activate
python -m pip install -r requirements.txt
uvicorn app.main:app --port 8000
```

Keep this terminal open. See the [Plugin Manager README](https://github.com/itpd-absolute-cinema/llm-module-gateway/blob/main/code/plugin-manager/README.md)
for its configuration and tests.

### 5. Build the Java Gateway

In a second terminal, from `code/service-gateway`, run `./gradlew :app:build`.

### 6. Start the Application

In that terminal, run `./gradlew :app:bootRun` with the environment from step 3.
Set `LOGGING_LEVEL_RU_INNO_ITPD_GATEWAY=INFO` to avoid the default DEBUG request
logging outside Compose. For the UI, run `npm ci` then `npm run dev` from
`code/admin-ui`; configure its `VITE_*` settings for your Keycloak instance.

### 7. Run the End-to-End Scenario

Repeat the authenticated request and filter example above, adjusting addresses
and credentials to your instance.

### 8. Run Tests

Run `./gradlew :app:test` from `code/service-gateway`.
The [prototype](https://github.com/itpd-absolute-cinema/llm-module-gateway/blob/main/prototype/README.md)
is a separate application and is not part of this deployment.

### 9. Troubleshooting

For connection errors, check service addresses and ports first. A `401` usually
means an expired token or mismatched issuer; `403` on an admin endpoint means the
user lacks the `gateway-admin` realm role. See the
[deployment troubleshooting table](deployment.md#troubleshooting) for more cases.
