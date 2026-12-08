# API clients

## Groq transcription

`GroqTranscriptionClient` posts a multipart form to `<groqBaseUrl>/audio/transcriptions`:

```text
POST https://api.groq.com/openai/v1/audio/transcriptions
Authorization: Bearer <GROQ_KEY>
```

The base URL defaults to `https://api.groq.com/openai/v1` and is editable in Settings. Point it to an OpenAI-compatible proxy or gateway when the official endpoint is unreachable or geo-blocked.

The client also supports an optional HTTP CONNECT proxy configured in Settings (`proxyHost`, `proxyPort`, `proxyUser`, `proxyPassword`). When a host and port are set, OkHttp opens a CONNECT tunnel to the Groq host through the proxy, so TLS stays end-to-end and the Groq key is never exposed to the proxy. Basic proxy authentication is sent only after a `407` challenge.

Fields:

- `model`: default `whisper-large-v3-turbo`
- `response_format`: `json`
- `file`: the exported `.m4a`

The client reads `text` from the JSON response and throws an `IOException` with the status code and a short body excerpt on failure.

## Multimodal chat

`DeepSeekChatClient` posts to `<baseUrl>/chat/completions` with `Content-Type: application/json` and a bearer token.

Body:

```json
{
  "model": "deepseek-chat",
  "stream": false,
  "reasoning_effort": "low",
  "messages": [
    { "role": "system", "content": "<system prompt>" },
    { "role": "user", "content": [
      { "type": "text", "text": "transcript or question" },
      { "type": "image_url", "image_url": { "url": "data:image/jpeg;base64,..." } },
      { "type": "image_url", "image_url": { "url": "data:image/jpeg;base64,..." } }
    ]}
  ]
}
```

`reasoning_effort` is omitted when the setting is `none`.

The client accepts string content or an array of one text part plus one or more image parts and returns the concatenated text. It also strips a trailing `[CLASS_TITLE: ...]` marker and exposes the title separately.

## Transport security

Public endpoints use HTTPS. The network security config permits cleartext only for the self-hosted VPS address declared in `res/xml/network_security_config.xml`, so an OpenAI-compatible server without TLS can still be configured explicitly.

## Image preparation

`ImageStore.toDataUrl`:

1. Reads image bounds and computes an `inSampleSize` so the decoded bitmap stays under 2560 px.
2. Scales down to a maximum of 1280 px on the longest side.
3. Compresses to JPEG at 80%.
4. Base64-encodes without line wraps and prefixes `data:image/jpeg;base64,`.

Images are copied into `filesDir/images/` when picked or captured.

## Timeouts and errors

A shared `OkHttpClient` uses 30-second connect and 180-second read/write timeouts. Non-2xx responses become `IOException` messages that the view model surfaces in a snackbar. Request bodies and keys are never logged.
