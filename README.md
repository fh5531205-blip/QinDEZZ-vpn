# QinDEZZ VPN

Android starter app for importing and inspecting OpenVPN `.ovpn` profiles.

## Current status
- Android app scaffold and profile-import UI.
- Imports `.ovpn` files using Android's document picker.
- Checks for common OpenVPN profile directives and displays the selected profile name.
- **A real VPN tunnel is not enabled yet.** Importing a profile alone does not provide a VPN server or credentials. The OpenVPN 3 engine and a valid server profile/credentials must be integrated before Connect can establish a tunnel.

## Build
Open this project in Android Studio, or use the included GitHub Actions workflow to build a debug APK.
