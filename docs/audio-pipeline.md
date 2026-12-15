# Audio pipeline

## Capture

`AudioCaptureService` is a foreground service with `foregroundServiceType="microphone"`.

- `AudioRecord` source: `MIC`
- Sample rate: 16 kHz
- Channels: mono
- Encoding: 16-bit PCM
- Buffer: at least 8192 bytes

The service publishes `AudioRingBuffer.isRecording`, `AudioRingBuffer.bufferMs` and `AudioRingBuffer.level`.

`AudioRingBuffer.level` is a normalized 0..1 RMS value computed from the 16-bit samples in 2048-byte read blocks (~64 ms at 16 kHz mono) with attack/release smoothing, so the UI updates at roughly 15 Hz. The UI renders it as a compact waveform. The level resets to zero when capture stops.

## Ring buffer

Chunks are stored in `cacheDir/audio_ring/` as `chunk_<startEpochMs>.pcm`.

- Each chunk holds 60 seconds, 1,920,000 bytes.
- The writer rotates to a new chunk when the current one reaches 60 seconds.
- `AudioRingBuffer.prune` deletes chunks older than 20 minutes plus one chunk of margin. It runs after each rotation, on every `refresh` (app start, resume, recording tick) and before every export.
- `AudioRingBuffer.liveChunks` ignores stale files, so the reported buffer never counts audio outside the window.
- `AudioRingBuffer.refresh` recomputes the available duration from live file sizes, capped at 20 minutes.

The buffer survives screen-off because capture runs in a foreground service with a partial `PowerManager` wake lock held only while recording. It does not survive a process kill.

`AudioController.clear()` stops capture when needed, waits for the writer to close, then deletes every chunk, resets the level and recomputes the buffer duration. The `RecorderPanel` exposes this through a confirmed clear-recording action.

## Export

`AudioWindowExporter.export(context, minutes)`:

1. Prunes stale chunks and lists live chunks sorted by start timestamp.
2. Walks backwards from the newest chunk, collecting the last `minutes * 60 * 32000` bytes.
3. Writes the selected segments to a temporary PCM file.
4. Encodes to AAC-LC with `MediaCodec` and muxes to MP4 with `MediaMuxer`, skipping codec-config buffers so the first MP4 sample is real audio.
5. Returns the `.m4a` file and deletes the temporary PCM.

Encoder settings:

- `audio/mp4a-latm`, AAC Object LC
- 16 kHz, mono, 64 kbps
- Presentation timestamps derived from sample count

## Size budget

| Window | PCM 16 kHz mono | AAC 64 kbps |
| --- | --- | --- |
| 1 min | 1.92 MB | ~0.48 MB |
| 5 min | 9.60 MB | ~2.40 MB |
| 10 min | 19.20 MB | ~4.80 MB |
| 20 min | 38.40 MB | ~9.60 MB |

All AAC windows stay below the Groq 25 MB per-file limit. The 20-minute PCM file would exceed it, which is why export always encodes before upload.

## Lifecycle

- Start: `AudioController.start()` sends `ACTION_START` through `startForegroundService`.
- Stop: `AudioController.stop()` sends `ACTION_STOP`; the service stops capture, releases `AudioRecord`, clears the foreground notification and stops itself.
- On destroy, the service clears the recording flag and cancels its scope.
