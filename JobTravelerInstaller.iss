[Setup]
AppName=JobTraveler
AppVersion=1.0
DefaultDirName={autopf}\JobTraveler
DefaultGroupName=JobTraveler
OutputDir=C:\Users\kAllard\eclipse-workspace\JobTraveler\installer-output
OutputBaseFilename=JobTraveler
Compression=lzma
SolidCompression=yes
WizardStyle=modern
SetupIconFile=C:\Users\kAllard\eclipse-workspace\JobTraveler\final-app\JobTraveler\JobTraveler.ico
UninstallDisplayIcon={app}\JobTraveler.exe

[Files]
Source: "C:\Users\kAllard\eclipse-workspace\JobTraveler\final-app\JobTraveler\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{autoprograms}\JobTraveler"; Filename: "{app}\JobTraveler.exe"; IconFilename: "{app}\JobTraveler.ico"
Name: "{autodesktop}\JobTraveler"; Filename: "{app}\JobTraveler.exe"; IconFilename: "{app}\JobTraveler.ico"

[UninstallDelete]
Type: filesandordirs; Name: "{app}"