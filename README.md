🔴 ZORVEX NETWORK

<p align="center">
  <img src="https://img.shields.io/badge/ZORVEX-NETWORK-ff3030?style=for-the-badge&labelColor=080808" alt="ZORVEX Network"/>
  <img src="https://img.shields.io/badge/STATUS-ACTIVE-00c853?style=for-the-badge&labelColor=080808" alt="Active"/>
  <img src="https://img.shields.io/badge/PLATFORM-ANDROID%20%7C%20WEB-ff3030?style=for-the-badge&labelColor=080808" alt="Platform"/>
</p><p align="center">
  <b>BUILD. CREATE. INNOVATE.</b>
  <br/>
  <sub>A digital ecosystem by ZORVEX.</sub>
</p><p align="center">
  <a href="https://zorvex.free.nf/">
    <img src="https://img.shields.io/badge/WEBSITE-FF3030?style=flat-square&logo=googlechrome&logoColor=white" alt="Website"/>
  </a>
  <a href="https://github.com/zorvexbd">
    <img src="https://img.shields.io/badge/GITHUB-181717?style=flat-square&logo=github&logoColor=white" alt="GitHub"/>
  </a>
  <a href="https://t.me/zorvexbd">
    <img src="https://img.shields.io/badge/TELEGRAM-229ED9?style=flat-square&logo=telegram&logoColor=white" alt="Telegram"/>
  </a>
</p>

---

◈ SCREENSHOT

<p align="center">
  <img src="https://zorvex.free.nf/assets/uploads/zx-20261221-210828-812206b3ce58.png" width="100%" alt="ZORVEX Network Screenshot"/>
</p>

---

◈ ABOUT ZORVEX

ZORVEX Network is an independent digital ecosystem focused on development, technology, innovation, and creative projects.

Our mission is to turn ideas into meaningful digital experiences through modern technologies, creative thinking, and continuous development.

We believe in building things that matter.

◈ OUR VISION

«Think beyond limits. Build beyond expectations.»

- ⚡ Modern digital experiences
- 💻 Software and web development
- 🔴 Creative technology projects
- 🌐 Open-source innovation
- 🚀 Continuous improvement

---

◈ TECHNOLOGY STACK

<p align="center">
  <img src="https://skillicons.dev/icons?i=html,css,js,php,java,kotlin,androidstudio,git,github,vscode&theme=dark" alt="Technology Stack"/>
</p>

---

◈ PROJECT ECOSYSTEM
```
Project       | Description                           | Status
ZORVEX        | Digital identity & developer platform | Active
ZYRO IDE      | Android development environment.      | Development
ZYRO Terminal | Android terminal environment          | Development
RS LIVE       | Digital entertainment platform        | Development
```
---

◈ ANDROID DEVELOPMENT WITH TERMUX

ZORVEX development projects can be built using Termux with the Android SDK, Java, Gradle, and Android build tools.

Requirements

- Termux
- OpenJDK
- Android SDK
- Android NDK (when required)
- Gradle
- Git

1. Install AAPT

- `pkg update && pkg upgrade -y`
- `pkg install aapt -y`

2. Configure AAPT2

Add this configuration to your "gradle.properties":

```gradle.properties
android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2
```
Verify the executable:

- `command -v aapt2`
- `aapt2 version`

If the executable is unavailable, check your installed AAPT package and its provided binaries.

3. Configure Android Signing

Example `app/build.gradle.kts`:

```build.gradle.kts
android {
    signingConfigs {
        create("release") {
            val keystorePath = "${rootDir}/YOUR.KEYSTORE"

            storeFile = file(keystorePath)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }

        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
}
```

Set your signing credentials in Termux:

- `export KEYSTORE_PASSWORD="YOUR_PASSWORD"`
- `export KEY_ALIAS="YOUR_ALIAS"`
- `export KEY_PASSWORD="YOUR_PASSWORD"`

Security: Never commit keystore passwords, private keys, or signing credentials to GitHub.

4. Build Android Application
```bash
./gradlew clean
./gradlew assembleDebug
./gradlew assembleRelease
```
Build outputs:
```
app/build/outputs/apk/
├── debug/
│   └── app-debug.apk
└── release/
    └── app-release.apk
```
---


---

◈ RELEASES & DOWNLOADS

Official application builds and release assets are distributed through GitHub Releases.

<p align="center">
  <a href="https://github.com/zorvexbd/ZORVEX-Network/releases">
    <img src="https://img.shields.io/badge/DOWNLOAD-LATEST%20RELEASE-FF3030?style=for-the-badge&logo=github&logoColor=white" alt="Latest Release"/>
  </a>
</p>

#### Current Application Release

```
Property     | Details
Application  | ZORVEX Network
Package ID   | "com.zorvex.network"
Version      | "1.0.0"
Version Code | "1"
Release Tag  | "v1.0.0"
APK          | "com.zorvex.network_v1_1.0.0.apk"
```

Release Versioning

- "v1.0.0" — Initial stable release
- "v1.0.1" — Bug fixes
- "v1.1.0" — Feature updates
- "v2.0.0" — Major release

---

◈ LICENSE

This project is distributed under the MIT License.

See the "LICENSE" (LICENSE) file for more information.

---

◈ CONNECT WITH US

<p align="center">
  <a href="https://github.com/zorvexbd">
    <img src="https://img.shields.io/badge/GITHUB-ZORVEXBD-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>
  </a>
  <a href="https://zorvex.free.nf/">
    <img src="https://img.shields.io/badge/OFFICIAL-WEBSITE-FF3030?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Website"/>
  </a>
  <a href="https://t.me/zorvexbd">
    <img src="https://img.shields.io/badge/TELEGRAM-ZORVEX-229ED9?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram"/>
  </a>
</p>

---

◈ DEVELOPMENT PHILOSOPHY

<p align="center">
  <b>Z O R V E X</b>
  <br/><br/>
  CREATE &gt; INNOVATE
  <br/>
  DEVELOP &gt; IMPROVE
  <br/>
  IMAGINE &gt; BUILD
  <br/><br/>
  <b>NO LIMITS. JUST POSSIBILITIES.</b>
</p>

---

<p align="center">
  <b>🔴 ZORVEX NETWORK</b>
  <br/>
  <sub>Independent Minds. Innovative Creations.</sub>
  <br/><br/>
  <sub>© 2026 ZORVEX. All Rights Reserved.</sub>
</p>