# HOKBENTOTO PHISHING DETECTOR V3

This is an Android client plus a separate Node.js scanner API. The Android app does not open Chrome or create/modify browser tabs. It sends a request to the configured HTTPS scanner server and renders results inside the app.

## Android build
GitHub Actions -> Build HOKBENTOTO Android APK -> Run workflow. Download artifact `HOKBENTOTO-DETECTOR-V3-APK`.

## Scanner backend (required for START to perform a real search)
1. Deploy the `server/` folder as a Node.js web service (Node 20+).
2. Set environment variable `SERPAPI_API_KEY` in the hosting provider. Never put this key in Android source, GitHub files, or chat.
3. Deploy with `npm install` and `npm start`; ensure the service has HTTPS.
4. In the Android app, enter the HTTPS server base URL, e.g. `https://your-service.example`.
5. Enter the exact official HOKBENTOTO domains separated by commas. Only domains supplied by the owner are treated as official.
6. Tap START. The service requests up to 10 Google organic results through SerpApi.

## Provider and cost
The backend uses SerpApi's Google Search API. It requires a separate SerpApi account and API key; plans and quotas can change. Review current pricing before activating. Google Custom Search JSON API is not a good choice for a newly created integration because Google documents that it is closed to new customers.

## Current V3 scope and limits
- Real Google result retrieval is implemented through SerpApi when a valid server key is configured.
- The app does not open Chrome or disturb existing tabs.
- Official-domain matching is exact/subdomain matching based on the domains the owner enters.
- Similar-looking domains are flagged as `PERLU DITINJAU`, not declared definitively phishing.
- This initial build does not fetch the destination page, resolve redirect chains, or capture screenshots. `finalUrl` currently equals the result URL. Those features need a hardened fetch/screenshot service and must be added separately.
- No credentials are entered or submitted to any site.
- No camera, location, contacts, microphone, or storage runtime permissions are requested. INTERNET is a normal Android permission.

## Security
Keep `SERPAPI_API_KEY` only in the backend host's secret/environment-variable settings. Use HTTPS. Restrict backend access (e.g. add authentication/rate limiting) before public production use; the included API is a starter implementation, not a hardened public service.
