; ArcMath Studio 4.26.18 | NSIS 3 MultiUser installer
; Build on Windows after jpackage has generated the full ArcMath Studio app image.
; makensis /DAPP_IMAGE="C:\path\ArcMathStudio" /DOUTPUT_DIR="C:\path\dist" NovaCalcInstaller.nsi
Unicode true
!ifndef APP_IMAGE
  !error "Pass /DAPP_IMAGE=<full path to jpackage ArcMath Studio app-image>"
!endif
!ifndef OUTPUT_DIR
  !error "Pass /DOUTPUT_DIR=<full destination folder>"
!endif
!define APP_NAME "ArcMath Studio"
!define APP_VERSION "4.26.18"
!define APP_PUBLISHER "ArcMath Studio"
!define REG_UNINSTALL "Software\Microsoft\Windows\CurrentVersion\Uninstall\ArcMathStudio"

!define MULTIUSER_EXECUTIONLEVEL Highest
!define MULTIUSER_MUI
!define MULTIUSER_INSTALLMODE_COMMANDLINE
!define MULTIUSER_INSTALLMODE_DEFAULT_CURRENTUSER
!define MULTIUSER_INSTALLMODE_INSTDIR "ArcMath Studio"
!define MULTIUSER_USE_PROGRAMFILES64
!define MULTIUSER_INSTALLMODE_INSTDIR_REGISTRY_KEY "Software\ArcMathStudio"
!define MULTIUSER_INSTALLMODE_INSTDIR_REGISTRY_VALUENAME "InstallDir"
!define MULTIUSER_INSTALLMODEPAGE_TEXT_TOP "Select whether ArcMath Studio should be installed for your account or for everyone who uses this computer. The all-users choice requires administrator rights."
!define MULTIUSER_INSTALLMODEPAGE_TEXT_ALLUSERS "Install for all users (requires administrator rights)"
!define MULTIUSER_INSTALLMODEPAGE_TEXT_CURRENTUSER "Install for me only (current user)"

!include "MultiUser.nsh"
!include "MUI2.nsh"
!include "LogicLib.nsh"

Name "${APP_NAME} ${APP_VERSION}"
OutFile "${OUTPUT_DIR}\ArcMathStudio_v4.26.18_Windows_Setup.exe"
InstallDir "$LOCALAPPDATA\Programs\ArcMathStudio"
ShowInstDetails show
ShowUninstDetails show
SetCompressor /SOLID lzma
BrandingText "ArcMath Studio 4.26.18 · shared Java AST engine"
VIProductVersion "4.26.18.0"
VIAddVersionKey "ProductName" "ArcMath Studio"
VIAddVersionKey "ProductVersion" "4.26.18"
VIAddVersionKey "FileDescription" "ArcMath Studio Windows setup (per-user or all-users)"
VIAddVersionKey "CompanyName" "ArcMath Studio"

!insertmacro MUI_PAGE_WELCOME
!insertmacro MULTIUSER_PAGE_INSTALLMODE
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH

!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_UNPAGE_FINISH
!insertmacro MUI_LANGUAGE "English"

Function .onInit
    !insertmacro MULTIUSER_INIT
FunctionEnd

Section "ArcMath Studio Calculator" Main
    SectionIn RO
    SetOutPath "$INSTDIR"
    ; Copy the JDK-bundled Windows app-image created by jpackage.
    File /r "${APP_IMAGE}\*.*"
    IfFileExists "$INSTDIR\ArcMathStudio.exe" launcher_found
      MessageBox MB_OK|MB_ICONSTOP "Missing ArcMathStudio.exe. The Windows app-image is invalid."
      Abort
    launcher_found:
    WriteUninstaller "$INSTDIR\Uninstall.exe"
    ; Persist exact scope so the uninstaller cannot confuse two parallel installs.
    FileOpen $0 "$INSTDIR\install_scope.txt" w
    FileWrite $0 "$MultiUser.InstallMode$\r$\n"
    FileClose $0
    CreateDirectory "$SMPROGRAMS\ArcMathStudio"
    CreateShortCut "$SMPROGRAMS\ArcMathStudio\ArcMath Studio.lnk" "$INSTDIR\ArcMathStudio.exe"
    ${If} $MultiUser.InstallMode == "AllUsers"
        WriteRegStr HKLM "Software\ArcMathStudio" "InstallDir" "$INSTDIR"
        WriteRegStr HKLM "${REG_UNINSTALL}" "DisplayName" "ArcMath Studio 4.26.18"
        WriteRegStr HKLM "${REG_UNINSTALL}" "DisplayVersion" "${APP_VERSION}"
        WriteRegStr HKLM "${REG_UNINSTALL}" "Publisher" "${APP_PUBLISHER}"
        WriteRegStr HKLM "${REG_UNINSTALL}" "InstallLocation" "$INSTDIR"
        WriteRegStr HKLM "${REG_UNINSTALL}" "UninstallString" '$\"$INSTDIR\Uninstall.exe$\"'
        WriteRegDWORD HKLM "${REG_UNINSTALL}" "NoModify" 1
        WriteRegDWORD HKLM "${REG_UNINSTALL}" "NoRepair" 1
    ${Else}
        WriteRegStr HKCU "Software\ArcMathStudio" "InstallDir" "$INSTDIR"
        WriteRegStr HKCU "${REG_UNINSTALL}" "DisplayName" "ArcMath Studio 4.26.18"
        WriteRegStr HKCU "${REG_UNINSTALL}" "DisplayVersion" "${APP_VERSION}"
        WriteRegStr HKCU "${REG_UNINSTALL}" "Publisher" "${APP_PUBLISHER}"
        WriteRegStr HKCU "${REG_UNINSTALL}" "InstallLocation" "$INSTDIR"
        WriteRegStr HKCU "${REG_UNINSTALL}" "UninstallString" '$\"$INSTDIR\Uninstall.exe$\"'
        WriteRegDWORD HKCU "${REG_UNINSTALL}" "NoModify" 1
        WriteRegDWORD HKCU "${REG_UNINSTALL}" "NoRepair" 1
    ${EndIf}
SectionEnd

Function un.onInit
    !insertmacro MULTIUSER_UNINIT
    ; Choose scope recorded in this specific installation directory, even
    ; if the same user also has another NovaCalc install in a different scope.
    IfFileExists "$EXEDIR\install_scope.txt" 0 done
    FileOpen $0 "$EXEDIR\install_scope.txt" r
    FileRead $0 $1
    FileClose $0
    ${If} $1 == "AllUsers$\r$\n"
      Call un.MultiUser.InstallMode.AllUsers
    ${ElseIf} $1 == "CurrentUser$\r$\n"
      Call un.MultiUser.InstallMode.CurrentUser
    ${EndIf}
    done:
FunctionEnd

Section "Uninstall"
    IfFileExists "$INSTDIR\ArcMathStudio.exe" 0 missing
    ${If} $MultiUser.InstallMode == "AllUsers"
        DeleteRegKey HKLM "${REG_UNINSTALL}"
        DeleteRegKey HKLM "Software\ArcMathStudio"
    ${Else}
        DeleteRegKey HKCU "${REG_UNINSTALL}"
        DeleteRegKey HKCU "Software\ArcMathStudio"
    ${EndIf}
    Delete "$SMPROGRAMS\ArcMathStudio\ArcMath Studio.lnk"
    RMDir "$SMPROGRAMS\ArcMathStudio"
    ; Remove only known app-image files. Never recursively delete an arbitrary
    ; user-selected installation directory or unrelated user files.
    RMDir /r "$INSTDIR\app"
    RMDir /r "$INSTDIR\runtime"
    RMDir /r "$INSTDIR\lib"
    Delete "$INSTDIR\ArcMathStudio.exe"
    Delete "$INSTDIR\Uninstall.exe"
    Delete "$INSTDIR\install_scope.txt"
    RMDir "$INSTDIR"
    Goto complete
    missing:
      MessageBox MB_OK|MB_ICONEXCLAMATION "Cannot locate ArcMathStudio.exe. Remove the remaining files manually."
    complete:
SectionEnd
