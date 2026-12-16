# Prerequisites

## Rust

```
$ curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh
$ rustup target add aarch64-linux-android
$ rustup target add x86_64-linux-android
```

## yara-x

```
$ cargo install yara-x-cli
```

## udev rules

Adding the udev rules manually might not be necessary on certain distros.

```
$ lsusb
...
Bus 001 Device 067: ID 18d1:4ee7 Google Inc. Nexus/Pixel Device (charging + debug)
...
$ echo 'SUBSYSTEM=="usb", ATTR{idVendor}=="18d1", ATTR{idProduct}=="4ee7", MODE="0660", GROUP="plugdev"' | sudo tee /etc/udev/rules.d/51-android.rules
$ sudo usermod -aG plugdev $USER
$ sudo udevadm control --reload
$ sudo udevadm trigger
```

## Android Studio

Download [Android Studio](https://developer.android.com/studio) (`android-studio-rabbit1-linux.tar.gz`).

```
$ sudo dnf install zlib-ng-compat.i686 ncurses-libs.i686 bzip2-libs.i686
$ sudo tar -xzf android-studio-rabbit1-linux.tar.gz -C /opt/
$ sudo ln -sf /opt/android-studio/bin/studio /usr/local/bin/android-studio
```
Note: check the Android SDK version of your phone and select the linker accordingly (e.g. `aarch64-linux-android36-clang`).

```
$ adb shell getprop ro.build.version.sdk
37
$ echo 'export ANDROID_HOME=$HOME/Android/Sdk' >> ~/.zshrc
$ echo 'export PATH=$PATH:$ANDROID_HOME/platform-tools' >> ~/.zshrc
$ echo 'export PATH=$PATH:$ANDROID_HOME/emulator' >> ~/.zshrc
$ echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin' >> ~/.zshrc
$ echo 'export PATH=$PATH:$ANDROID_HOME/build-tools/$(ls $ANDROID_HOME/build-tools | tail -1)' >> ~/.zshrc
$ echo 'export ANDROID_NDK_HOME=$ANDROID_HOME/ndk/$(ls $ANDROID_HOME/ndk | tail -1)' >> ~/.zshrc
$ echo 'export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER=$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android36-clang' >> ~/.zshrc
$ echo 'export CARGO_TARGET_X86_64_LINUX_ANDROID_LINKER=$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin/x86_64-linux-android36-clang' >> ~/.zshrc
$ source ~/.zshrc
```

After startup install additional tools:
- **Settings** --> **Languages & Frameworks** --> **Android SDK**
  - --> **NDK (Side by side)**
  - --> **Android SDK Command-line Tools (latest)**
  - --> **CMake**

References:
- <https://developer.android.com/studio/install.html#linux>

## Emulator

Note: `google_apis_playstore` does not allow `adb root`.

```
$ sdkmanager "system-images;android-36;google_apis;x86_64"
$ avdmanager create avd -n test -k "system-images;android-36;google_apis;x86_64"
$ android emulator list                                                         
test
$ android emulator start test
Emulator process 2673237 started, log file location: '/home/gemesa/.android/test/emulator.log'
Waiting for virtual device 'test' to fully start (242 seconds left)
Virtual device successfully started as 'emulator-5554'
$ adb devices
List of devices attached
emulator-5554	device
$ adb shell getprop ro.build.version.sdk
36
$ adb root
$ adb shell
```

## `pipx`

```
$ sudo dnf install pipx
```

## `frida`

Note: always use matching `frida` client and server versions.

```
$ pip install colorama prompt-toolkit pygments websockets
$ pipx install frida-tools
$ # or rebuild and pull the latest frida
$ pipx reinstall frida-tools
$ frida --version
17.22.0
$ wget https://github.com/frida/frida/releases/download/17.22.0/frida-server-17.22.0-android-arm64.xz
```

Build from source (original version):

- https://developer.android.com/ndk/downloads
- https://github.com/android/ndk/wiki/Unsupported-Downloads

```
$ sudo dnf install libstdc++-static glibc-static
$ sudo dnf install python3-setuptools
$ android sdk install "ndk;29.0.14206865"
$ echo 'export ANDROID_NDK_ROOT=$ANDROID_HOME/ndk/29.0.14206865' >> ~/.zshrc
$ git clone https://github.com/frida/frida.git
$ git submodule update --init --recursive
$ mkdir build-android-arm64
$ cd build-android-arm64
$ ../configure --enable-gadget --enable-server --enable-symbols --host=android-arm64
$ make
$ mkdir build-android-x86_64
$ cd build-android-x86_64
$ ../configure --enable-gadget --enable-server --enable-symbols --host=android-x86_64
$ make
```

Build from source (patched version):

Same as above, except that the patches need to be applied first:

```
$ git clone git@github.com:gemesa/undetected-frida.git
$ git switch dev
$ ./apply-patches.sh ~/git-repos/frida ~/git-repos/undetected-frida              
FRIDA_PREFIX=c7xz7rbrn75vc0k99mc6lvws929jezng
SESSION_SERVICE=5b2030ada95a4ab3e64bd346b4e357b2
Applying strongR-frida patches to subprojects/frida-core
patching file lib/base/rpc.vala
Hunk #1 succeeded at 36 (offset 19 lines).
Hunk #2 succeeded at 96 with fuzz 2 (offset 26 lines).
Hunk #3 succeeded at 125 (offset 26 lines).
patching file server/server.vala
Hunk #1 succeeded at 1 with fuzz 2.
Hunk #2 succeeded at 52 (offset 2 lines).
patching file src/linux/linux-host-session.vala
Hunk #1 succeeded at 64 (offset -64 lines).
patching file src/anti-anti-frida.py
patching file src/anti-anti-frida.py
Hunk #1 succeeded at 19 (offset 1 line).
patching file src/adb.vala
Hunk #1 succeeded at 1015 (offset 41 lines).
patching file src/anti-anti-frida.py
Hunk #1 succeeded at 19 with fuzz 1 (offset -8 lines).
Applying florida patches to subprojects/frida-core
patching file lib/base/linux.vala
Hunk #1 succeeded at 124 with fuzz 1 (offset 23 lines).
patching file src/frida-glue.c
Hunk #1 succeeded at 56 (offset 16 lines).
Applying florida patches to subprojects/frida-gum
patching file gum/gum.c
Hunk #1 succeeded at 302 (offset -2 lines).
Applying rycoh99 patches to subprojects/frida-core
patching file lib/gadget/gadget.vala
Hunk #1 succeeded at 1703 (offset -59 lines).
$ # build, see above
```

After build:

```
$ pip install lief
$ python3 ~/git-repos/frida/subprojects/frida-core/src/anti-anti-frida.py ~/git-repos/frida/build-android-arm64/subprojects/frida-core/server/frida-server
[*] Patch frida-agent: /home/gemesa/git-repos/frida/build-android-arm64/subprojects/frida-core/server/frida-server
[*] Patch `frida` to `oQpgx``
section=.rodata offset=0x163ef7 GLib-GIO -> OIG-biLG
section=.rodata offset=0x14dfb8 GDBusProxy -> yxorPsuBDG
section=.rodata offset=0x152bf3 GDBusProxy -> yxorPsuBDG
[*] Patch `gum-js-loop` to `gQaRmYSLzev`
[*] Patch `gmain` to `hurxN`
[*] Patch `gdbus` to `gWhDG`
```

Alternatively: download the [prebuilt binaries](https://github.com/zer0def/undetected-frida/releases). Note: the following patches are applied: `strongR-frida florida rycoh99`.

## `apktool`

```
$ wget https://raw.githubusercontent.com/iBotPeaches/Apktool/refs/heads/main/scripts/linux/apktool
$ wget -O apktool.jar https://github.com/iBotPeaches/Apktool/releases/download/v3.0.3/apktool_3.0.3.jar
$ chmod +x apktool apktool.jar
$ sudo mv apktool apktool.jar /usr/local/bin/
```

## JADX

```
$ git clone https://github.com/skylot/jadx.git
$ cd jadx
$ ./gradlew dist
$ sudo cp build/jadx/bin/jadx /usr/local/bin/
$ sudo cp build/jadx/bin/jadx-gui /usr/local/bin/
$ sudo cp build/jadx/lib/jadx-dev-all.jar /usr/local/lib/
```

Or use flatpak instead:

```
$ flatpak install flathub com.github.skylot.jadx
$ flatpak run com.github.skylot.jadx
```

## Ghidra

```
$ curl -s "https://get.sdkman.io" | bash
$ sdk install gradle
$ sdk list java
$ sdk install java 25.0.3-tem
$ git clone https://github.com/NationalSecurityAgency/ghidra.git
$ cd ghidra
$ gradle -I gradle/support/fetchDependencies.gradle
$ gradle assembleAll
$ echo 'export PATH=$PATH:/home/gemesa/git-repos/ghidra/build/dist/ghidra_12.3_DEV' >> ~/.zshrc
$ echo 'export PATH=$PATH:/home/gemesa/git-repos/ghidra/build/dist/ghidra_12.3_DEV/support' >> ~/.zshrc
$ . ~/.zshrc
$ ghidraRun
```

PyGhidra:

```
$ sudo dnf install python3-devel
$ pip install pyghidra
$ pip install ghidra-stubs
```

References:
- <https://github.com/NationalSecurityAgency/ghidra#build>
- <https://pypi.org/project/ghidra-stubs/>

## radare2

```
$ git clone https://github.com/radareorg/radare2
$ sudo dnf install patch
$ radare2/sys/install.sh
```

References:
- <https://github.com/radareorg/radare2/blob/master/INSTALL.md>

## r2frida

```
$ git clone https://github.com/nowsecure/r2frida/
$ make && make user-install
```

## VirtualBox

```
$ sudo dnf install gcc make perl kernel-devel kernel-headers
$ wget https://www.virtualbox.org/download/oracle_vbox_2016.asc
$ sudo rpm --import oracle_vbox_2016.asc
$ wget https://download.virtualbox.org/virtualbox/rpm/fedora/virtualbox.repo
$ sudo mv virtualbox.repo /etc/yum.repos.d/
$ sudo dnf install VirtualBox-7.2
$ sudo usermod -a -G vboxusers $USER
```

Fingerprint:

```
B9F8 D658 297A F3EF C18D  5CDF A2F6 83C5 2980 AECF
Oracle Corporation (VirtualBox archive signing key) <info@virtualbox.org>
```

### Guest additions

Fedora:

```
$ sudo dnf install virtualbox-guest-additions
```

Ubuntu:

Devices --> Insert Guest Additions CD image...

```
$ sudo apt autoremove virtualbox-guest-utils virtualbox-guest-x11 -y
$ sudo apt install build-essential dkms linux-headers-$(uname -r) perl bzip2 
$ findmnt | grep -i vbox
$ cd /run/media/gemesa/VBox_GAs_7.2.22
$ sudo ./VBoxLinuxAdditions.run
$ reboot
```

Settings --> Storage --> remove CD attachment

## O-MVLL

Check NDK version supported by o-mvll: https://github.com/open-obfuscator/o-mvll/releases

Check available NDK versions: https://github.com/android/ndk/wiki/Unsupported-Downloads

```
$ sdkmanager "ndk;29.0.14206865"
$ wget https://github.com/open-obfuscator/o-mvll/releases/download/1.11.1/omvll_v1-11-1_linux_2026-10-29T11_58_24.tar.gz
$ tar -xzf omvll_v1-11-1_linux_2026-10-29T11_58_24.tar.gz
```

## dex2jar

```
$ git clone https://github.com/ThexXTURBOXx/dex2jar
$ cd dex2jar
$ ./gradlew distZip
$ cd dex-tools/build/distributions
$ unzip dex-tools-2.4-SNAPSHOT.zip
$ cd dex-tools-2.4-SNAPSHOT
$ chmod +x *.sh
$ pwd
/home/gemesa/git-repos/dex2jar/dex-tools/build/distributions/dex-tools-2.4-SNAPSHOT
```

Add to `~/.zshrc`:

```
export PATH=$PATH:/home/gemesa/git-repos/dex2jar/dex-tools/build/distributions/dex-tools-2.4-SNAPSHOT
```

References:
- https://github.com/ThexXTURBOXx/dex2jar#usage
