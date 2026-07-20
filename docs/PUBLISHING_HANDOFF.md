# Publishing handoff

ANT is prepared as a public GitHub repository under the MIT License. The repository must contain the source code, tests, English judge documentation and the root README. It must not contain Android build output, the MP4, source footage, audio tracks, video parts or local credentials.

## GitHub publication

After GitHub CLI is installed and authenticated, publish the source repository as:

```text
ant-purchase-intelligence
```

Recommended visibility: **public**.

The repository already includes:

- `README.md` with the Android test route and Codex collaboration explanation.
- `LICENSE` using MIT.
- `SUBMISSION_MANIFEST.md` listing exactly what is in GitHub versus Devpost.
- English technical and submission documentation under `docs/`.

## GitHub Release

Create a release named:

```text
ANT Build Week Demo v1.0.0
```

Attach only these two files from `artifacts/hackathon/`:

- `ANT-hackathon-demo.apk`
- `SHA256SUMS.txt`

Use this release link as the public Android test-build URL in Devpost and in the root README.

## YouTube upload

Upload only this final file:

```text
artifacts/video-v4/ANT-demo-v4-fluid-English.mp4
```

Before publishing, confirm that it is under three minutes, has clear English audio, contains no third-party marks or copyrighted music, and demonstrates the same Android build linked in the GitHub Release. Do not upload the `assets/`, `audio/`, `parts/`, `stills/`, `deps/` or script files in `artifacts/video-v4/`.

## Devpost fields still owned by the entrant

1. Public GitHub repository URL.
2. Public YouTube URL.
3. GitHub Release APK URL.
4. Actual `/feedback` Session ID from the qualifying Codex thread.
5. Evidence that the qualifying thread used GPT-5.6.

Those fields must use real account URLs and the actual Session ID. They cannot be generated safely from local files.
