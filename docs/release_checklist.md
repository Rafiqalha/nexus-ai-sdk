# Release Checklist

Sebelum menjalankan rilis versi terbaru melalui `publish_sdk.py`, pastikan semua poin di bawah ini telah diselesaikan. Checklist ini wajib diikuti oleh seluruh engineer untuk menjaga standar Enterprise dari Nexus SDK.

- [ ] `VERSION` file has been updated to the target release version.
- [ ] `CHANGELOG` has been updated following the *Keep a Changelog* format.
- [ ] All automated tests (unit tests & UI tests) have passed successfully.
- [ ] SDK build was successful (`./gradlew assembleRelease`).
- [ ] SHA256 checksum has been generated for the artifact.
- [ ] `manifest.json` has been properly generated and reflects the exact git commit.
- [ ] Examples in `examples/` have been synchronized and successfully compile against the new artifact.
- [ ] Documentation in `docs/` has been updated to reflect any API changes.
- [ ] `python tools/prepare_public.py --dry-run` shows a clean validation.
- [ ] Release verified. Ready to `git push origin main`.
