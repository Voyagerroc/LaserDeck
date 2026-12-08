# LaserDeck — Android imzalama (upload key)

> Bu klasörde **yalnızca herkese açık bilgiler** durur. Keystore (`.jks` / `.keystore`), `signing-key-info.txt`, `keystore.properties` ve parolalar **asla** bu repoya (ve OneDrive'a) konmaz.

## Durum
⏳ **Sıfırlama bekliyor.** Eski upload key kaybedildi; 2026-12-07'de bu yeni anahtar üretildi ve Play Console > App signing > *Request reset* ile talep edildi. Google onaylayana kadar bu anahtarla imzalanan AAB Play'e yüklenemez.

## Anahtar bilgileri
| Alan | Değer |
|---|---|
| Paket | `com.voyagerroc.laserdeck.ptt` |
| Alias | `laserdeck-upload` |
| Upload sertifikası SHA-256 | `2A:66:0B:B0:F3:3A:95:83:77:90:35:47:CC:9C:27:B4:20:C8:F2:B8:B3:F4:EE:13:59:8C:37:B6:8A:19:EE:48` |
| Sertifika (herkese açık) | [`upload_certificate.pem`](upload_certificate.pem) |
| Play App Signing | Açık — asıl uygulama imzalama anahtarını Google tutar |

## Gizli dosyaların yeri
- **Google Drive (asıl yedek):** `Erol Taşcı/LaserDeck-android-anahtar (YENI upload key - 2A660B)` klasörü — keystore + `signing-key-info.txt` (parolalar) + PEM
- **Bu bilgisayar:** `C:\Users\erol_\.laserdeck-signing\`

Drive kopyası 2026-12-07'de geri indirilip byte-byte karşılaştırıldı ve kayıtlı parolayla açıldığı doğrulandı.

## İmzalı derleme
`gradlew :app:bundlePlayRelease` ile derle, çıktıyı `jarsigner` ile ya da `keystore.properties` (git'e girmez) üzerinden imzala. Ayrıntı: `docs/RELEASE.md`.

İmzaladıktan sonra doğrula:

```
keytool -printcert -jarfile <dosya>.aab   # SHA256 yukarıdaki değerle aynı olmalı
```

## Anahtar kaybolursa
Play Console > App signing > Upload key > **Request reset**: yeni keystore üret, `keytool -export -rfc` ile PEM çıkar, yükle. Onay ~1–2 gün sürer; kullanıcılar etkilenmez (app signing key Google'da).
