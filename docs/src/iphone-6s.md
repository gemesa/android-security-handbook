# iPhone 6s jailbreaking guide

## Prerequisites

- disable automatic updates: Settings --> General --> Software Update
- check SW version: Settings --> General --> About

## Jailbreak

Our SW version is 15.7.4 so we will use [Dopamine](https://github.com/opa334/dopamine).

### Impactor

Connect the phone and tap Trust.

```
$ wget https://github.com/claration/impactor/releases/download/v2.7.3/Impactor-linux-x86_64.appimage
$ chmod +x Impactor-linux-x86_64.appimage
```

Impactor --> Settings --> Add Account

```
$ wget https://github.com/alfiecg24/TrollInstallerX/releases/download/1.0.3/TrollInstallerX.ipa
```

Close Settings in Impactor then import and install `TrollInstallerX.ipa`.

Settings --> General --> VPN & Device Management --> trust Apple account

### Trollstore

Open `TrollInstallerX` and install `TrollStore`. When it asks for a persistence helper, choose `Tips`.

Open `Safari` and download `Dopamine.ipa` from <https://ellekit.space/dopamine/>.

`TrollStore` --> + --> Install IPA File --> select .ipa --> install

### Dopemine

Reboot the phone then open `Dopamine` and tap Jailbreak.

### Sileo

Install `ElleKit` and `PreferenceLoader` (under Sources). Tap the queue bar, confirm then tap Reboot Device.

### Frida

`Sileo` --> Sources --> + --> Add Source --> https://build.frida.re

`Sileo` --> Repositories --> Frida --> Development --> install
