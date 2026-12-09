# Publication checklist

Pre-release legal and safety review for Glucose For Watch.

## Medical

- [x] Medical disclaimer visible in app (first launch + settings)
- [x] Disclaimer text matches [medical-disclaimer.md](medical-disclaimer.md)
- [ ] ~~App store description states "not a medical device"~~ — N/A: no store listing (GitHub releases only; README states it)
- [x] No claims of FDA/CE certification

## Privacy

- [x] Privacy policy accessible in app
- [x] Policy matches [privacy-policy.md](privacy-policy.md)
- [x] No analytics sending glucose values without explicit consent
- [x] Credentials stored encrypted on device

## Data safety

- [x] No real glucose data in screenshots, docs, or sample code
- [x] No credentials in git history (audit before public release)
- [x] `local.properties` and `keystore.properties` in `.gitignore` (`gradle.properties` is tracked on purpose: versions only, no secrets)

## Dexcom

- [x] No Dexcom trademark misuse in branding
- [x] Clear statement: unofficial follower app using Share protocol
- [x] Link to Dexcom official apps for treatment decisions

## Store listing (if applicable) — N/A for v1.0.0 (GitHub releases only)

- [ ] Age rating appropriate for health app
- [ ] Permission justifications documented
- [ ] Wear companion declared correctly

## Sideload release (v1.0.0)

- [x] Publish only official APKs built and published by the copyright holder on this GitHub repository
- [x] Confirm LICENSE is the GPL v3 text and README states it
- [x] State that APKs are signed with the ToXY release key, not Play Store builds, and that future updates require the same signing certificate
- [x] Keep the signing keystore private and backed up outside the repository; never upload it (off-PC backup still to do)
- [x] Validate the phone and Wear APK version name and code match
- [x] Complete current-device sync, Wear display, reconnect, stability, and API 37 validation on the v1.0.0 candidate itself; record the installed candidate version in the QA report ([2026-12-09](../qa/2026-12-09-v1-candidate-validation.md))
- [x] Remove real glucose values, account data, and device identifiers from published evidence
- [x] Ensure the Android 17/API 37 claim matches the candidate device check recorded in [the QA report](../qa/2026-12-09-v1-candidate-validation.md) (Pixel 8a, API 37.1)

## Sign-off

| Role | Name | Date |
|------|------|------|
| Developer / operator | ToXY | 2026-12-09 |
| Independent reviewer (if available) | | |
