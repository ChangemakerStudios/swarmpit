# Configuration

Swarmpits behavior can be reconfigured via Environment Variables.

## `SWARMPIT_DOCKER_SOCK`
Docker SOCK location used by docker client. In case of socket proxy use following format: `http://TCPENDPOINT:2375`.
Default is `/var/run/docker.sock`.

## `SWARMPIT_DOCKER_API`
Docker API version used by docker client.
Default is `1.44`. Docker Engine 29.0+ requires at least API `1.44`.

## `SWARMPIT_DOCKER_HTTP_TIMEOUT`
Docker client http timeout in ms.
Default is `5000`.

## `SWARMPIT_DB`
Swarmpit database (CouchDB) url. 
Default is `http://localhost:5984`.

## `SWARMPIT_DB_USER`, `SWARMPIT_DB_PASSWORD`, `SWARMPIT_DB_PASSWORD_SECRET`
CouchDB credentials, sent as basic auth on every database request. CouchDB 3 refuses unauthenticated requests, so these are required from 3.0 on; leave them unset for CouchDB 2.x.

Give the password either directly in `SWARMPIT_DB_PASSWORD` or as the name of a docker secret in `SWARMPIT_DB_PASSWORD_SECRET`, read from `/run/secrets/<name>`. The direct value wins if both are set. Don't put credentials in `SWARMPIT_DB`: that url is written to the log whenever a database request fails (credentials in a logged url are masked, but basic auth keeps them out entirely).

```yaml
app:
  environment:
    - SWARMPIT_DB=http://db:5984
    - SWARMPIT_DB_USER=admin
    - SWARMPIT_DB_PASSWORD_SECRET=couchdb_password
  secrets:
    - couchdb_password
db:
  image: couchdb:3
  environment:
    - COUCHDB_USER=admin
    - COUCHDB_PASSWORD=<same password>
```

Defaults are `nil` (no credentials).

## `SWARMPIT_INFLUXDB`
Swarmpit statistics database (InfluxDB) url. If `nil` statistics are disabled. 
Default is `nil`.

## `SWARMPIT_AGENT_URL`
Set address of agent. If `nil`, value is calculated dynamically. For DEV purpose only!!! 
Default is `nil`.

## `SWARMPIT_WORK_DIR`
Swarmpit working directory location.
Default is `/tmp`.

## `SWARMPIT_API_TOKEN_EXPIRY_DAYS`
Lifetime in days for personal API tokens generated in the UI. `nil` (the default) keeps the legacy behaviour where API tokens never expire. Set to a positive integer (e.g. `90`) to force rotation.
Default is `nil`.

## `SWARMPIT_EVENT_TOKEN`
Shared secret the agent must present on `POST /events`, the endpoint it pushes node stats and docker events to.

The agent ships no credentials, so when this is `nil` the endpoint accepts unauthenticated pushes and the stock agent works with no extra configuration. Requiring a login token here instead would silently stop all stats collection.

Set it to any random string to lock the endpoint down. Give the agent the same value and it will send it as the `X-Swarmpit-Event-Token` header:

```yaml
app:
  environment:
    - SWARMPIT_EVENT_TOKEN=<your-secret>
agent:
  environment:
    - SWARMPIT_EVENT_TOKEN=<your-secret>
```

Agents that don't support the header can pass the same secret as a `token` query parameter instead, since `EVENT_ENDPOINT` is a full URL:

```yaml
agent:
  environment:
    - EVENT_ENDPOINT=http://app:8080/events?token=<your-secret>
```

The secret is never read from the `Authorization` header: that is parsed as a JWT by the authentication middleware, which runs first and rejects anything it cannot verify before this rule is reached.

Upstream swarmpit calls this `SWARMPIT_AGENT_TOKEN` with an `X-Swarmpit-Agent-Token` header; both names are accepted as aliases, and `SWARMPIT_EVENT_TOKEN` wins if both are set.

Logged-in users are always allowed through, so the UI is unaffected either way.
Default is `nil` (endpoint open, matching the agent's out-of-the-box behaviour).

## `SWARMPIT_MAINTENANCE_IMAGE`
Image the Admin → Maintenance prune jobs run in. A prune runs as a one-off global-job service, one task per ready and active node, with that node's `/var/run/docker.sock` mounted, so the image needs the docker cli on its path. Point it at a mirror when nodes can't pull from Docker Hub.
Default is `docker:cli`.

## `SWARMPIT_INSTANCE_NAME`
Custom name shown in place of the swarmpit logo in the sidebar and top bar, and prepended to the browser tab title as `{instance_name} :: {page} :: swarmpit`. Useful when running multiple swarmpit instances against different clusters so you can tell them apart at a glance.
Default is `nil` (shows the swarmpit logo).
