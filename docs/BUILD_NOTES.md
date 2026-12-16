# Build notes (Muse VM, 2026-12-16)

Local APK build in Muse's VM is blocked by the VM network, not by project code:

- Gradle daemon communication originally failed ("Could not receive a message
  from the daemon"). Root cause: `localhost` resolves to `::1` first.
  Fix: `-Djava.net.preferIPv4Stack=true` in both `GRADLE_OPTS` and
  `-Dorg.gradle.jvmargs=...`, plus matching `-Xmx1536m -Dfile.encoding=UTF-8`.
  With that, the single-use daemon forks and communicates fine.
- Dependency download then fails: the egress proxy requires Basic auth and
  MITM TLS. Java with an Authenticator + truststore containing
  `/usr/local/share/ca-certificates/hatch-egress-ca.crt` reaches
  dl.google.com (HTTP 200), but Gradle's Apache HttpClient tries NTLM first
  and the proxy resets the connection. A local unauthenticated forward proxy
  does not work either: the Gradle daemon runs in an isolated loopback
  namespace and cannot reach a proxy listening on 127.0.0.1 in the shell,
  and direct TCP to the host interface is denied by runtime permissions.
- Proxy credentials in the environment rotate per exec session; any
  gradle.properties written with them goes stale immediately. Do not leave
  them on disk.

Conclusion: use GitHub Actions (`.github/workflows/build-release.yml`, already
prepared) or build on Lực's Windows machine. Before the first install, replace
the `OWNER` placeholder in
`android-app/app/src/main/java/info/dourok/voicebot/data/AppConfig.kt`
(`https://github.com/onnoimi258/phicomm-r1-assistant/releases/latest/download/update.json`)
with Lực's real GitHub owner/repo, otherwise OTA cannot work.

Toolchain already downloaded under `~/workspace/tools/`: jdk17, gradle-8.10.2,
android-sdk (platform 35, build-tools 35, cmake 3.22.1, ndk r26d).
