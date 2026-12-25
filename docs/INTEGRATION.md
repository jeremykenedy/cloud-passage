# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `cloud-passage` |
| Repository | `jeremykenedy/cloud-passage` |
| Package | `com.jeremykenedy.cloudpassage` |
| Dream | `com.jeremykenedy.cloudpassage/.PassageDreamService` |
| Settings | `com.jeremykenedy.cloudpassage/.SettingsActivity` |
| APK | `cloud-passage.apk` |
| Checksum | `cloud-passage.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.cloudpassage.settings/schema` |
| Values | `content://com.jeremykenedy.cloudpassage.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/cloud-passage/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `04a73c19806ea658ce6daba3cf1f7fc546b215aa53c8af3f815d6b6b04df676d`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.cloudpassage.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.cloudpassage.settings/settings --bind key:s:palette --bind value:s:daylight
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.cloudpassage/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 3949672 bytes. Its SHA-256 digest is `b6e2f42b45a99dd4c2d7561b8c8a9b2816669d98d1de0f78c050a21c3a6c7fb4`.
