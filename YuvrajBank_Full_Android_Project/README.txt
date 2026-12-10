YUVRAJ BANK – Full Android Studio Source Project (Version 2)
============================================================

DESIGN
------
Teal/cyan and navy banking UI inspired by the reference screenshot.
Your uploaded portrait is bundled and shown on Login and Dashboard.

TECHNOLOGY
----------
Android UI: Java (Android SDK)
Layouts / visual assets: Java views + XML drawable resources
Banking demo data: SQLite on the phone
C Language: native C EMI calculation through JNI
Build: Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17
Package: com.yuvrajbank.app

FEATURES
--------
- Demo customer, admin and employee login selectors
- Customer registration with generated account number
- Dashboard and profile image
- Account details and balance
- Deposit and withdrawal
- Transfer between registered demo accounts
- Transaction history
- ATM card request / block request (demo)
- Home, personal, education, car, business, gold and agriculture loan applications
- EMI calculator implemented in C via JNI
- FD/RD information pages
- Bank information and support request

DEMO LOGIN
----------
Customer: yuvraj / 1234
Admin: admin / admin123
Employee: staff / staff123
Receiver account for transfer: 10010002

OPEN AND RUN
------------
1. Extract the ZIP file.
2. Open Android Studio > File > Open.
3. Select the extracted YuvrajBank_Full_Android_Project folder.
4. Wait for Gradle Sync. Use JDK 17.
5. SDK Manager > SDK Platforms: install Android 15 / API 35.
6. SDK Manager > SDK Tools: install NDK (Side by side) and CMake.
7. Connect your Android phone with a USB DATA cable.
8. Enable Developer Options and USB Debugging on the phone.
9. Accept the USB debugging permission prompt.
10. Select the phone in Android Studio and press Run ▶.
11. To make APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

GRADLE
------
The project uses Gradle 8.9 with Android Gradle Plugin 8.7.3.
Do not change Gradle to Gradle 9.x for this project.
The ZIP contains wrapper properties. If Android Studio asks for wrapper
files, use Android Studio's Gradle wrapper generation or Gradle 8.9.

IMPORTANT SECURITY / DEMO LIMITS
--------------------------------
This is a local educational simulator, NOT production banking software.
It has no real bank, ATM, UPI, payment, SMS, KYC, card network, or internet
banking connection. IFSC, branch details and interest rates are fictional/
illustrative. Demo passwords are stored in a simple local SQLite database;
do not use real passwords or personal banking credentials.
The Admin and Employee demo login currently opens the shared demonstration
dashboard; role-specific permission controls are not implemented yet.
Loan and ATM requests are stored as PENDING demo requests; no real approval
or physical card issuance occurs.

PROJECT FILES
-------------
app/src/main/java/com/yuvrajbank/app/MainActivity.java
app/src/main/cpp/native-lib.c
app/src/main/cpp/CMakeLists.txt
app/src/main/res/drawable/bg_header.xml
app/src/main/res/drawable/bg_card.xml
app/src/main/res/drawable/bg_balance.xml
app/src/main/res/drawable/bg_button.xml
app/src/main/res/drawable/bg_input.xml
app/src/main/res/drawable/bg_avatar.xml
app/src/main/res/drawable-nodpi/yuvraj_profile.jpg
app/src/main/res/values/styles.xml
app/src/main/res/values/colors.xml
