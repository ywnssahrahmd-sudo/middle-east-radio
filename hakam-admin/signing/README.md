# Release signing

`hakam-admin.jks.enc` is the release keystore, encrypted with AES-256-CBC (PBKDF2, 200k iterations).
The password is stored in the Instinct vault ("HAKAM admin app release keystore password"); it is not in this repo.

Restore:
```
openssl enc -d -aes-256-cbc -pbkdf2 -iter 200000 -in hakam-admin.jks.enc -out hakam-admin.jks -pass pass:<password>
```

Certificate SHA-256: A3:A5:A1:C5:8F:47:7D:74:1C:56:FB:80:55:76:4A:BB:EB:7D:EC:B0:8A:2B:6E:A1:AB:DF:3F:5E:6B:83:C0:39
Keep this identity: every future APK must be signed with it or Android will refuse the update.
