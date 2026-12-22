# Free Email Forwarding Workers Guide

Finance Tracker's email auto-forwarding feature (`POST /api/v1/webhook/email-forward`) expects an inbound email relay to accept messages sent to `mail+<apiKey>@<your-domain>` and forward the raw MIME email payload with the extracted `<apiKey>` in the `X-API-KEY` header.

You can run this relay **for free** using either **Cloudflare Email Workers** (managed, serverless) or **Postfix** (self-hosted on your own Linux server).

> [!IMPORTANT]
> Make sure to set `NEXT_PUBLIC_FORWARD_EMAIL_DOMAIN=<your-domain>` in `apps/web/.env.local` (or your production web environment) so the Integrations page generates `mail+<apiKey>@<your-domain>`.

---

## Payload Contract Expected by the API

- **Endpoint**: `POST https://api.your-domain.com/api/v1/webhook/email-forward`
- **Headers**:
  - `Content-Type: application/json`
  - `X-API-KEY: <apiKey>`
- **Body**:
  ```json
  {
    "rawContent": "<raw RFC 5322 MIME email string>"
  }
  ```

Currently supported inbound emails:
- **Gmail Forwarding Verification** (`forwarding-noreply@google.com`)
- **BCA Transaction Notifications** (sender containing `bca`, e.g. `bca@bca.co.id`, `informasi@bca.co.id`)

---

## Option 1: Cloudflare Email Workers (Free Tier)

Cloudflare Email Routing + Email Workers provides a generous free tier without managing a mail server.

### 1. Enable Email Routing
1. Open your domain in the **Cloudflare Dashboard**.
2. Go to **Email → Email Routing → Routing rules**.
3. Enable Email Routing (Cloudflare automatically adds the required MX and TXT records).

### 2. Create the Email Worker
Go to **Workers & Pages → Create → Create Worker**, or deploy via `wrangler`:

```toml
# wrangler.toml
name = "finance-tracker-email-worker"
main = "src/index.js"
compatibility_date = "2026-01-01"

[vars]
WEBHOOK_URL = "https://api.your-domain.com/api/v1/webhook/email-forward"
ALLOWED_LOCAL_PREFIX = "mail+"
```

```javascript
// src/index.js
export default {
  async email(message, env) {
    const recipient = (message.to || "").toLowerCase();
    const localPart = recipient.split("@")[0] || "";
    const prefix = (env.ALLOWED_LOCAL_PREFIX || "mail+").toLowerCase();

    if (!localPart.startsWith(prefix)) {
      message.setReject("Unknown recipient");
      return;
    }

    const apiKey = localPart.slice(prefix.length).trim();
    if (!apiKey) {
      message.setReject("Missing integration key");
      return;
    }

    const rawContent = await new Response(message.raw).text();

    const response = await fetch(env.WEBHOOK_URL, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-API-KEY": apiKey,
      },
      body: JSON.stringify({ rawContent }),
    });

    if (!response.ok) {
      const errorText = await response.text().catch(() => "");
      console.error(
        `Webhook forwarding failed (${response.status}): ${errorText}`
      );
      // Do not bounce Gmail verification / bank alerts unless desired;
      // errors are logged in Cloudflare Worker logs and API Integration Logs.
    }
  },
};
```

### 3. Bind Routing Rule to the Worker
1. In Cloudflare **Email Routing → Routing rules**, either:
   - Enable **Catch-all address** → **Action: Send to a Worker** → select `finance-tracker-email-worker` *(the worker rejects anything not starting with `mail+`)*, **or**
   - Route `mail@your-domain.com` to the Worker (Cloudflare Email Routing preserves `+subaddressing` in `message.to` for routed local parts).
2. Send a test email or add your `mail+<apiKey>@your-domain.com` address in Gmail Forwarding Settings.

---

## Option 2: Self-Hosted Postfix (100% Free & Open Source)

If you already run a Linux VPS with port `25` inbound open, you can use **Postfix** with a small Python pipe transport.

### 1. Install Postfix & Configure `+` Subaddressing
```bash
sudo apt-get update && sudo apt-get install -y postfix python3
```

Edit `/etc/postfix/main.cf`:
```ini
myhostname = mail.your-domain.com
mydestination = $myhostname, localhost.localdomain, localhost
recipient_delimiter = +
virtual_alias_maps = regexp:/etc/postfix/virtual_regexp
```

Create `/etc/postfix/virtual_regexp` to route `mail+<anything>@your-domain.com` to a dedicated local pipe alias `financetracker`:
```text
/^mail\+(.+)@your-domain\.com$/   financetracker+$1@localhost
```

Add the pipe transport in `/etc/postfix/master.cf` (or use `/etc/aliases` with a dedicated system user `financetracker`):
```ini
# /etc/postfix/master.cf
financetracker-pipe unix - n n - - pipe
  flags=FR user=nobody argv=/usr/local/bin/finance-forwarder.py ${extension}
```

Or using `/etc/postfix/transport`:
```text
# /etc/postfix/main.cf
transport_maps = regexp:/etc/postfix/transport_regexp
```
```text
# /etc/postfix/transport_regexp
/^mail\+(.+)@your-domain\.com$/   financetracker-pipe:
```
And pass `${mailbox}` / `${extension}`:
```ini
# /etc/postfix/master.cf
financetracker-pipe unix - n n - - pipe
  flags=FR user=nobody argv=/usr/local/bin/finance-forwarder.py ${extension}
```

### 2. Create the Relay Script (`/usr/local/bin/finance-forwarder.py`)
```python
#!/usr/bin/env python3
import json
import os
import sys
import urllib.request
import urllib.error

WEBHOOK_URL = os.environ.get(
    "FINANCE_WEBHOOK_URL",
    "https://api.your-domain.com/api/v1/webhook/email-forward",
)


def main() -> int:
    if len(sys.argv) < 2 or not sys.argv[1].strip():
        sys.stderr.write("Missing API key extension\n")
        return 67  # EX_NOUSER

    api_key = sys.argv[1].strip()
    raw_content = sys.stdin.read()

    payload = json.dumps({"rawContent": raw_content}).encode("utf-8")
    req = urllib.request.Request(
        WEBHOOK_URL,
        data=payload,
        method="POST",
        headers={
            "Content-Type": "application/json",
            "X-API-KEY": api_key,
        },
    )

    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            if 200 <= resp.status < 300:
                return 0
    except urllib.error.HTTPError as err:
        sys.stderr.write(f"Webhook HTTP error {err.code}: {err.read().decode()}\n")
        # Return 0 so unsupported promo emails don't generate backscatter bounces
        return 0
    except Exception as exc:
        sys.stderr.write(f"Temporary relay error: {exc}\n")
        return 75  # EX_TEMPFAIL (Postfix retries later)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
```

Make it executable and reload Postfix:
```bash
sudo chmod +x /usr/local/bin/finance-forwarder.py
sudo systemctl reload postfix
```

> [!TIP]
> Ensure your domain's DNS has an `MX` record pointing to `mail.your-domain.com` (and an `A` record for `mail.your-domain.com`), plus TLS enabled in Postfix (`smtpd_tls_cert_file` / Let's Encrypt) so Gmail can deliver forwarding confirmations securely.

---

## Testing Locally Without a Mail Relay

You can test the API directly with `curl` using your API key from `/transactions/integrations`:

```bash
# Test iOS Shortcut / JSON webhook
curl -X POST http://localhost:3001/api/v1/webhook/email-transaction \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: <YOUR_API_KEY>" \
  -d '{
    "date": "2026-12-05",
    "description": "Coffee Shop",
    "amount": "35000",
    "type": "EXPENSE",
    "source": "Local Curl Test"
  }'
```
