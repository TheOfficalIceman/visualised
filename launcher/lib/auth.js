'use strict';
// Microsoft sign-in with the device code flow: the password is typed on microsoft.com, never here.
// Tokens only ever go to Microsoft, Xbox and Minecraft services.

const LOGIN = 'https://login.microsoftonline.com/consumers/oauth2/v2.0';
const SCOPE = 'XboxLive.signin offline_access';

async function send(url, body, type = 'json', token) {
  const headers = { Accept: 'application/json' };
  if (body) headers['Content-Type'] = type === 'form' ? 'application/x-www-form-urlencoded' : 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(url, {
    method: body ? 'POST' : 'GET', headers, signal: AbortSignal.timeout(30000),
    body: body && (type === 'form' ? new URLSearchParams(body).toString() : JSON.stringify(body)),
  });
  return { status: res.status, ok: res.ok, data: await res.json().catch(() => ({})) };
}

/** Returns the code the player types at microsoft.com/link. */
async function begin(clientId) {
  const r = await send(`${LOGIN}/devicecode`, { client_id: clientId, scope: SCOPE }, 'form');
  if (!r.ok) throw new Error('Microsoft would not start the sign-in. Check the app client ID.');
  return r.data;
}

async function waitFor(clientId, flow, sleep = (ms) => new Promise((ok) => setTimeout(ok, ms))) {
  let interval = flow.interval || 5;
  const end = Date.now() + flow.expires_in * 1000;
  while (Date.now() < end) {
    await sleep(interval * 1000);
    const r = await send(`${LOGIN}/token`, {
      client_id: clientId, device_code: flow.device_code, grant_type: 'urn:ietf:params:oauth:grant-type:device_code',
    }, 'form');
    if (r.ok) return r.data;
    if (r.data.error === 'slow_down') interval += 5;
    else if (r.data.error !== 'authorization_pending') throw new Error('Sign-in was cancelled or declined.');
  }
  throw new Error('The sign-in code expired. Try again.');
}

async function refresh(clientId, refreshToken) {
  const r = await send(`${LOGIN}/token`, {
    client_id: clientId, refresh_token: refreshToken, grant_type: 'refresh_token', scope: SCOPE,
  }, 'form');
  if (!r.ok) throw new Error('Your sign-in expired. Sign in again.');
  return r.data;
}

/** Trades a Microsoft token for a Minecraft session. Fails unless the account owns the game. */
async function minecraft(msToken) {
  const xbl = await send('https://user.auth.xboxlive.com/user/authenticate', {
    Properties: { AuthMethod: 'RPS', SiteName: 'user.auth.xboxlive.com', RpsTicket: `d=${msToken}` },
    RelyingParty: 'http://auth.xboxlive.com', TokenType: 'JWT',
  });
  if (!xbl.ok) throw new Error('Xbox Live sign-in failed.');
  const xsts = await send('https://xsts.auth.xboxlive.com/xsts/authorize', {
    Properties: { SandboxId: 'RETAIL', UserTokens: [xbl.data.Token] },
    RelyingParty: 'rp://api.minecraftservices.com/', TokenType: 'JWT',
  });
  if (!xsts.ok) {
    if (xsts.data.XErr === 2148916233) throw new Error('This Microsoft account has no Xbox profile yet. Create one at xbox.com.');
    if (xsts.data.XErr === 2148916238) throw new Error('This is a child account. An adult must add it to a Microsoft family.');
    throw new Error('Xbox refused the sign-in.');
  }
  const uhs = xsts.data.DisplayClaims.xui[0].uhs;
  const mc = await send('https://api.minecraftservices.com/authentication/login_with_xbox', {
    identityToken: `XBL3.0 x=${uhs};${xsts.data.Token}`,
  });
  if (mc.status === 403) throw new Error('Mojang has not approved this app for Minecraft sign-in yet. Add a Mojang-approved client ID in Settings.');
  if (!mc.ok) throw new Error('Minecraft services refused the sign-in.');
  const profile = await send('https://api.minecraftservices.com/minecraft/profile', null, 'json', mc.data.access_token);
  if (!profile.ok) throw new Error('This Microsoft account does not own Minecraft: Java Edition. Buy it at minecraft.net, or use an account that owns it.');
  return { token: mc.data.access_token, uuid: profile.data.id, name: profile.data.name };
}

module.exports = { begin, waitFor, refresh, minecraft };
