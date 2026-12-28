; ArcMath Studio | NSIS 3 MultiUser installer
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
!ifndef APP_VERSION
  !define APP_VERSION "4.26.23"
!endif
!ifndef APP_ARCH
  !define APP_ARCH "x64"
!endif
!define APP_JAR "ArcMathStudio-Desktop-v${APP_VERSION}.jar"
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
!define MUI_ICON "${__FILEDIR__}/ArcMathStudio.ico"
!define MUI_UNICON "${__FILEDIR__}/ArcMathStudio.ico"
!include "LogicLib.nsh"
!include "x64.nsh"
!include "WinVer.nsh"

Name "${APP_NAME} ${APP_VERSION}"
OutFile "${OUTPUT_DIR}/ArcMathStudio_v${APP_VERSION}_Windows_Setup.exe"
InstallDir "$LOCALAPPDATA\Programs\ArcMathStudio"
ShowInstDetails show
ShowUninstDetails show
SetCompressor /SOLID lzma
BrandingText "ArcMath Studio ${APP_VERSION} · shared Java AST engine"
VIProductVersion "${APP_VERSION}.0"
VIAddVersionKey "ProductName" "ArcMath Studio"
VIAddVersionKey "ProductVersion" "${APP_VERSION}"
VIAddVersionKey "FileVersion" "${APP_VERSION}"
VIAddVersionKey "LegalCopyright" "ArcMath Studio Project"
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
    ${IfNot} ${AtLeastWin7}
        MessageBox MB_OK|MB_ICONSTOP "ArcMath Studio requires Windows 7 or newer, with Windows 10/11 as primary targets." /SD IDOK
        SetErrorLevel 2
        Abort
    ${EndIf}
    ${If} ${IsWin7}
      ${IfNot} ${AtLeastServicePack} 1
        MessageBox MB_OK|MB_ICONSTOP "Windows 7 requires Service Pack 1 for the bundled legacy-compatible Java runtime." /SD IDOK
        SetErrorLevel 2
        Abort
      ${EndIf}
    ${EndIf}
    !if "${APP_ARCH}" == "x64"
      ${IfNot} ${RunningX64}
        MessageBox MB_OK|MB_ICONSTOP "This installer contains a 64-bit Java runtime; 64-bit Windows is required." /SD IDOK
        SetErrorLevel 2
        Abort
      ${EndIf}
      SetRegView 64
    !endif
    !insertmacro MULTIUSER_INIT
FunctionEnd

Section "ArcMath Studio Calculator" Main
    SectionIn RO
    ; Never overlay an unrelated directory. A managed previous release
    ; can be upgraded only in the same install scope.
    IfFileExists "$INSTDIR\*.*" 0 install_files
    IfFileExists "$INSTDIR\install_scope.txt" 0 unmanaged_directory
    FileOpen $0 "$INSTDIR\install_scope.txt" r
    FileRead $0 $1
    FileClose $0
    ${If} $1 != "$MultiUser.InstallMode$\r$\n"
        MessageBox MB_OK|MB_ICONSTOP "This directory belongs to a different installation scope." /SD IDOK
        SetErrorLevel 2
        Abort
    ${EndIf}
    Goto install_files
    unmanaged_directory:
      MessageBox MB_OK|MB_ICONSTOP "Select an empty or existing ArcMath Studio installation directory." /SD IDOK
      SetErrorLevel 2
      Abort
    install_files:
    SetOutPath "$INSTDIR"
    ClearErrors
    File /r "${APP_IMAGE}/*.*"
    IfErrors copy_failed
    !ifdef DIRECT_JAVA
      IfFileExists "$INSTDIR\runtime\bin\javaw.exe" 0 copy_failed
      IfFileExists "$INSTDIR\app\${APP_JAR}" launcher_found copy_failed
    !else
      IfFileExists "$INSTDIR\ArcMathStudio.exe" launcher_found
    !endif
    copy_failed:
      MessageBox MB_OK|MB_ICONSTOP "The required Java runtime or calculator files could not be installed. Close the application and retry." /SD IDOK
      SetErrorLevel 3
      Abort
    launcher_found:
    WriteUninstaller "$INSTDIR\Uninstall.exe"
    ; Persist exact scope so the uninstaller cannot confuse two parallel installs.
    FileOpen $0 "$INSTDIR\install_scope.txt" w
    FileWrite $0 "$MultiUser.InstallMode$\r$\n"
    FileClose $0
    CreateDirectory "$SMPROGRAMS\ArcMathStudio"
    !ifdef DIRECT_JAVA
      CreateShortCut "$SMPROGRAMS\ArcMathStudio\ArcMath Studio.lnk" "$INSTDIR\runtime\bin\javaw.exe" '-jar $\"$INSTDIR\app\${APP_JAR}$\"' "$INSTDIR\ArcMathStudio.ico" 0
    !else
      CreateShortCut "$SMPROGRAMS\ArcMathStudio\ArcMath Studio.lnk" "$INSTDIR\ArcMathStudio.exe"
    !endif
    CreateShortCut "$SMPROGRAMS\ArcMathStudio\Uninstall ArcMath Studio.lnk" "$INSTDIR\Uninstall.exe"
    SectionGetSize ${Main} $2
    !ifdef DIRECT_JAVA
      StrCpy $3 "$INSTDIR\ArcMathStudio.ico"
    !else
      StrCpy $3 "$INSTDIR\ArcMathStudio.exe"
    !endif
    ${If} $MultiUser.InstallMode == "AllUsers"
        WriteRegStr HKLM "Software\ArcMathStudio" "InstallDir" "$INSTDIR"
        WriteRegStr HKLM "${REG_UNINSTALL}" "DisplayName" "ArcMath Studio ${APP_VERSION}"
        WriteRegStr HKLM "${REG_UNINSTALL}" "DisplayVersion" "${APP_VERSION}"
        WriteRegStr HKLM "${REG_UNINSTALL}" "Publisher" "${APP_PUBLISHER}"
        WriteRegStr HKLM "${REG_UNINSTALL}" "InstallLocation" "$INSTDIR"
        WriteRegStr HKLM "${REG_UNINSTALL}" "UninstallString" '$\"$INSTDIR\Uninstall.exe$\"'
        WriteRegStr HKLM "${REG_UNINSTALL}" "DisplayIcon" "$3"
        WriteRegStr HKLM "${REG_UNINSTALL}" "QuietUninstallString" '$\"$INSTDIR\Uninstall.exe$\" /S'
        WriteRegDWORD HKLM "${REG_UNINSTALL}" "EstimatedSize" $2
        WriteRegDWORD HKLM "${REG_UNINSTALL}" "NoModify" 1
        WriteRegDWORD HKLM "${REG_UNINSTALL}" "NoRepair" 1
    ${Else}
        WriteRegStr HKCU "Software\ArcMathStudio" "InstallDir" "$INSTDIR"
        WriteRegStr HKCU "${REG_UNINSTALL}" "DisplayName" "ArcMath Studio ${APP_VERSION}"
        WriteRegStr HKCU "${REG_UNINSTALL}" "DisplayVersion" "${APP_VERSION}"
        WriteRegStr HKCU "${REG_UNINSTALL}" "Publisher" "${APP_PUBLISHER}"
        WriteRegStr HKCU "${REG_UNINSTALL}" "InstallLocation" "$INSTDIR"
        WriteRegStr HKCU "${REG_UNINSTALL}" "UninstallString" '$\"$INSTDIR\Uninstall.exe$\"'
        WriteRegStr HKCU "${REG_UNINSTALL}" "DisplayIcon" "$3"
        WriteRegStr HKCU "${REG_UNINSTALL}" "QuietUninstallString" '$\"$INSTDIR\Uninstall.exe$\" /S'
        WriteRegDWORD HKCU "${REG_UNINSTALL}" "EstimatedSize" $2
        WriteRegDWORD HKCU "${REG_UNINSTALL}" "NoModify" 1
        WriteRegDWORD HKCU "${REG_UNINSTALL}" "NoRepair" 1
    ${EndIf}
SectionEnd

Function un.onInit
    !if "${APP_ARCH}" == "x64"
      SetRegView 64
    !endif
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
    IfFileExists "$INSTDIR\install_scope.txt" 0 missing
    !ifdef DIRECT_JAVA
      IfFileExists "$INSTDIR\runtime\bin\javaw.exe" 0 missing
    !else
      IfFileExists "$INSTDIR\ArcMathStudio.exe" 0 missing
    !endif
    ${If} $MultiUser.InstallMode == "AllUsers"
        DeleteRegKey HKLM "${REG_UNINSTALL}"
        DeleteRegKey HKLM "Software\ArcMathStudio"
    ${Else}
        DeleteRegKey HKCU "${REG_UNINSTALL}"
        DeleteRegKey HKCU "Software\ArcMathStudio"
    ${EndIf}
    Delete "$SMPROGRAMS\ArcMathStudio\ArcMath Studio.lnk"
    Delete "$SMPROGRAMS\ArcMathStudio\Uninstall ArcMath Studio.lnk"
    RMDir "$SMPROGRAMS\ArcMathStudio"
    ; Remove only known app-image files. Never recursively delete an arbitrary
    ; user-selected installation directory or unrelated user files.
    RMDir /r "$INSTDIR\app"
    RMDir /r "$INSTDIR\runtime"
    RMDir /r "$INSTDIR\lib"
    Delete "$INSTDIR\ArcMathStudio.exe"
    Delete "$INSTDIR\ArcMathStudio.ico"
    Delete "$INSTDIR\Start_ArcMath.cmd"
    Delete "$INSTDIR\RUN_SELF_TEST.cmd"
    Delete "$INSTDIR\VERSION"
    Delete "$INSTDIR\README_WINDOWS.txt"
    Delete "$INSTDIR\THIRD_PARTY_RUNTIME_NOTICES.md"
    Delete "$INSTDIR\THIRD_PARTY_NSIS_NOTICE.txt"
    Delete "$INSTDIR\Uninstall.exe"
    Delete "$INSTDIR\install_scope.txt"
    RMDir "$INSTDIR"
    Goto complete
    missing:
      MessageBox MB_OK|MB_ICONEXCLAMATION "Cannot locate a managed ArcMath Studio installation. Remove remaining files manually."
    complete:
SectionEnd
