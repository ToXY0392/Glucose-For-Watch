# Credential storage migration — plan

> **Status: done (2026-12-09).** Project item C1. Change from the plan: the old file is kept for one release (not deleted), so a failed migration loses nothing; the next release deletes it with `security-crypto`. Device: update over the installed build migrated on a Pixel 8a (no Share account there, so the switch moved; the Keystore encrypt path is covered by unit tests with a fake cipher only).

## Today

[AppSettingsStore.kt](../../mobile/src/main/java/com/glucoseforwatch/mobile/settings/AppSettingsStore.kt) keeps the Dexcom Share sign-in (account name, secret, server) and the auto-send switch in `EncryptedSharedPreferences` (file `widget_g7_settings`), key from `MasterKey` (AES256-GCM, Android Keystore). Library: `androidx.security:security-crypto` 1.1.0, listed as maintenance debt in [V1-RELEASE-READINESS.md](V1-RELEASE-READINESS.md) (the 2026-12-08 build shows no deprecation warning for it, but the library gets no new features).

## Target

Same protection, without the library:

1. A non-exportable **AES-256-GCM key in the Android Keystore** (`KeyGenParameterSpec`, `PURPOSE_ENCRYPT | PURPOSE_DECRYPT`), created once.
2. A small `CredentialCipher` (encrypt / decrypt a string, random IV stored with the ciphertext, Base64).
3. Values stored as ciphertext in a plain `SharedPreferences` file (`gfw_credentials`). The auto-send switch is not secret and moves to plain preferences.
4. `AppSettingsStore` keeps its public API: no caller changes.

## Migration (one release)

1. On first read: if `gfw_credentials` is empty and `widget_g7_settings` exists, read it with the old `EncryptedSharedPreferences`, write the new store, then delete the old file (`Context.deleteSharedPreferences`).
2. Any Keystore or decryption failure → clear the credentials and show the existing Dexcom sign-in again; never fall back to plain text, never log values.
3. The next release removes `security-crypto` and the migration code.

## Tests

- Unit (Robolectric has no Keystore): `CredentialCipher` behind an interface, fake in tests; cover migration, empty store, corrupted value → cleared.
- Device (Pixel 8a, on request): update over the installed build, sync keeps working without signing in again; fresh install; sign out.
- Backup: `android:allowBackup="false"` in the phone manifest stays as is (the Keystore key cannot be restored on another device anyway).

## Not in scope

Changing what is stored, the Share API client, or the watch side.
