Set oWS = WScript.CreateObject("WScript.Shell")
sDesktop = oWS.SpecialFolders("Desktop")
sDir = CreateObject("Scripting.FileSystemObject").GetParentFolderName(WScript.ScriptFullName)
Set oLink = oWS.CreateShortcut(sDesktop & "\Kanta Parchi.lnk")
oLink.TargetPath = sDir & "\Launch-KantaParchi-Windows.bat"
oLink.WorkingDirectory = sDir
oLink.IconLocation = sDir & "\KantaParchi.ico,0"
oLink.Description = "Kanta Parchi Weighbridge Slip Printer"
oLink.Save
MsgBox "Kanta Parchi shortcut with custom icon has been created on your Desktop!", 64, "Kanta Parchi"
